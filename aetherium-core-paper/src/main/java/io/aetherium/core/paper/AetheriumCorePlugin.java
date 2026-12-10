package io.aetherium.core.paper;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
public final class AetheriumCorePlugin extends JavaPlugin implements PluginMessageListener {
    public static final String CHANNEL = "aetherium:main";
    private static final int MAX_PLUGIN_MESSAGE_BYTES = 32_767;
    @Override public void onEnable() {
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getLogger().info("AETHERIUM Core 0.1.0 enabled. Protocol channel registered.");
    }
    @Override public void onDisable() {
        getServer().getMessenger().unregisterIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        getLogger().info("AETHERIUM Core disabled.");
    }
    @Override public void onPluginMessageReceived(String channel, org.bukkit.entity.Player player, byte[] message) {
        if (!CHANNEL.equals(channel) || message.length == 0 || message.length > MAX_PLUGIN_MESSAGE_BYTES) return;
        // Packet decoding and handshake will be added after the wire schema is finalized.
    }
}
