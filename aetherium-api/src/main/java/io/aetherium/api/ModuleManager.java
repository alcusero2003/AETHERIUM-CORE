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
 * <p>Dependency version ranges are retained as metadata in this first release;
 * range evaluation and dynamic module loading are intentionally not supported yet.</p>
 */
public final class ModuleManager {
    private final ModulePlatform runtimePlatform;
    private final ModuleContext context;
    private final Map<String, AetheriumModule> modules = new LinkedHashMap<>();
    private final Map<String, ModuleState> states = new LinkedHashMap<>();
    private List<AetheriumModule> enableOrder = List.of();

    public ModuleManager(ModulePlatform runtimePlatform, Logger logger) {
        this.runtimePlatform = Objects.requireNonNull(runtimePlatform, "runtimePlatform");
        if (runtimePlatform == ModulePlatform.SHARED) {
            throw new IllegalArgumentException("Runtime platform must be PAPER or FABRIC");
        }
        this.context = new ModuleContext(Objects.requireNonNull(logger, "logger"));
    }

    public synchronized void register(AetheriumModule module) {
        Objects.requireNonNull(module, "module");
        if (!enableOrder.isEmpty()) {
            throw new IllegalStateException("Cannot register modules after lifecycle startup");
        }
        ModuleDescriptor descriptor = Objects.requireNonNull(module.descriptor(), "module descriptor");
        String id = descriptor.id();
        if (modules.putIfAbsent(id, module) != null) {
            throw new IllegalArgumentException("Duplicate AETHERIUM module id: " + id);
        }
        states.put(id, ModuleState.DISCOVERED);
    }

    /** Validates platform/dependency presence and returns a stable topological order. */
    public synchronized List<ModuleDescriptor> validateAndOrder() {
        Map<String, Integer> marks = new HashMap<>();
        List<AetheriumModule> ordered = new ArrayList<>();
        for (String id : modules.keySet()) {
            visit(id, marks, ordered);
        }
        for (AetheriumModule module : ordered) {
            states.put(module.descriptor().id(), ModuleState.VALIDATED);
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

        marks.put(id, 1);
        for (ModuleDependency dependency : descriptor.dependencies()) {
            AetheriumModule dependencyModule = modules.get(dependency.id());
            if (dependencyModule == null) {
                if (dependency.optional()) continue;
                throw new IllegalStateException("Module " + id + " requires missing dependency " + dependency.id());
            }
            visit(dependency.id(), marks, ordered);
        }
        marks.put(id, 2);
        ordered.add(module);
    }

    /** Enables modules in dependency order; on failure, rolls back already-enabled modules. */
    public synchronized void enableAll() {
        if (enableOrder.isEmpty() && !modules.isEmpty()) validateAndOrder();
        List<AetheriumModule> enabled = new ArrayList<>();
        try {
            for (AetheriumModule module : enableOrder) {
                String id = module.descriptor().id();
                module.onEnable(context);
                states.put(id, ModuleState.ENABLED);
                enabled.add(module);
                context.logger().info("Enabled AETHERIUM module " + id + " " + module.descriptor().version());
            }
        } catch (RuntimeException failure) {
            states.put(moduleIdForFailure(enabled, failure), ModuleState.FAILED);
            Collections.reverse(enabled);
            for (AetheriumModule module : enabled) {
                try {
                    module.onDisable(context);
                    states.put(module.descriptor().id(), ModuleState.DISABLED);
                } catch (RuntimeException rollbackFailure) {
                    context.logger().log(Level.SEVERE, "Rollback failed for module " +
                            module.descriptor().id(), rollbackFailure);
                }
            }
            throw new IllegalStateException("AETHERIUM module startup failed; enabled modules were rolled back", failure);
        }
    }

    private String moduleIdForFailure(List<AetheriumModule> enabled, RuntimeException failure) {
        // The failing module is the first ordered module not already enabled.
        for (AetheriumModule module : enableOrder) {
            if (!enabled.contains(module)) return module.descriptor().id();
        }
        return "module-manager";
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

    public synchronized ModuleState stateOf(String moduleId) {
        ModuleState state = states.get(moduleId);
        if (state == null) throw new IllegalArgumentException("Unknown AETHERIUM module: " + moduleId);
        return state;
    }

    public synchronized Map<String, ModuleState> states() {
        return Map.copyOf(states);
    }
}
