package io.aetherium.protocol;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bounded codec for the optional module-list exchange after a successful handshake. */
public final class ModuleListCodec {
    public static final int MAX_MODULES = 64;
    private static final int MAX_ID_BYTES = 128;
    private static final int MAX_VERSION_BYTES = 32;

    private ModuleListCodec() {}

    public static byte[] encode(List<ModuleInfo> modules) throws IOException {
        if (modules == null || modules.size() > MAX_MODULES) {
            throw new IOException("Invalid AETHERIUM module count");
        }
        Set<String> ids = new HashSet<>();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeByte(modules.size());
            for (ModuleInfo module : modules) {
                if (module == null || !ids.add(module.id())) {
                    throw new IOException("Null or duplicate AETHERIUM module");
                }
                writeString(out, module.id(), MAX_ID_BYTES);
                writeString(out, module.version(), MAX_VERSION_BYTES);
            }
        }
        if (bytes.size() > PacketEnvelopeCodec.MAX_PAYLOAD_BYTES) {
            throw new IOException("AETHERIUM module list exceeds protocol payload limit");
        }
        return bytes.toByteArray();
    }

    public static List<ModuleInfo> decode(byte[] payload) throws IOException {
        if (payload == null || payload.length < 1 ||
                payload.length > PacketEnvelopeCodec.MAX_PAYLOAD_BYTES) {
            throw new IOException("Invalid AETHERIUM module-list size");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload))) {
            int count = in.readUnsignedByte();
            if (count > MAX_MODULES) throw new IOException("Too many AETHERIUM modules");
            List<ModuleInfo> modules = new ArrayList<>(count);
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < count; i++) {
                String id = readString(in, MAX_ID_BYTES);
                String version = readString(in, MAX_VERSION_BYTES);
                if (!ids.add(id)) throw new IOException("Duplicate AETHERIUM module id: " + id);
                try {
                    modules.add(new ModuleInfo(id, version));
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid AETHERIUM module descriptor", exception);
                }
            }
            if (in.available() != 0) throw new IOException("Trailing bytes in AETHERIUM module list");
            return List.copyOf(modules);
        }
    }

    private static void writeString(DataOutputStream out, String value, int maxBytes) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        if (encoded.length == 0 || encoded.length > maxBytes) {
            throw new IOException("Invalid AETHERIUM module field length");
        }
        out.writeShort(encoded.length);
        out.write(encoded);
    }

    private static String readString(DataInputStream in, int maxBytes) throws IOException {
        int length = in.readUnsignedShort();
        if (length == 0 || length > maxBytes || length > in.available()) {
            throw new IOException("Invalid AETHERIUM module field length");
        }
        byte[] encoded = in.readNBytes(length);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(encoded)).toString();
        } catch (CharacterCodingException exception) {
            throw new IOException("Invalid UTF-8 in AETHERIUM module list", exception);
        }
    }
}
