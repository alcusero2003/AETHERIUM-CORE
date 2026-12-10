package io.aetherium.core.fabric;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public final class AetheriumFabricClient implements ClientModInitializer {
    public static final String MOD_ID = "aetherium";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override public void onInitializeClient() {
        LOGGER.info("AETHERIUM client bridge initialized.");
    }
}
