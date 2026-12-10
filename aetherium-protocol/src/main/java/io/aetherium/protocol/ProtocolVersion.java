package io.aetherium.protocol;
/** Explicit wire-protocol version, independent from plugin and mod versions. */
public record ProtocolVersion(int major, int minor) {
    public static final ProtocolVersion CURRENT = new ProtocolVersion(1, 0);
    public ProtocolVersion {
        if (major < 1 || minor < 0) throw new IllegalArgumentException("Invalid protocol version");
    }
}
