package io.aetherium.protocol;
import java.util.Objects;
/** Immutable packet envelope. Payload encoding is intentionally transport-neutral. */
public record PacketEnvelope(ProtocolVersion version, PacketType type, byte[] payload) {
    public PacketEnvelope {
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(type, "type");
        payload = Objects.requireNonNull(payload, "payload").clone();
    }
    @Override public byte[] payload() { return payload.clone(); }
}
