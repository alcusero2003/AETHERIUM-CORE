package io.aetherium.core.fabric;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Fabric transport wrapper for the platform-neutral AETHERIUM packet bytes. */
public record BridgePayload(byte[] bytes) implements CustomPayload {
    public static final Id<BridgePayload> ID = new Id<>(Identifier.of("aetherium", "main"));
    public static final int MAX_BYTES = 16_393;
    public static final PacketCodec<RegistryByteBuf, BridgePayload> CODEC =
            PacketCodec.of(BridgePayload::write, BridgePayload::new);

    public BridgePayload {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("Invalid AETHERIUM bridge payload size");
        }
        bytes = bytes.clone();
    }

    private BridgePayload(RegistryByteBuf buffer) {
        this(readBytes(buffer));
    }

    private void write(RegistryByteBuf buffer) {
        buffer.writeVarInt(bytes.length);
        buffer.writeBytes(bytes);
    }

    private static byte[] readBytes(RegistryByteBuf buffer) {
        int length = buffer.readVarInt();
        if (length < 1 || length > MAX_BYTES || length > buffer.readableBytes()) {
            throw new IllegalArgumentException("Invalid AETHERIUM bridge payload length");
        }
        byte[] data = new byte[length];
        buffer.readBytes(data);
        return data;
    }

    @Override
    public byte[] bytes() {
        return bytes.clone();
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
