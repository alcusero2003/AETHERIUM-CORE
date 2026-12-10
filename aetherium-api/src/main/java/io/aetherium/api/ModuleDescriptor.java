package io.aetherium.api;
import java.util.List;
import java.util.Objects;
/** Immutable identity and compatibility metadata for a module. */
public record ModuleDescriptor(String id, String version, ModulePlatform platform, String requiredCoreApi, List<ModuleDependency> dependencies) {
    public ModuleDescriptor {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(platform, "platform");
        Objects.requireNonNull(requiredCoreApi, "requiredCoreApi");
        dependencies = List.copyOf(Objects.requireNonNull(dependencies, "dependencies"));
        if (id.isBlank() || version.isBlank() || requiredCoreApi.isBlank()) throw new IllegalArgumentException("Module identity and compatibility fields must not be blank");
    }
}
