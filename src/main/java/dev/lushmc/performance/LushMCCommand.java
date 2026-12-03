
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class LushMCCommand implements CommandExecutor {

    private static final String PERMISSION = "lushmc.admin";

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(ChatColor.RED
                    + "You don't have permission to use this command.");
            return true;
        }

        LushMCPlugin plugin = (LushMCPlugin) Bukkit
                .getPluginManager().getPlugin("LushMC");

        if (args.length > 0) {
            switch (args[0].toLowerCase()) {

                case "reload":
                    if (plugin == null) {
                        sender.sendMessage(ChatColor.RED
                                + "Could not find LushMC!");
                        return true;
                    }

                    plugin.reloadConfig();
                    plugin.restartPerformanceMonitor();

                    sender.sendMessage(ChatColor.GREEN
                            + "LushMC configuration reloaded!");
                    return true;

                case "help":
                    sender.sendMessage(ChatColor.GOLD
                            + "===== LushMC Help =====");
                    sender.sendMessage(ChatColor.YELLOW
                            + "/lushmc - View server statistics");
                    sender.sendMessage(ChatColor.YELLOW
                            + "/lushmc performance - View performance report");
                    sender.sendMessage(ChatColor.YELLOW
                            + "/lushmc reload - Reload configuration");
                    sender.sendMessage(ChatColor.YELLOW
                            + "/lushmc version - View plugin version");
                    sender.sendMessage(ChatColor.YELLOW
                            + "/lushmc help - Show this help menu");
                    return true;

                case "version":
                    if (plugin != null) {
                        sender.sendMessage(ChatColor.GOLD
                                + "LushMC version: "
                                + ChatColor.WHITE
                                + plugin.getDescription().getVersion());
                    }
                    return true;

                case "performance":
                    int entities = 0;
                    int chunks = 0;

                    for (World world : Bukkit.getWorlds()) {
                        entities += world.getEntities().size();
                        chunks += world.getLoadedChunks().length;
                    }

                    int maxEntities = plugin != null
                            ? plugin.getConfig().getInt(
                                    "performance.max-entities", 1000)
                            : 1000;

                    int maxChunks = plugin != null
                            ? plugin.getConfig().getInt(
                                    "performance.max-chunks", 500)
                            : 500;

                    boolean enabled = plugin != null
                            && plugin.getConfig().getBoolean(
                                    "performance.enabled", true);

                    sender.sendMessage(ChatColor.GOLD
                            + "===== LushMC Performance =====");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Monitoring: "
                            + (enabled ? ChatColor.GREEN + "Enabled"
                            : ChatColor.RED + "Disabled"));

                    sender.sendMessage(ChatColor.YELLOW
                            + "Entities: " + ChatColor.WHITE
                            + entities + " / " + maxEntities);

                    sender.sendMessage(ChatColor.YELLOW
                            + "Loaded chunks: " + ChatColor.WHITE
                            + chunks + " / " + maxChunks);

                    sender.sendMessage(ChatColor.GOLD
                            + "===== Memory Usage =====");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Used: " + ChatColor.WHITE
                            + MemoryMonitor.getUsedMemory() + " MB");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Allocated: " + ChatColor.WHITE
                            + MemoryMonitor.getAllocatedMemory() + " MB");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Maximum: " + ChatColor.WHITE
                            + MemoryMonitor.getMaximumMemory() + " MB");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Available: " + ChatColor.WHITE
                            + MemoryMonitor.getAvailableMemory() + " MB");

                    sender.sendMessage(ChatColor.YELLOW
                            + "Heap usage: " + ChatColor.WHITE
                            + String.format("%.2f%%",
                            MemoryMonitor.getMemoryUsagePercentage()));

                    WorldPerformance.sendWorldStatistics(sender);

                    return true;

                default:
                    sender.sendMessage(ChatColor.RED
                            + "Unknown command. Use /lushmc help");
                    return true;
            }
        }

        sender.sendMessage(ChatColor.GOLD + "===== LushMC =====");

        sender.sendMessage(ChatColor.YELLOW + "Version: "
                + ChatColor.WHITE + Bukkit.getBukkitVersion());

        sender.sendMessage(ChatColor.YELLOW + "Players online: "
                + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());

        sender.sendMessage(ChatColor.YELLOW + "Used memory: "
                + ChatColor.WHITE + MemoryMonitor.getUsedMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Maximum memory: "
                + ChatColor.WHITE + MemoryMonitor.getMaximumMemory() + " MB");

        if (plugin != null && plugin.getTickMonitor() != null) {
            double tickTime = plugin.getTickMonitor().getAverageTickTime();

            sender.sendMessage(ChatColor.YELLOW + "Tick interval: "
                    + ChatColor.WHITE + String.format("%.2f ms", tickTime));
        }

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        sender.sendMessage(ChatColor.YELLOW + "Loaded entities: "
                + ChatColor.WHITE + entities);

        sender.sendMessage(ChatColor.YELLOW + "Loaded chunks: "
                + ChatColor.WHITE + chunks);

        sender.sendMessage(ChatColor.GOLD + "==================");

        return true;
    }
}
