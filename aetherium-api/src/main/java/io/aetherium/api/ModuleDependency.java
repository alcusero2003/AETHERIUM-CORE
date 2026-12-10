package io.aetherium.api;
import java.util.Objects;
/** A dependency declared by a module. */
public record ModuleDependency(String id, String versionRange, boolean optional) {
    public ModuleDependency {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(versionRange, "versionRange");
        if (id.isBlank() || versionRange.isBlank()) throw new IllegalArgumentException("Dependency id and version range must not be blank");
    }
}
