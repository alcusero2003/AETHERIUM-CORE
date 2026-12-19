package io.aetherium.core.paper;

import io.aetherium.api.AetheriumModule;
import io.aetherium.api.ModuleDescriptor;
import io.aetherium.api.ModuleManager;
import io.aetherium.api.ModuleRegistry;
import io.aetherium.api.ModulePlatform;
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
import java.util.concurrent.ConcurrentHashMap;

public final class AetheriumCorePlugin extends JavaPlugin implements PluginMessageListener, Listener {
    public static final String CHANNEL = "aetherium:main";
    private static final long HELLO_COOLDOWN_NANOS = 1_000_000_000L;
    private final Map<UUID, Long> lastHelloAt = new ConcurrentHashMap<>();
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
        lastHelloAt.remove(event.getPlayer().getUniqueId());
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

        if (incoming.type() != PacketType.HELLO ||
                incoming.version().major() != ProtocolVersion.CURRENT.major() ||
                incoming.payload().length != 0) {
            return;
        }

        long now = System.nanoTime();
        Long previous = lastHelloAt.get(player.getUniqueId());
        if (previous != null && now - previous < HELLO_COOLDOWN_NANOS) {
            return;
        }
        lastHelloAt.put(player.getUniqueId(), now);

        try {
            byte[] response = PacketEnvelopeCodec.encode(
                    new PacketEnvelope(ProtocolVersion.CURRENT, PacketType.HANDSHAKE, new byte[0]));
            player.sendPluginMessage(this, CHANNEL, response);
        } catch (IOException exception) {
            getLogger().warning("Could not encode AETHERIUM handshake: " + exception.getMessage());
        }
    }
}
