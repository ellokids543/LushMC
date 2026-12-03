
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class LushMCCommand implements CommandExecutor {

    private static final String PERMISSION = "lushmc.admin";

    private final LushMCPlugin plugin;

    public LushMCCommand(LushMCPlugin plugin) {
        this.plugin = plugin;
    }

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

        if (args.length == 0) {
            sendMainInfo(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help":
                sendHelp(sender);
                break;

            case "version":
                sendVersion(sender);
                break;

            case "reload":
                reloadPlugin(sender);
                break;

            case "performance":
                sendPerformanceReport(sender);
                break;

            case "worlds":
                WorldPerformance.sendWorldStatistics(sender);
                break;

            case "memory":
                sendMemoryReport(sender);
                break;

            case "tps":
                sendTPSReport(sender);
                break;

            default:
                sender.sendMessage(ChatColor.RED
                        + "Unknown command. Use /lushmc help.");
                break;
        }

        return true;
    }

    private void sendMainInfo(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "===== LushMC =====");
        sender.sendMessage(ChatColor.GRAY + "Version: "
                + ChatColor.WHITE + plugin.getDescription().getVersion());
        sender.sendMessage(ChatColor.GRAY + "Server: "
                + ChatColor.WHITE + Bukkit.getVersion());
        sender.sendMessage(ChatColor.GRAY + "Online players: "
                + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());
        sender.sendMessage(ChatColor.GRAY
                + "Use /lushmc help for commands.");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "===== LushMC Commands =====");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc"
                + ChatColor.GRAY + " - Main information");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc performance"
                + ChatColor.GRAY + " - Performance report");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc tps"
                + ChatColor.GRAY + " - TPS report");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc worlds"
                + ChatColor.GRAY + " - World statistics");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc memory"
                + ChatColor.GRAY + " - JVM memory report");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc reload"
                + ChatColor.GRAY + " - Reload configuration");
        sender.sendMessage(ChatColor.YELLOW + "/lushmc version"
                + ChatColor.GRAY + " - Version information");
    }

    private void sendVersion(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "===== LushMC Version =====");
        sender.sendMessage(ChatColor.GRAY + "Plugin version: "
                + ChatColor.WHITE + plugin.getDescription().getVersion());
        sender.sendMessage(ChatColor.GRAY + "Server version: "
                + ChatColor.WHITE + Bukkit.getVersion());
        sender.sendMessage(ChatColor.GRAY + "Bukkit version: "
                + ChatColor.WHITE + Bukkit.getBukkitVersion());
    }

    private void reloadPlugin(CommandSender sender) {
        plugin.reloadConfig();
        plugin.restartPerformanceMonitor();
        sender.sendMessage(ChatColor.GREEN
                + "[LushMC] Configuration reloaded!");
    }

    private ChatColor getTPSColor(double tps) {
        if (tps >= 19.5) {
            return ChatColor.GREEN;
        } else if (tps >= 18.0) {
            return ChatColor.YELLOW;
        } else {
            return ChatColor.RED;
        }
    }

    private String getTPSStatus(double tps) {
        if (tps >= 19.5) {
            return "Excellent";
        } else if (tps >= 18.0) {
            return "Fair";
        } else {
            return "Poor";
        }
    }

    private void sendTPSReport(CommandSender sender) {
        TickMonitor monitor = plugin.getTickMonitor();

        if (monitor == null) {
            sender.sendMessage(ChatColor.RED
                    + "TPS monitoring is unavailable.");
            return;
        }

        double tps = monitor.getTPS();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC TPS Report =====");

        sender.sendMessage(ChatColor.YELLOW + "Current TPS: "
                + getTPSColor(tps)
                + String.format("%.2f", tps));

        sender.sendMessage(ChatColor.YELLOW + "Highest TPS: "
                + ChatColor.GREEN
                + String.format("%.2f", monitor.getHighestTPS()));

        sender.sendMessage(ChatColor.YELLOW + "Lowest TPS: "
                + ChatColor.RED
                + String.format("%.2f", monitor.getLowestTPS()));

        sender.sendMessage(ChatColor.YELLOW + "Status: "
                + getTPSColor(tps) + getTPSStatus(tps));

        sender.sendMessage(ChatColor.YELLOW + "Average scheduler interval: "
                + ChatColor.WHITE
                + String.format("%.2f",
                monitor.getAverageTickTime()) + " ms");

        sender.sendMessage(ChatColor.GRAY
                + "TPS is an approximate scheduled-tick measurement.");

        sender.sendMessage(ChatColor.GREEN
                + "=============================");
    }

    private void sendPerformanceReport(CommandSender sender) {
        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        boolean monitoringEnabled = plugin.getConfig()
                .getBoolean("performance.enabled", true);

        double memoryUsage = MemoryMonitor.getMemoryUsagePercentage();

        TickMonitor monitor = plugin.getTickMonitor();

        double tps = monitor != null ? monitor.getTPS() : 0;
        double schedulerInterval = monitor != null
                ? monitor.getAverageTickTime() : 0;

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Performance =====");

        sender.sendMessage(ChatColor.YELLOW + "Players: "
                + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());

        sender.sendMessage(ChatColor.YELLOW + "Observed TPS: "
                + getTPSColor(tps)
                + String.format("%.2f", tps));

        sender.sendMessage(ChatColor.YELLOW + "Entities: "
                + ChatColor.WHITE + entities
                + ChatColor.GRAY + " / "
                + plugin.getConfig().getInt(
                        "performance.max-entities", 1000));

        sender.sendMessage(ChatColor.YELLOW + "Loaded chunks: "
                + ChatColor.WHITE + chunks
                + ChatColor.GRAY + " / "
                + plugin.getConfig().getInt(
                        "performance.max-chunks", 500));

        sender.sendMessage(ChatColor.YELLOW + "JVM heap usage: "
                + ChatColor.WHITE + String.format("%.2f", memoryUsage)
                + "%");

        sender.sendMessage(ChatColor.YELLOW + "Scheduler interval: "
                + ChatColor.WHITE
                + String.format("%.2f", schedulerInterval) + " ms");

        sender.sendMessage(ChatColor.YELLOW + "Monitoring: "
                + (monitoringEnabled
                ? ChatColor.GREEN + "Enabled"
                : ChatColor.RED + "Disabled"));

        sender.sendMessage(ChatColor.GREEN
                + "==============================");
    }

    private void sendMemoryReport(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN
                + "===== JVM Memory Report =====");

        sender.sendMessage(ChatColor.YELLOW + "Used heap: "
                + ChatColor.WHITE + MemoryMonitor.getUsedMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Allocated heap: "
                + ChatColor.WHITE
                + MemoryMonitor.getAllocatedMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Maximum heap: "
                + ChatColor.WHITE
                + MemoryMonitor.getMaximumMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Remaining heap headroom: "
                + ChatColor.WHITE
                + MemoryMonitor.getAvailableMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Heap usage: "
                + ChatColor.WHITE
                + String.format("%.2f",
                MemoryMonitor.getMemoryUsagePercentage()) + "%");

        sender.sendMessage(ChatColor.GREEN
                + "=============================");
    }
}
