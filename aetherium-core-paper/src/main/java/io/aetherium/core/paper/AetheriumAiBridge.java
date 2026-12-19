package io.aetherium.core.paper;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

/**
 * Optional, classloader-safe bridge to AETHERIUM-AI.
 * CORE does not link against AI classes at compile time; absence or incompatibility
 * leaves CORE fully operational.
 */
final class AetheriumAiBridge {
    private static final String AI_PLUGIN_NAME = "AetheriumAI";
    private static final String AI_SERVICE_NAME = "io.aetherium.ai.api.AiService";
    private final AetheriumCorePlugin core;

    private volatile Object service;
    private volatile ClassLoader aiClassLoader;

    AetheriumAiBridge(AetheriumCorePlugin core) {
        this.core = core;
    }

    boolean refresh() {
        Plugin aiPlugin = core.getServer().getPluginManager().getPlugin(AI_PLUGIN_NAME);
        if (aiPlugin == null || !aiPlugin.isEnabled()) {
            service = null;
            aiClassLoader = null;
            return false;
        }
        try {
            ClassLoader loader = aiPlugin.getClass().getClassLoader();
            Class<?> serviceType = Class.forName(AI_SERVICE_NAME, true, loader);
            Object discovered = core.getServer().getServicesManager().load(serviceType);
            if (discovered == null || !serviceType.isInstance(discovered)) {
                service = null;
                aiClassLoader = loader;
                return false;
            }
            service = discovered;
            aiClassLoader = loader;
            return true;
        } catch (ReflectiveOperationException | LinkageError exception) {
            core.getLogger().warning("AETHERIUM-AI detected but API could not be linked: "
                    + exception.getClass().getSimpleName());
            service = null;
            aiClassLoader = null;
            return false;
        }
    }

    boolean isAvailable() {
        return service != null;
    }

    void analyze(String task, String actorId, Consumer<String> completion) {
        Object currentService = service;
        ClassLoader loader = aiClassLoader;
        if (currentService == null || loader == null) {
            completion.accept("AETHERIUM-AI no está disponible. CORE sigue funcionando sin IA.");
            return;
        }
        try {
            Class<?> capabilityType = Class.forName(
                    "io.aetherium.ai.api.AiCapability", true, loader);
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object analyzeCapability = Enum.valueOf((Class<? extends Enum>) capabilityType.asSubclass(Enum.class), "ANALYZE");
            Class<?> requestType = Class.forName("io.aetherium.ai.api.AiRequest", true, loader);
            Constructor<?> constructor = requestType.getConstructor(
                    String.class, String.class, Map.class, Map.class, Set.class, String.class, String.class);
            String serverName = Bukkit.getServer().getName();
            Map<String, String> exposedContext = Map.of(
                    "server.name", serverName,
                    "server.version", Bukkit.getMinecraftVersion(),
                    "players.online", Integer.toString(Bukkit.getOnlinePlayers().size())
            );
            Object request = constructor.newInstance(
                    java.util.UUID.randomUUID().toString(),
                    task,
                    Map.of(),
                    exposedContext,
                    Set.of(analyzeCapability),
                    actorId,
                    "server:" + serverName
            );
            Method process = currentService.getClass().getMethod("process", requestType);
            Object stageObject = process.invoke(currentService, request);
            if (!(stageObject instanceof CompletionStage<?> stage)) {
                completion.accept("AETHERIUM-AI devolvió una respuesta incompatible.");
                return;
            }
            stage.whenComplete((response, failure) -> Bukkit.getScheduler().runTask(core, () -> {
                if (failure != null || response == null) {
                    completion.accept("AETHERIUM-AI no pudo completar el análisis.");
                    return;
                }
                try {
                    Object status = response.getClass().getMethod("status").invoke(response);
                    Object content = response.getClass().getMethod("content").invoke(response);
                    completion.accept("[" + status + "] " + content);
                } catch (ReflectiveOperationException exception) {
                    completion.accept("AETHERIUM-AI devolvió una respuesta incompatible.");
                }
            }));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            completion.accept("No se pudo iniciar el análisis de AETHERIUM-AI: "
                    + exception.getClass().getSimpleName());
        }
    }
}
