package io.aetherium.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Deterministic module registry and lifecycle coordinator.
 *
 * <p>Modules must be registered by the platform adapter. This manager does not
 * scan directories, load external JARs, or grant modules platform privileges.</p>
 */
public final class ModuleManager implements ModuleRegistry {
    private final ModulePlatform runtimePlatform;
    private final SemanticVersion coreApiVersion;
    private final ModuleContext context;
    private final Map<String, AetheriumModule> modules = new LinkedHashMap<>();
    private final Map<String, ModuleState> states = new LinkedHashMap<>();
    private List<AetheriumModule> enableOrder = List.of();

    public ModuleManager(ModulePlatform runtimePlatform, String coreApiVersion, Logger logger) {
        this.runtimePlatform = Objects.requireNonNull(runtimePlatform, "runtimePlatform");
        if (runtimePlatform == ModulePlatform.SHARED) {
            throw new IllegalArgumentException("Runtime platform must be PAPER or FABRIC");
        }
        this.coreApiVersion = SemanticVersion.parse(coreApiVersion);
        this.context = new ModuleContext(Objects.requireNonNull(logger, "logger"));
    }

    public synchronized void register(AetheriumModule module) {
        Objects.requireNonNull(module, "module");
        ModuleDescriptor descriptor = Objects.requireNonNull(module.descriptor(), "module descriptor");
        String id = descriptor.id();
        if (modules.putIfAbsent(id, module) != null) {
            throw new IllegalArgumentException("Duplicate AETHERIUM module id: " + id);
        }
        states.put(id, ModuleState.DISCOVERED);
    }

    /** Returns immutable descriptors in registration order for diagnostics and discovery. */
    @Override
    public synchronized List<ModuleDescriptor> descriptors() {
        return modules.values().stream().map(AetheriumModule::descriptor).toList();
    }

    /** Validates platform, Core API and dependency versions, then returns a stable topological order. */
    public synchronized List<ModuleDescriptor> validateAndOrder() {
        Map<String, Integer> marks = new HashMap<>();
        List<AetheriumModule> ordered = new ArrayList<>();
        for (String id : modules.keySet()) {
            visit(id, marks, ordered);
        }
        for (AetheriumModule module : ordered) {
            String id = module.descriptor().id();
            ModuleState current = states.get(id);
            if (current != ModuleState.ENABLED && current != ModuleState.FAILED) {
                states.put(id, ModuleState.VALIDATED);
            }
        }
        enableOrder = List.copyOf(ordered);
        return ordered.stream().map(AetheriumModule::descriptor).toList();
    }

    private void visit(String id, Map<String, Integer> marks, List<AetheriumModule> ordered) {
        int mark = marks.getOrDefault(id, 0);
        if (mark == 2) return;
        if (mark == 1) throw new IllegalStateException("Circular AETHERIUM module dependency at: " + id);

        AetheriumModule module = modules.get(id);
        if (module == null) throw new IllegalStateException("Missing AETHERIUM module: " + id);
        ModuleDescriptor descriptor = module.descriptor();

        if (descriptor.platform() != ModulePlatform.SHARED && descriptor.platform() != runtimePlatform) {
            throw new IllegalStateException("Module " + id + " does not support runtime " + runtimePlatform);
        }
        if (!VersionRange.parse(descriptor.requiredCoreApi()).includes(coreApiVersion)) {
            throw new IllegalStateException("Module " + id + " requires Core API " +
                    descriptor.requiredCoreApi() + " but runtime provides " + coreApiVersion);
        }

        marks.put(id, 1);
        for (ModuleDependency dependency : descriptor.dependencies()) {
            AetheriumModule dependencyModule = modules.get(dependency.id());
            if (dependencyModule == null) {
                if (dependency.optional()) continue;
                throw new IllegalStateException("Module " + id + " requires missing dependency " + dependency.id());
            }

            SemanticVersion dependencyVersion = SemanticVersion.parse(dependencyModule.descriptor().version());
            if (!VersionRange.parse(dependency.versionRange()).includes(dependencyVersion)) {
                throw new IllegalStateException("Module " + id + " requires " + dependency.id() +
                        " version " + dependency.versionRange() + " but found " + dependencyVersion);
            }
            visit(dependency.id(), marks, ordered);
        }
        marks.put(id, 2);
        ordered.add(module);
    }

    /** Enables modules in dependency order; on failure, rolls back already-enabled modules. */
    public synchronized void enableAll() {
        validateAndOrder();
        for (AetheriumModule module : enableOrder) {
            String id = module.descriptor().id();
            if (states.get(id) == ModuleState.FAILED) {
                throw new IllegalStateException("Module " + id + " previously failed; restart required");
            }
        }
        List<AetheriumModule> enabled = new ArrayList<>();
        AetheriumModule starting = null;
        try {
            for (AetheriumModule module : enableOrder) {
                String id = module.descriptor().id();
                if (states.get(id) == ModuleState.ENABLED) continue;
                if (states.get(id) == ModuleState.FAILED) {
                    throw new IllegalStateException("Module " + id + " previously failed; restart required");
                }
                starting = module;
                module.onEnable(context);
                states.put(id, ModuleState.ENABLED);
                enabled.add(module);
                context.logger().info("Enabled AETHERIUM module " + id + " " + module.descriptor().version());
            }
        } catch (RuntimeException failure) {
            if (starting != null) {
                String failedId = starting.descriptor().id();
                states.put(failedId, ModuleState.FAILED);
                try {
                    starting.onDisable(context);
                } catch (RuntimeException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                    context.logger().log(Level.SEVERE,
                            "Cleanup failed for module " + failedId + " after startup failure", cleanupFailure);
                }
            }
            Collections.reverse(enabled);
            for (AetheriumModule module : enabled) {
                try {
                    module.onDisable(context);
                    states.put(module.descriptor().id(), ModuleState.DISABLED);
                } catch (RuntimeException rollbackFailure) {
                    context.logger().log(Level.SEVERE,
                            "Rollback failed for module " + module.descriptor().id(), rollbackFailure);
                }
            }
            throw new IllegalStateException("AETHERIUM module startup failed; enabled modules were rolled back", failure);
        }
    }

    public synchronized void disableAll() {
        List<AetheriumModule> reverse = new ArrayList<>(enableOrder);
        Collections.reverse(reverse);
        for (AetheriumModule module : reverse) {
            String id = module.descriptor().id();
            if (states.get(id) != ModuleState.ENABLED) continue;
            try {
                module.onDisable(context);
                states.put(id, ModuleState.DISABLED);
                context.logger().info("Disabled AETHERIUM module " + id);
            } catch (RuntimeException failure) {
                states.put(id, ModuleState.FAILED);
                context.logger().log(Level.SEVERE, "Could not disable AETHERIUM module " + id, failure);
            }
        }
    }

    /**
     * Unregisters a module provider. Active modules are disabled first.
     * A module cannot be removed while another registered module depends on it.
     */
    public synchronized void unregister(AetheriumModule module) {
        Objects.requireNonNull(module, "module");
        ModuleDescriptor descriptor = Objects.requireNonNull(module.descriptor(), "module descriptor");
        String id = descriptor.id();
        if (modules.get(id) != module) {
            throw new IllegalArgumentException("Module instance is not registered: " + id);
        }

        for (AetheriumModule candidate : modules.values()) {
            if (candidate == module) continue;
            boolean requiredByAnother = candidate.descriptor().dependencies().stream()
                    .anyMatch(dependency -> dependency.id().equals(id));
            if (requiredByAnother) {
                throw new IllegalStateException("Cannot unregister " + id + "; module " +
                        candidate.descriptor().id() + " still declares it as a dependency");
            }
        }

        if (states.get(id) == ModuleState.ENABLED) {
            try {
                module.onDisable(context);
                context.logger().info("Disabled AETHERIUM module " + id);
            } catch (RuntimeException failure) {
                states.put(id, ModuleState.FAILED);
                throw new IllegalStateException("Could not disable module before unregistering: " + id, failure);
            }
        }

        modules.remove(id);
        states.remove(id);
        enableOrder = enableOrder.stream()
                .filter(registered -> !registered.descriptor().id().equals(id))
                .toList();
    }

    public synchronized ModuleState stateOf(String moduleId) {
        ModuleState state = states.get(moduleId);
        if (state == null) throw new IllegalArgumentException("Unknown AETHERIUM module: " + moduleId);
        return state;
    }

    public synchronized Map<String, ModuleState> states() {
        return Map.copyOf(states);
    }
}
