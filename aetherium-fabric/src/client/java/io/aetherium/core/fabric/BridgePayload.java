package io.aetherium.core.fabric;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Fabric transport wrapper for the platform-neutral AETHERIUM packet bytes. */
public record BridgePayload(byte[] bytes) implements CustomPacketPayload {
    public static final Type<BridgePayload> ID = new Type<>(ResourceLocation.fromNamespaceAndPath("aetherium", "main"));
    public static final int MAX_BYTES = 16_393;
    public static final StreamCodec<RegistryFriendlyByteBuf, BridgePayload> CODEC =
            StreamCodec.ofMember(BridgePayload::write, BridgePayload::new);

    public BridgePayload {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("Invalid AETHERIUM bridge payload size");
        }
        bytes = bytes.clone();
    }

    private BridgePayload(RegistryFriendlyByteBuf buffer) {
        this(readBytes(buffer));
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(bytes.length);
        buffer.writeBytes(bytes);
    }

    private static byte[] readBytes(RegistryFriendlyByteBuf buffer) {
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
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
