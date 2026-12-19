package io.aetherium.protocol;

import java.util.Objects;

/** Public, non-authoritative module identity announced during client/server negotiation. */
public record ModuleInfo(String id, String version) {
    public ModuleInfo {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(version, "version");
        if (!id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*(?::[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*)?")) {
            throw new IllegalArgumentException("Invalid module id: " + id);
        }
        if (!version.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)")) {
            throw new IllegalArgumentException("Invalid module version: " + version);
        }
    }
}
