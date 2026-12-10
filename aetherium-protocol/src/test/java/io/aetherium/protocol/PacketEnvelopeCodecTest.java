package io.aetherium.protocol;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class PacketEnvelopeCodecTest {
    @Test
    void roundTripsEnvelopeAndPayload() throws IOException {
        byte[] payload = {0, 1, 2, -1, 42};
        PacketEnvelope original = new PacketEnvelope(
                new ProtocolVersion(1, 3), PacketType.UI_ACTION, payload);

        PacketEnvelope decoded = PacketEnvelopeCodec.decode(PacketEnvelopeCodec.encode(original));

        assertEquals(original.version(), decoded.version());
        assertEquals(original.type(), decoded.type());
        assertArrayEquals(payload, decoded.payload());
    }

    @Test
    void envelopeDefensivelyCopiesPayload() {
        byte[] source = {1, 2, 3};
        PacketEnvelope envelope = new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HELLO, source);
        source[0] = 99;

        byte[] returned = envelope.payload();
        returned[1] = 99;

        assertArrayEquals(new byte[] {1, 2, 3}, envelope.payload());
    }

    @Test
    void rejectsInvalidMagic() throws IOException {
        byte[] encoded = PacketEnvelopeCodec.encode(
                new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HELLO, new byte[0]));
        encoded[0] = 0;

        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(encoded));
    }

    @Test
    void rejectsUnknownPacketType() throws IOException {
        byte[] encoded = PacketEnvelopeCodec.encode(
                new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HELLO, new byte[0]));
        encoded[6] = 127;

        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(encoded));
    }

    @Test
    void rejectsPayloadLengthMismatchAndTrailingBytes() throws IOException {
        byte[] encoded = PacketEnvelopeCodec.encode(
                new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HELLO, new byte[] {7}));
        byte[] trailing = Arrays.copyOf(encoded, encoded.length + 1);

        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(trailing));
        encoded[10] = 2;
        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(encoded));
    }

    @Test
    void rejectsPayloadLargerThanProtocolLimit() {
        byte[] oversized = new byte[PacketEnvelopeCodec.MAX_PAYLOAD_BYTES + 1];
        PacketEnvelope envelope = new PacketEnvelope(
                ProtocolVersion.CURRENT, PacketType.SYNC_RESPONSE, oversized);

        assertThrows(IOException.class, () -> PacketEnvelopeCodec.encode(envelope));
    }

    @Test
    void rejectsPacketsOutsideAllowedSize() {
        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(new byte[0]));
        assertThrows(IOException.class, () -> PacketEnvelopeCodec.decode(
                new byte[PacketEnvelopeCodec.MAX_PAYLOAD_BYTES + 10]));
    }
}
