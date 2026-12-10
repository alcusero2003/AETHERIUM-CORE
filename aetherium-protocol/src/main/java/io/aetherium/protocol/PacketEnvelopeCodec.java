package io.aetherium.protocol;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Strict, bounded binary codec shared by Paper and Fabric transports. */
public final class PacketEnvelopeCodec {
    private static final int MAGIC = 0x41455448; // AETH
    public static final int MAX_PAYLOAD_BYTES = 16_384;
    private static final int HEADER_BYTES = 4 + 1 + 1 + 1 + 4;

    private PacketEnvelopeCodec() {}

    public static byte[] encode(PacketEnvelope envelope) throws IOException {
        byte[] payload = envelope.payload();
        if (payload.length > MAX_PAYLOAD_BYTES) {
            throw new IOException("AETHERIUM payload exceeds " + MAX_PAYLOAD_BYTES + " bytes");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(HEADER_BYTES + payload.length);
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(MAGIC);
            out.writeByte(envelope.version().major());
            out.writeByte(envelope.version().minor());
            out.writeByte(envelope.type().wireId());
            out.writeInt(payload.length);
            out.write(payload);
        }
        return bytes.toByteArray();
    }

    public static PacketEnvelope decode(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length < HEADER_BYTES || bytes.length > HEADER_BYTES + MAX_PAYLOAD_BYTES) {
            throw new IOException("Invalid AETHERIUM packet size");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid AETHERIUM packet magic");
            ProtocolVersion version = new ProtocolVersion(in.readUnsignedByte(), in.readUnsignedByte());
            PacketType type = PacketType.fromWireId(in.readUnsignedByte());
            int length = in.readInt();
            if (length < 0 || length > MAX_PAYLOAD_BYTES || length != in.available()) {
                throw new IOException("Invalid AETHERIUM payload length");
            }
            byte[] payload = in.readNBytes(length);
            if (payload.length != length) throw new IOException("Truncated AETHERIUM payload");
            return new PacketEnvelope(version, type, payload);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid AETHERIUM packet header", exception);
        }
    }
}
