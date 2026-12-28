package io.aetherium.core.fabric;

import io.aetherium.api.AetheriumModule;
import io.aetherium.api.ModuleManager;
import io.aetherium.api.ModuleRegistry;
import io.aetherium.api.ModulePlatform;
import io.aetherium.protocol.ModuleInfo;
import io.aetherium.protocol.ModuleListCodec;
import io.aetherium.protocol.PacketEnvelope;
import io.aetherium.protocol.PacketEnvelopeCodec;
import io.aetherium.protocol.PacketType;
import io.aetherium.protocol.ProtocolVersion;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public final class AetheriumFabricClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static volatile boolean serverHandshakeComplete;
    private static volatile ModuleRegistry moduleManager;
    private static volatile List<ModuleInfo> connectedServerModules = List.of();

    @Override
    public void onInitializeClient() {
        String coreApiVersion = FabricLoader.getInstance().getModContainer(MOD_ID)
                .orElseThrow(() -> new IllegalStateException("AETHERIUM Fabric metadata is unavailable"))
                .getMetadata().getVersion().getFriendlyString();
        moduleManager = new ModuleManager(
                ModulePlatform.FABRIC,
                coreApiVersion,
                java.util.logging.Logger.getLogger("AETHERIUM-Fabric"));
        moduleManager.enableAll();

        PayloadTypeRegistry.serverboundPlay().register(BridgePayload.ID, BridgePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BridgePayload.ID, BridgePayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(BridgePayload.ID, (payload, context) -> {
            try {
                PacketEnvelope packet = PacketEnvelopeCodec.decode(payload.bytes());
                if (packet.version().major() != ProtocolVersion.CURRENT.major()) return;
                if (packet.type() == PacketType.HANDSHAKE && packet.payload().length == 0) {
                    context.client().execute(() -> {
                        serverHandshakeComplete = true;
                        LOGGER.info("Connected to AETHERIUM Core protocol {}.{}",
                                packet.version().major(), packet.version().minor());
                        sendClientModuleList();
                    });
                } else if (packet.type() == PacketType.MODULES_ACK) {
                    connectedServerModules = ModuleListCodec.decode(packet.payload());
                    LOGGER.info("Server announced {} AETHERIUM modules.", connectedServerModules.size());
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

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            serverHandshakeComplete = false;
            connectedServerModules = List.of();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ModuleRegistry manager = moduleManager;
            if (manager != null) manager.disableAll();
        });
        LOGGER.info("AETHERIUM client bridge {} initialized.", coreApiVersion);
    }

    private static void sendClientModuleList() {
        try {
            List<ModuleInfo> modules = getModuleManager().descriptors().stream()
                    .map(descriptor -> new ModuleInfo(descriptor.id(), descriptor.version()))
                    .toList();
            byte[] payload = ModuleListCodec.encode(modules);
            byte[] packet = PacketEnvelopeCodec.encode(
                    new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.MODULES_ANNOUNCE, payload));
            ClientPlayNetworking.send(new BridgePayload(packet));
            LOGGER.info("Announced {} AETHERIUM client modules to the server.", modules.size());
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not announce AETHERIUM client modules.", exception);
        }
    }

    /** Client modules announced by the connected Paper server. Informational only. */
    public static List<ModuleInfo> getConnectedServerModules() {
        return List.copyOf(connectedServerModules);
    }

    public static boolean hasServerModule(String moduleId) {
        return connectedServerModules.stream().anyMatch(module -> module.id().equals(moduleId));
    }

    /** Access the registry from a Fabric client mod that depends on AETHERIUM Core. */
    public static ModuleRegistry getModuleManager() {
        ModuleRegistry manager = moduleManager;
        if (manager == null) {
            throw new IllegalStateException("AETHERIUM Fabric module manager is not initialized");
        }
        return manager;
    }

    /** Register and activate a module from a dependent Fabric client mod. */
    public static void registerModule(AetheriumModule module) {
        ModuleRegistry manager = getModuleManager();
        manager.register(module);
        try {
            manager.enableAll();
        } catch (RuntimeException failure) {
            try {
                manager.unregister(module);
            } catch (RuntimeException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    /** Unregister a module when its owning integration is shut down. */
    public static void unregisterModule(AetheriumModule module) {
        getModuleManager().unregister(module);
    }

    public static boolean isServerHandshakeComplete() {
        return serverHandshakeComplete;
    }
}
