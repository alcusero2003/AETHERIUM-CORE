package io.aetherium.core.fabric;

import io.aetherium.protocol.PacketEnvelope;
import io.aetherium.protocol.PacketEnvelopeCodec;
import io.aetherium.protocol.PacketType;
import io.aetherium.protocol.ProtocolVersion;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class AetheriumFabricClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static volatile boolean serverHandshakeComplete;

    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.playC2S().register(BridgePayload.ID, BridgePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BridgePayload.ID, BridgePayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(BridgePayload.ID, (payload, context) -> {
            try {
                PacketEnvelope packet = PacketEnvelopeCodec.decode(payload.bytes());
                if (packet.type() == PacketType.HANDSHAKE &&
                        packet.version().major() == ProtocolVersion.CURRENT.major() &&
                        packet.payload().length == 0) {
                    serverHandshakeComplete = true;
                    LOGGER.info("Connected to AETHERIUM Core protocol {}.{}",
                            packet.version().major(), packet.version().minor());
                }
            } catch (IOException | RuntimeException exception) {
                LOGGER.warn("Rejected malformed AETHERIUM server packet: {}", exception.getMessage());
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            serverHandshakeComplete = false;
            try {
                byte[] hello = PacketEnvelopeCodec.encode(
                        new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HELLO, new byte[0]));
                ClientPlayNetworking.send(new BridgePayload(hello));
                LOGGER.info("Sent AETHERIUM protocol hello.");
            } catch (IOException exception) {
                LOGGER.error("Could not encode AETHERIUM hello packet.", exception);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> serverHandshakeComplete = false);
        LOGGER.info("AETHERIUM client bridge initialized.");
    }

    public static boolean isServerHandshakeComplete() {
        return serverHandshakeComplete;
    }
}
