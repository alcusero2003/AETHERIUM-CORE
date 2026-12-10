package io.aetherium.core.paper;

import io.aetherium.protocol.PacketEnvelope;
import io.aetherium.protocol.PacketEnvelopeCodec;
import io.aetherium.protocol.PacketType;
import io.aetherium.protocol.ProtocolVersion;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AetheriumCorePlugin extends JavaPlugin implements PluginMessageListener, Listener {
    public static final String CHANNEL = "aetherium:main";
    private static final long HELLO_COOLDOWN_NANOS = 1_000_000_000L;
    private final Map<UUID, Long> lastHelloAt = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getLogger().info("AETHERIUM Core 0.1.0 enabled. Protocol " +
                ProtocolVersion.CURRENT.major() + "." + ProtocolVersion.CURRENT.minor());
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        lastHelloAt.clear();
        getLogger().info("AETHERIUM Core disabled.");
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
