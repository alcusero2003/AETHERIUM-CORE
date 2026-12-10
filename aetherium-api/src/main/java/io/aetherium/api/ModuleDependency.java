package io.aetherium.api;

import java.util.Objects;

/** A dependency declared by a module. */
public record ModuleDependency(String id, String versionRange, boolean optional) {
    public ModuleDependency {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(versionRange, "versionRange");
        if (!id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*(?::[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*)?")) {
            throw new IllegalArgumentException("Invalid dependency module id: " + id);
        }
        VersionRange.parse(versionRange);
    }
}
