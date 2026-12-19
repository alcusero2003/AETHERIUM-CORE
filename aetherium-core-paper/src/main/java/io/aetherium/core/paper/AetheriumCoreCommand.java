package io.aetherium.core.paper;

import io.aetherium.api.ModuleDescriptor;
import io.aetherium.api.ModuleRegistry;
import io.aetherium.api.ModuleState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

final class AetheriumCoreCommand implements CommandExecutor, TabCompleter {
    private final AetheriumCorePlugin plugin;
    private final AetheriumAiBridge aiBridge;

    AetheriumCoreCommand(AetheriumCorePlugin plugin, AetheriumAiBridge aiBridge) {
        this.plugin = plugin;
        this.aiBridge = aiBridge;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            sender.sendMessage("AETHERIUM-CORE " + plugin.getDescription().getVersion()
                    + " | AETHERIUM-AI: " + (aiBridge.isAvailable() ? "conectada" : "no detectada")
                    + " | módulos Paper: " + plugin.getModuleManager().descriptors().size());
            return true;
        }
        if ("modules".equalsIgnoreCase(args[0])) {
            ModuleRegistry registry = plugin.getModuleManager();
            List<ModuleDescriptor> descriptors = registry.descriptors();
            if (descriptors.isEmpty()) {
                sender.sendMessage("AETHERIUM-CORE: todavía no hay módulos externos registrados.");
                return true;
            }
            Map<String, ModuleState> states = registry.states();
            sender.sendMessage("§6AETHERIUM — módulos registrados (" + descriptors.size() + "):");
            for (ModuleDescriptor descriptor : descriptors) {
                ModuleState state = states.getOrDefault(descriptor.id(), ModuleState.DISCOVERED);
                sender.sendMessage("§7• §f" + descriptor.id() + " §e" + descriptor.version()
                        + " §8[" + state.name() + "]");
            }
            return true;
        }
        if ("ai".equalsIgnoreCase(args[0]) && args.length >= 2
                && "analyze".equalsIgnoreCase(args[1])) {
            if (!sender.hasPermission("aetherium.ai.use")) {
                sender.sendMessage("No tienes permiso para utilizar AETHERIUM-AI.");
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage("Uso: /aetherium ai analyze <consulta>");
                return true;
            }
            String task = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
            String actor = sender instanceof Player player
                    ? player.getUniqueId().toString() : "console";
            sender.sendMessage("Enviando análisis local a AETHERIUM-AI...");
            aiBridge.analyze(task, actor, sender::sendMessage);
            return true;
        }
        sender.sendMessage("Uso: /aetherium [status|modules|ai analyze <consulta>]");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("status", "modules", "ai");
        if (args.length == 2 && "ai".equalsIgnoreCase(args[0])) return List.of("analyze");
        return List.of();
    }
}
