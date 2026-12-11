package io.aetherium.worlds.paper;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
                + " custom block definitions, " + getConfig().getConfigurationSection("items").getKeys(false).size()
                + " item definitions, " + getConfig().getConfigurationSection("interactions").getKeys(false).size()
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
        var interactions = getConfig().getConfigurationSection("interactions");
        if (biomes.getKeys(false).isEmpty() || blocks.getKeys(false).isEmpty() || items.getKeys(false).isEmpty()) {
            getLogger().severe("At least one biome, block and item definition are required.");
            return false;
        }

        Set<Integer> usedPaletteIndices = new HashSet<>();
        for (String blockId : blocks.getKeys(false)) {
            String drop = blocks.getString(blockId + ".drop", "");
            String itemKey = drop.startsWith("aetherium:") ? drop.substring("aetherium:".length()) : "";
            if (itemKey.isBlank() || !items.contains(itemKey)) {
                getLogger().severe("Block '" + blockId + "' references an undefined AETHERIUM item drop: " + drop);
                return false;
            }
            int paletteIndex = blocks.getInt(blockId + ".palette-index", -1);
            if (paletteIndex < 0 || paletteIndex >= 400 || !usedPaletteIndices.add(paletteIndex)) {
                getLogger().severe("Block '" + blockId + "' has an invalid or duplicated palette-index (expected unique 0..399).");
                return false;
            }
            if (!"NOTE_BLOCK".equals(blocks.getString(blockId + ".carrier", ""))) {
                getLogger().severe("Block '" + blockId + "' uses an unsupported carrier. Expected NOTE_BLOCK.");
                return false;
            }
        }

        for (String biomeId : biomes.getKeys(false)) {
            for (String path : List.of("surface-block", "subsurface-block")) {
                String blockRef = biomes.getString(biomeId + "." + path, "");
                String blockKey = blockRef.startsWith("aetherium:")
                        ? blockRef.substring("aetherium:".length()) : "";
                if (blockKey.isBlank() || !blocks.contains(blockKey)) {
                    getLogger().severe("Biome '" + biomeId + "' references an undefined block at " + path + ": " + blockRef);
                    return false;
                }
            }
            if (biomes.getString(biomeId + ".generation.terrain-profile", "").isBlank()) {
                getLogger().severe("Biome '" + biomeId + "' is missing generation.terrain-profile.");
                return false;
            }
        }

        for (String itemId : items.getKeys(false)) {
            int stackSize = items.getInt(itemId + ".max-stack-size", -1);
            if (stackSize < 1 || stackSize > 64 || items.getString(itemId + ".model", "").isBlank()) {
                getLogger().severe("Item '" + itemId + "' has an invalid stack size or missing model.");
                return false;
            }
        }

        for (String interactionId : interactions.getKeys(false)) {
            if (interactions.getString(interactionId + ".permission", "").isBlank()
                    || interactions.getString(interactionId + ".action", "").isBlank()
                    || interactions.getInt(interactionId + ".cooldown-ticks", -1) < 0) {
                getLogger().severe("Interaction '" + interactionId + "' has incomplete permission/action/cooldown data.");
                return false;
            }
        }

        if (!"NOTE_BLOCK".equals(getConfig().getString("block-palette.carrier", ""))) {
            getLogger().severe("This build currently supports NOTE_BLOCK as the custom-block carrier.");
            return false;
        }
        if (getConfig().getInt("block-palette.reserved-state-count", -1) != 400) {
            getLogger().severe("The initial palette reserves exactly 400 stable NOTE_BLOCK states.");
            return false;
        }
        return true;
    }
}
