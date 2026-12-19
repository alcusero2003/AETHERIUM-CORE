package io.aetherium.core.paper;

import io.aetherium.api.AetheriumModule;
import io.aetherium.api.ModuleDescriptor;
import io.aetherium.api.ModuleManager;
import io.aetherium.api.ModuleRegistry;
import io.aetherium.api.ModulePlatform;
import io.aetherium.protocol.ModuleInfo;
import io.aetherium.protocol.ModuleListCodec;
import io.aetherium.protocol.PacketEnvelope;
import io.aetherium.protocol.PacketEnvelopeCodec;
import io.aetherium.protocol.PacketType;
import io.aetherium.protocol.ProtocolVersion;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AetheriumCorePlugin extends JavaPlugin implements PluginMessageListener, Listener {
    public static final String CHANNEL = "aetherium:main";
    private static final long HELLO_COOLDOWN_NANOS = 1_000_000_000L;
    private final Map<UUID, Long> lastHelloAt = new ConcurrentHashMap<>();
    private final Set<UUID> connectedClients = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastModuleAnnouncementAt = new ConcurrentHashMap<>();
    private final Map<UUID, List<ModuleInfo>> clientModules = new ConcurrentHashMap<>();
    private ModuleManager moduleManager;
    private AetheriumAiBridge aiBridge;
    private AetheriumModule aiModule;

    @Override
    public void onEnable() {
        String coreVersion = getDescription().getVersion();
        moduleManager = new ModuleManager(ModulePlatform.PAPER, coreVersion, getLogger());
        getServer().getServicesManager().register(
                ModuleRegistry.class, moduleManager, this, ServicePriority.Normal);
        moduleManager.enableAll();

        aiBridge = new AetheriumAiBridge(this);
        if (aiBridge.refresh()) {
            getLogger().info("AETHERIUM-AI service discovered and connected.");
            org.bukkit.plugin.Plugin aiPlugin = getServer().getPluginManager().getPlugin("AetheriumAI");
            if (aiPlugin != null) {
                aiModule = () -> new ModuleDescriptor(
                        "aetherium:ai", aiPlugin.getDescription().getVersion(),
                        ModulePlatform.PAPER, "^0.4.0", List.of());
                moduleManager.register(aiModule);
                moduleManager.enableAll();
            }
        } else {
            getLogger().info("AETHERIUM-AI not present; continuing in standalone mode.");
        }

        if (getCommand("aetherium") != null) {
            AetheriumCoreCommand executor = new AetheriumCoreCommand(this, aiBridge);
            getCommand("aetherium").setExecutor(executor);
            getCommand("aetherium").setTabCompleter(executor);
        } else {
            getLogger().severe("Command 'aetherium' is missing from plugin.yml");
        }

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getLogger().info("AETHERIUM Core " + coreVersion + " enabled. Protocol " +
                ProtocolVersion.CURRENT.major() + "." + ProtocolVersion.CURRENT.minor());
    }

    @Override
    public void onDisable() {
        if (moduleManager != null) {
            if (aiModule != null) {
                moduleManager.unregister(aiModule);
                aiModule = null;
            }
            moduleManager.disableAll();
            getServer().getServicesManager().unregister(ModuleRegistry.class, moduleManager);
        }
        getServer().getMessenger().unregisterIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        lastHelloAt.clear();
        connectedClients.clear();
        lastModuleAnnouncementAt.clear();
        clientModules.clear();
        aiBridge = null;
        getLogger().info("AETHERIUM Core disabled.");
    }

    public ModuleRegistry getModuleManager() {
        if (moduleManager == null) {
            throw new IllegalStateException("AETHERIUM Core module manager is not initialized");
        }
        return moduleManager;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        lastHelloAt.remove(playerId);
        connectedClients.remove(playerId);
        lastModuleAnnouncementAt.remove(playerId);
        clientModules.remove(playerId);
    }

    /** Returns client-announced module metadata; it is informational, never an authority grant. */
    public List<ModuleInfo> getClientModules(UUID playerId) {
        return clientModules.getOrDefault(playerId, List.of());
    }

    /** Use only for presentation/capability negotiation, never to authorize gameplay actions. */
    public boolean hasClientModule(UUID playerId, String moduleId) {
        return getClientModules(playerId).stream().anyMatch(module -> module.id().equals(moduleId));
    }

    private void sendServerModules(Player player) throws IOException {
        List<ModuleInfo> modules = moduleManager.descriptors().stream()
                .map(descriptor -> new ModuleInfo(descriptor.id(), descriptor.version()))
                .toList();
        byte[] payload = ModuleListCodec.encode(modules);
        byte[] response = PacketEnvelopeCodec.encode(
                new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.MODULES_ACK, payload));
        player.sendPluginMessage(this, CHANNEL, response);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!CHANNEL.equals(channel) || message == null ||
                message.length == 0 || message.length > PacketEnvelopeCodec.MAX_PAYLOAD_BYTES + 11) {
            return;
        }

        final PacketEnvelope incoming;
        try {
            incoming = PacketEnvelopeCodec.decode(message);
        } catch (IOException | RuntimeException exception) {
            getLogger().fine("Rejected malformed AETHERIUM packet from " + player.getUniqueId());
            return;
        }

        if (incoming.version().major() != ProtocolVersion.CURRENT.major()) {
            return;
        }

        UUID playerId = player.getUniqueId();
        if (incoming.type() == PacketType.HELLO) {
            if (incoming.payload().length != 0) return;
            long now = System.nanoTime();
            Long previous = lastHelloAt.get(playerId);
            if (previous != null && now - previous < HELLO_COOLDOWN_NANOS) return;
            lastHelloAt.put(playerId, now);
            connectedClients.add(playerId);
            lastModuleAnnouncementAt.remove(playerId);
            clientModules.remove(playerId);
            try {
                byte[] response = PacketEnvelopeCodec.encode(
                        new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HANDSHAKE, new byte[0]));
                player.sendPluginMessage(this, CHANNEL, response);
            } catch (IOException exception) {
                getLogger().warning("Could not encode AETHERIUM handshake: " + exception.getMessage());
            }
            return;
        }

        if (incoming.type() == PacketType.MODULES_ANNOUNCE && connectedClients.contains(playerId)
                && !clientModules.containsKey(playerId)) {
            long now = System.nanoTime();
            Long previous = lastModuleAnnouncementAt.get(playerId);
            if (previous != null && now - previous < HELLO_COOLDOWN_NANOS) return;
            lastModuleAnnouncementAt.put(playerId, now);
            try {
                List<ModuleInfo> announced = ModuleListCodec.decode(incoming.payload());
                clientModules.put(playerId, announced);
                sendServerModules(player);
                getLogger().fine("Received " + announced.size() + " client module descriptors from " + playerId);
            } catch (IOException | RuntimeException exception) {
                getLogger().fine("Rejected invalid AETHERIUM module announcement from " + playerId
                        + ": " + exception.getMessage());
            }
        }
    }
}
