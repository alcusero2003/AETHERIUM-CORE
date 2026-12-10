package io.aetherium.api;

import java.util.List;
import java.util.Map;

/** Public lifecycle contract exposed to trusted platform-specific module providers. */
public interface ModuleRegistry {
    void register(AetheriumModule module);
    void unregister(AetheriumModule module);
    List<ModuleDescriptor> validateAndOrder();
    void enableAll();
    void disableAll();
    ModuleState stateOf(String moduleId);
    Map<String, ModuleState> states();
}
