package io.aetherium.worlds.paper;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;

/** Bootstrap for the Paper-side world systems. Gameplay remains server-authoritative. */
public final class AetheriumWorldsPlugin extends JavaPlugin {
    private static final List<String> REQUIRED_SECTIONS = List.of(
            "system", "block-palette", "biomes", "blocks", "items", "interactions"
    );

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!validateConfiguration()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info("AETHERIUM World Systems " + getPluginMeta().getVersion()
                + " initialized: " + getConfig().getConfigurationSection("biomes").getKeys(false).size()
                + " virtual biomes, " + getConfig().getConfigurationSection("blocks").getKeys(false).size()
                + " custom block definitions, " + getConfig().getConfigurationSection("interactions").getKeys(false).size()
                + " interaction definitions.");
        getLogger().warning("Paper virtual biomes are region profiles, not new native Minecraft biome registry IDs.");
    }

    private boolean validateConfiguration() {
        for (String section : REQUIRED_SECTIONS) {
            if (getConfig().getConfigurationSection(section) == null) {
                getLogger().severe("Missing required configuration section: " + section);
                return false;
            }
        }
        if (getConfig().getInt("system.schema-version", -1) != 1) {
            getLogger().severe("Unsupported config schema-version. Expected 1.");
            return false;
        }
        var biomes = getConfig().getConfigurationSection("biomes");
        var blocks = getConfig().getConfigurationSection("blocks");
        var items = getConfig().getConfigurationSection("items");
        if (biomes.getKeys(false).isEmpty() || blocks.getKeys(false).isEmpty()) {
            getLogger().severe("At least one biome and one custom block definition are required.");
            return false;
        }
        for (String blockId : blocks.getKeys(false)) {
            String drop = blocks.getString(blockId + ".drop", "");
            String itemKey = drop.startsWith("aetherium:") ? drop.substring("aetherium:".length()) : "";
            if (itemKey.isBlank() || !items.contains(itemKey)) {
                getLogger().severe("Block '" + blockId + "' references an undefined AETHERIUM item drop: " + drop);
                return false;
            }
            int paletteIndex = blocks.getInt(blockId + ".palette-index", -1);
            if (paletteIndex < 0 || paletteIndex >= 400) {
                getLogger().severe("Block '" + blockId + "' has an invalid palette-index (expected 0..399).");
                return false;
            }
        }
        Map<String, Object> palette = getConfig().getConfigurationSection("block-palette").getValues(false);
        if (!"NOTE_BLOCK".equals(String.valueOf(palette.get("carrier")))) {
            getLogger().severe("This build currently supports NOTE_BLOCK as the custom-block carrier.");
            return false;
        }
        return true;
    }
}
