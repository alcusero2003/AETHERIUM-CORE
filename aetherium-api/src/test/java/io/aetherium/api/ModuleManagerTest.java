package io.aetherium.api;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class ModuleManagerTest {
    private static final Logger LOGGER = Logger.getLogger("aetherium-test");

    private static AetheriumModule module(String id, List<ModuleDependency> dependencies, List<String> events) {
        ModuleDescriptor descriptor = new ModuleDescriptor(id, "0.1.0", ModulePlatform.SHARED, "0.1.0", dependencies);
        return new AetheriumModule() {
            @Override public ModuleDescriptor descriptor() { return descriptor; }
            @Override public void onEnable(ModuleContext context) { events.add("+" + id); }
            @Override public void onDisable(ModuleContext context) { events.add("-" + id); }
        };
    }

    @Test
    void enablesInDependencyOrderAndDisablesInReverse() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        manager.register(module("economy", List.of(new ModuleDependency("core-data", "*", false)), events));
        manager.register(module("core-data", List.of(), events));

        manager.enableAll();
        assertEquals(List.of("+core-data", "+economy"), events);
        assertEquals(ModuleState.ENABLED, manager.stateOf("economy"));

        manager.disableAll();
        assertEquals(List.of("+core-data", "+economy", "-economy", "-core-data"), events);
        assertEquals(ModuleState.DISABLED, manager.stateOf("core-data"));
    }

    @Test
    void rejectsMissingRequiredDependency() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        manager.register(module("economy", List.of(new ModuleDependency("missing", "*", false)), new ArrayList<>()));
        assertThrows(IllegalStateException.class, manager::validateAndOrder);
    }

    @Test
    void ignoresMissingOptionalDependency() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        manager.register(module("economy", List.of(new ModuleDependency("metrics", "*", true)), new ArrayList<>()));
        assertEquals(List.of("economy"), manager.validateAndOrder().stream().map(ModuleDescriptor::id).toList());
    }

    @Test
    void rejectsCircularDependencies() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        List<String> events = new ArrayList<>();
        manager.register(module("alpha", List.of(new ModuleDependency("beta", "*", false)), events));
        manager.register(module("beta", List.of(new ModuleDependency("alpha", "*", false)), events));
        assertThrows(IllegalStateException.class, manager::validateAndOrder);
    }

    @Test
    void rejectsModulesForAnotherPlatform() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        ModuleDescriptor descriptor = new ModuleDescriptor("fabric-only", "0.1.0", ModulePlatform.FABRIC, "0.1.0", List.of());
        manager.register(new AetheriumModule() { @Override public ModuleDescriptor descriptor() { return descriptor; } });
        assertThrows(IllegalStateException.class, manager::validateAndOrder);
    }

    @Test
    void rejectsDuplicateIds() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        List<String> events = new ArrayList<>();
        manager.register(module("economy", List.of(), events));
        assertThrows(IllegalArgumentException.class, () -> manager.register(module("economy", List.of(), events)));
    }

    @Test
    void rollsBackPreviouslyEnabledModulesWhenStartupFails() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        manager.register(module("base", List.of(), events));

        ModuleDescriptor failingDescriptor = new ModuleDescriptor(
                "fails", "0.1.0", ModulePlatform.SHARED, "0.1.0",
                List.of(new ModuleDependency("base", "*", false)));
        manager.register(new AetheriumModule() {
            @Override public ModuleDescriptor descriptor() { return failingDescriptor; }
            @Override public void onEnable(ModuleContext context) {
                events.add("+fails");
                throw new IllegalStateException("simulated startup failure");
            }
            @Override public void onDisable(ModuleContext context) { events.add("-fails"); }
        });

        assertThrows(IllegalStateException.class, manager::enableAll);
        assertEquals(List.of("+base", "+fails", "-fails", "-base"), events);
        assertEquals(ModuleState.DISABLED, manager.stateOf("base"));
        assertEquals(ModuleState.FAILED, manager.stateOf("fails"));
        assertThrows(IllegalStateException.class, manager::enableAll);
        assertEquals(List.of("+base", "+fails", "-fails", "-base"), events);
    }

    @Test
    void rejectsIncompatibleDependencyVersion() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        List<String> events = new ArrayList<>();
        manager.register(module("base", List.of(), events));
        ModuleDescriptor descriptor = new ModuleDescriptor(
                "addon", "0.1.0", ModulePlatform.SHARED, "0.1.0",
                List.of(new ModuleDependency("base", ">=1.0.0 <2.0.0", false)));
        manager.register(new AetheriumModule() {
            @Override public ModuleDescriptor descriptor() { return descriptor; }
        });
        assertThrows(IllegalStateException.class, manager::validateAndOrder);
    }

    @Test
    void rejectsIncompatibleCoreApiVersion() {
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        ModuleDescriptor descriptor = new ModuleDescriptor(
                "future-module", "0.1.0", ModulePlatform.SHARED, ">=1.0.0", List.of());
        manager.register(new AetheriumModule() {
            @Override public ModuleDescriptor descriptor() { return descriptor; }
        });
        assertThrows(IllegalStateException.class, manager::validateAndOrder);
    }

    @Test
    void acceptsNamespacedModuleIds() {
        ModuleDescriptor descriptor = new ModuleDescriptor(
                "aetherium:economy", "0.1.0", ModulePlatform.SHARED, "0.1.0", List.of());
        assertEquals("aetherium:economy", descriptor.id());
        assertDoesNotThrow(() -> new ModuleDependency("aetherium:core-data", "*", false));
    }

    @Test
    void registersAndEnablesAdditionalModulesWithoutRestartingExistingOnes() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        manager.register(module("base", List.of(), events));
        manager.enableAll();

        manager.register(module("addon", List.of(new ModuleDependency("base", "*", false)), events));
        manager.enableAll();

        assertEquals(List.of("+base", "+addon"), events);
        assertEquals(ModuleState.ENABLED, manager.stateOf("base"));
        assertEquals(ModuleState.ENABLED, manager.stateOf("addon"));

        manager.disableAll();
        assertEquals(List.of("+base", "+addon", "-addon", "-base"), events);
    }

    @Test
    void unregistersModulesInDependencySafeOrder() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.1.0", LOGGER);
        AetheriumModule base = module("base", List.of(), events);
        AetheriumModule addon = module("addon", List.of(new ModuleDependency("base", "*", false)), events);
        manager.register(base);
        manager.register(addon);
        manager.enableAll();

        assertThrows(IllegalStateException.class, () -> manager.unregister(base));
        manager.unregister(addon);
        manager.unregister(base);

        assertEquals(List.of("+base", "+addon", "-addon", "-base"), events);
        assertThrows(IllegalArgumentException.class, () -> manager.stateOf("base"));
    }

    @Test
    void exposesImmutableSnapshotOfRegisteredModuleDescriptors() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = new ModuleManager(ModulePlatform.PAPER, "0.4.0", LOGGER);
        manager.register(module("aetherium:worlds", List.of(), events));

        List<ModuleDescriptor> descriptors = manager.descriptors();
        assertEquals(List.of("aetherium:worlds"),
                descriptors.stream().map(ModuleDescriptor::id).toList());
        assertThrows(UnsupportedOperationException.class, descriptors::clear);

        manager.register(module("aetherium:motd", List.of(), events));
        assertEquals(List.of("aetherium:worlds"),
                descriptors.stream().map(ModuleDescriptor::id).toList());
        assertEquals(List.of("aetherium:worlds", "aetherium:motd"),
                manager.descriptors().stream().map(ModuleDescriptor::id).toList());
    }
}
