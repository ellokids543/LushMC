
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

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
            String[] args) {

        if (args.length == 0) {
            sendMainInfo(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help":
                sendHelp(sender);
                break;

            case "version":
                sendVersion(sender);
                break;

            case "uptime":
                sendUptime(sender);
                break;

            default:
                if (!sender.hasPermission(PERMISSION)) {
                    sender.sendMessage(ChatColor.RED
                            + "You do not have permission to use this command.");
                    return true;
                }

                switch (subCommand) {
                    case "reload":
                        plugin.reloadConfig();
                        plugin.restartPerformanceMonitor();

                        sender.sendMessage(ChatColor.GREEN
                                + "LushMC configuration reloaded!");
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

                    case "health":
                        sendHealthReport(sender);
                        break;

                    case "warnings":
                        sendWarningsReport(sender);
                        break;

                    default:
                        sender.sendMessage(ChatColor.RED
                                + "Unknown command. Use /lushmc help.");
                        break;
                }
                break;
        }

        return true;
    }

    private void sendMainInfo(CommandSender sender) {

        sender.sendMessage(ChatColor.GREEN
                + "========== LushMC ==========");

        sender.sendMessage(ChatColor.YELLOW
                + "Version: " + ChatColor.WHITE
                + plugin.getDescription().getVersion());

        sender.sendMessage(ChatColor.YELLOW
                + "Server: " + ChatColor.WHITE
                + Bukkit.getVersion());

        sender.sendMessage(ChatColor.YELLOW
                + "Online players: " + ChatColor.WHITE
                + Bukkit.getOnlinePlayers().size());

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded entities: " + ChatColor.WHITE
                + getTotalEntities());

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded chunks: " + ChatColor.WHITE
                + getTotalChunks());

        sender.sendMessage(ChatColor.YELLOW
                + "Uptime: " + ChatColor.WHITE
                + formatUptime(plugin.getUptimeSeconds()));

        sender.sendMessage(ChatColor.GREEN
                + "Use /lushmc help for commands.");
    }

    private void sendHelp(CommandSender sender) {

        sender.sendMessage(ChatColor.GREEN
                + "========== LushMC Help ==========");

        sender.sendMessage(ChatColor.YELLOW + "/lushmc"
                + ChatColor.GRAY + " - Main information");

        sender.sendMessage(ChatColor.YELLOW + "/lushmc help"
                + ChatColor.GRAY + " - Show commands");

        sender.sendMessage(ChatColor.YELLOW + "/lushmc version"
                + ChatColor.GRAY + " - Plugin version");

        sender.sendMessage(ChatColor.YELLOW + "/lushmc uptime"
                + ChatColor.GRAY + " - Server uptime");

        if (sender.hasPermission(PERMISSION)) {
            sender.sendMessage(ChatColor.GOLD
                    + "Admin commands:");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc reload"
                    + ChatColor.GRAY + " - Reload configuration");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc performance"
                    + ChatColor.GRAY + " - Performance report");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc worlds"
                    + ChatColor.GRAY + " - World statistics");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc memory"
                    + ChatColor.GRAY + " - Memory report");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc tps"
                    + ChatColor.GRAY + " - Observed TPS report");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc health"
                    + ChatColor.GRAY + " - Server health report");

            sender.sendMessage(ChatColor.YELLOW + "/lushmc warnings"
                    + ChatColor.GRAY + " - Warning history");
        }

        sender.sendMessage(ChatColor.GREEN
                + "=================================");
    }

    private void sendVersion(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN
                + "LushMC version: "
                + plugin.getDescription().getVersion());
    }

    private void sendUptime(CommandSender sender) {
        sender.sendMessage(ChatColor.YELLOW
                + "Server uptime: " + ChatColor.WHITE
                + formatUptime(plugin.getUptimeSeconds()));
    }

    private void sendPerformanceReport(CommandSender sender) {

        TickMonitor tickMonitor = plugin.getTickMonitor();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Performance =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Online players: " + ChatColor.WHITE
                + Bukkit.getOnlinePlayers().size());

        sender.sendMessage(ChatColor.YELLOW
                + "Observed TPS: " + ChatColor.WHITE
                + (tickMonitor != null
                ? String.format("%.2f", tickMonitor.getTPS())
                : "Unavailable"));

        sender.sendMessage(ChatColor.YELLOW
                + "Entities: " + ChatColor.WHITE
                + getTotalEntities());

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded chunks: " + ChatColor.WHITE
                + getTotalChunks());

        sender.sendMessage(ChatColor.YELLOW
                + "Used JVM heap: " + ChatColor.WHITE
                + MemoryMonitor.getUsedMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Allocated JVM heap: " + ChatColor.WHITE
                + MemoryMonitor.getAllocatedMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Maximum JVM heap: " + ChatColor.WHITE
                + MemoryMonitor.getMaximumMemory() + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Monitor enabled: " + ChatColor.WHITE
                + plugin.getConfig().getBoolean(
                "performance.enabled", true));

        sender.sendMessage(ChatColor.GREEN
                + "==============================");
    }

    private void sendMemoryReport(CommandSender sender) {

        long used = MemoryMonitor.getUsedMemory();
        long allocated = MemoryMonitor.getAllocatedMemory();
        long maximum = MemoryMonitor.getMaximumMemory();
        long available = MemoryMonitor.getAvailableMemory();

        double usage = MemoryMonitor.getMemoryUsagePercentage();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Memory =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Used: " + ChatColor.WHITE + used + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Allocated: " + ChatColor.WHITE + allocated + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Maximum: " + ChatColor.WHITE + maximum + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Heap headroom: " + ChatColor.WHITE + available + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Heap usage: " + getMemoryColor(usage)
                + String.format("%.2f", usage) + "%");

        sender.sendMessage(ChatColor.GREEN
                + "==========================");
    }

    private void sendTPSReport(CommandSender sender) {

        TickMonitor monitor = plugin.getTickMonitor();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC TPS Report =====");

        if (monitor == null) {
            sender.sendMessage(ChatColor.RED
                    + "Tick monitor is unavailable.");
            return;
        }

        sender.sendMessage(ChatColor.YELLOW
                + "Current observed TPS: " + getTPSColor(monitor.getTPS())
                + String.format("%.2f", monitor.getTPS()));

        sender.sendMessage(ChatColor.YELLOW
                + "Highest observed TPS: " + ChatColor.WHITE
                + String.format("%.2f", monitor.getHighestTPS()));

        sender.sendMessage(ChatColor.YELLOW
                + "Lowest observed TPS: " + ChatColor.WHITE
                + String.format("%.2f", monitor.getLowestTPS()));

        sender.sendMessage(ChatColor.GRAY
                + "Note: These are approximate scheduler measurements,");
        sender.sendMessage(ChatColor.GRAY
                + "not a direct measurement of server TPS.");

        sender.sendMessage(ChatColor.GREEN
                + "==============================");
    }

    private void sendHealthReport(CommandSender sender) {

        int entities = getTotalEntities();
        int chunks = getTotalChunks();

        double memory = MemoryMonitor.getMemoryUsagePercentage();

        TickMonitor monitor = plugin.getTickMonitor();

        double tickInterval = monitor != null
                ? monitor.getAverageTickTime()
                : 0;

        double tps = monitor != null
                ? monitor.getTPS()
                : 0;

        int issues = 0;

        if (entities > plugin.getConfig()
                .getInt("performance.max-entities", 1000)) {
            issues++;
        }

        if (chunks > plugin.getConfig()
                .getInt("performance.max-chunks", 500)) {
            issues++;
        }

        if (memory >= plugin.getConfig()
                .getDouble("performance.memory-warning-threshold", 85)) {
            issues++;
        }

        if (tickInterval >= plugin.getConfig()
                .getDouble("performance.tick-warning-threshold-ms", 75)) {
            issues++;
        }

        double tpsThreshold = plugin.getConfig()
                .getDouble("performance.tps-warning-threshold", 18.0);

        if (tps > 0 && tps < tpsThreshold) {
            issues++;
        }

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Health =====");

        if (issues == 0) {
            sender.sendMessage(ChatColor.GREEN
                    + "Status: HEALTHY");
        } else if (issues <= 2) {
            sender.sendMessage(ChatColor.YELLOW
                    + "Status: WARNING");
        } else {
            sender.sendMessage(ChatColor.RED
                    + "Status: CRITICAL");
        }

        sender.sendMessage(ChatColor.YELLOW
                + "Detected issues: " + ChatColor.WHITE + issues);

        sender.sendMessage(ChatColor.YELLOW
                + "Entities: " + ChatColor.WHITE + entities);

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded chunks: " + ChatColor.WHITE + chunks);

        sender.sendMessage(ChatColor.YELLOW
                + "JVM heap usage: " + ChatColor.WHITE
                + String.format("%.2f", memory) + "%");

        sender.sendMessage(ChatColor.GREEN
                + "==========================");
    }

    private void sendWarningsReport(CommandSender sender) {

        PerformanceMonitor monitor = plugin.getPerformanceMonitor();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Warning Statistics =====");

        if (monitor == null) {
            sender.sendMessage(ChatColor.RED
                    + "Performance monitor is not running.");
            sender.sendMessage(ChatColor.GREEN
                    + "=====================================");
            return;
        }

        sender.sendMessage(ChatColor.YELLOW
                + "Total warnings since startup: "
                + ChatColor.WHITE + monitor.getTotalWarnings());

        long lastWarning = monitor.getLastWarningTimestamp();

        if (lastWarning == 0) {
            sender.sendMessage(ChatColor.YELLOW
                    + "Last warning: " + ChatColor.GREEN + "None");
        } else {
            long elapsedSeconds = Math.max(0,
                    (System.currentTimeMillis() - lastWarning) / 1000);

            sender.sendMessage(ChatColor.YELLOW
                    + "Last warning: " + ChatColor.WHITE
                    + formatUptime(elapsedSeconds) + " ago");
        }

        sender.sendMessage(ChatColor.GOLD
                + "Recent warning history:");

        List<String> history = monitor.getWarningHistory();

        if (history.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY
                    + "No warning history available.");
        } else {
            for (String entry : history) {
                sender.sendMessage(ChatColor.YELLOW + "- "
                        + ChatColor.WHITE + entry);
            }
        }

        sender.sendMessage(ChatColor.GREEN
                + "=====================================");
    }

    private int getTotalEntities() {
        int total = 0;

        for (World world : Bukkit.getWorlds()) {
            total += world.getEntities().size();
        }

        return total;
    }

    private int getTotalChunks() {
        int total = 0;

        for (World world : Bukkit.getWorlds()) {
            total += world.getLoadedChunks().length;
        }

        return total;
    }

    private String formatUptime(long seconds) {

        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        return days + "d " + hours + "h "
                + minutes + "m " + remainingSeconds + "s";
    }

    private ChatColor getTPSColor(double tps) {
        if (tps >= 18) {
            return ChatColor.GREEN;
        }

        if (tps >= 15) {
            return ChatColor.YELLOW;
        }

        return ChatColor.RED;
    }

    private ChatColor getMemoryColor(double usage) {
        if (usage < 70) {
            return ChatColor.GREEN;
        }

        if (usage < 85) {
            return ChatColor.YELLOW;
        }

        return ChatColor.RED;
    }
}
