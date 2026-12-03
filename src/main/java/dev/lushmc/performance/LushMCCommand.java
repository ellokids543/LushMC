
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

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
                if (!hasPermission(sender)) return true;
                sendPerformanceReport(sender);
                break;

            case "worlds":
                if (!hasPermission(sender)) return true;
                WorldPerformance.sendWorldStatistics(sender);
                break;

            case "memory":
                if (!hasPermission(sender)) return true;
                sendMemoryReport(sender);
                break;

            case "tps":
                if (!hasPermission(sender)) return true;
                sendTPSReport(sender);
                break;

            case "uptime":
                sendUptimeReport(sender);
                break;

            default:
                sender.sendMessage(ChatColor.RED
                        + "Unknown command. Use /lushmc help.");
                break;
        }

        return true;
    }

    private boolean hasPermission(CommandSender sender) {
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(ChatColor.RED
                    + "You do not have permission to use this command.");
            return false;
        }

        return true;
    }

    private void sendMainInfo(CommandSender sender) {

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Version: " + ChatColor.WHITE
                + plugin.getDescription().getVersion());

        sender.sendMessage(ChatColor.YELLOW
                + "Server: " + ChatColor.WHITE
                + Bukkit.getVersion());

        sender.sendMessage(ChatColor.YELLOW
                + "Players: " + ChatColor.WHITE
                + Bukkit.getOnlinePlayers().size()
                + "/" + Bukkit.getMaxPlayers());

        sender.sendMessage(ChatColor.YELLOW
                + "Entities: " + ChatColor.WHITE + entities);

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded chunks: " + ChatColor.WHITE + chunks);

        sender.sendMessage(ChatColor.YELLOW
                + "Uptime: " + ChatColor.WHITE
                + formatUptime(plugin.getUptimeSeconds()));

        sender.sendMessage(ChatColor.GREEN
                + "Use /lushmc help for commands.");

        sender.sendMessage(ChatColor.GREEN
                + "==================");
    }

    private void sendHelp(CommandSender sender) {

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Help =====");

        sender.sendMessage(ChatColor.YELLOW
                + "/lushmc " + ChatColor.GRAY
                + "- Main information");

        sender.sendMessage(ChatColor.YELLOW
                + "/lushmc help " + ChatColor.GRAY
                + "- Show this help menu");

        sender.sendMessage(ChatColor.YELLOW
                + "/lushmc version " + ChatColor.GRAY
                + "- Plugin version");

        sender.sendMessage(ChatColor.YELLOW
                + "/lushmc uptime " + ChatColor.GRAY
                + "- Server uptime");

        sender.sendMessage(ChatColor.YELLOW
                + "/lushmc reload " + ChatColor.GRAY
                + "- Reload configuration");

        if (sender.hasPermission(PERMISSION)) {

            sender.sendMessage(ChatColor.GOLD
                    + "===== Admin Commands =====");

            sender.sendMessage(ChatColor.YELLOW
                    + "/lushmc performance");

            sender.sendMessage(ChatColor.YELLOW
                    + "/lushmc worlds");

            sender.sendMessage(ChatColor.YELLOW
                    + "/lushmc memory");

            sender.sendMessage(ChatColor.YELLOW
                    + "/lushmc tps");
        }

        sender.sendMessage(ChatColor.GREEN
                + "========================");
    }

    private void sendVersion(CommandSender sender) {

        sender.sendMessage(ChatColor.GREEN
                + "LushMC version: "
                + ChatColor.WHITE
                + plugin.getDescription().getVersion());
    }

    private void reloadPlugin(CommandSender sender) {

        if (!hasPermission(sender)) return;

        plugin.reloadConfig();
        plugin.restartPerformanceMonitor();

        sender.sendMessage(ChatColor.GREEN
                + "LushMC configuration reloaded!");
    }

    private void sendUptimeReport(CommandSender sender) {

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Uptime =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Server uptime: "
                + ChatColor.WHITE
                + formatUptime(plugin.getUptimeSeconds()));

        sender.sendMessage(ChatColor.GREEN
                + "=========================");
    }

    private String formatUptime(long totalSeconds) {

        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (days > 0) {
            return days + "d " + hours + "h "
                    + minutes + "m " + seconds + "s";
        }

        if (hours > 0) {
            return hours + "h " + minutes + "m "
                    + seconds + "s";
        }

        return minutes + "m " + seconds + "s";
    }

    private void sendPerformanceReport(CommandSender sender) {

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        long usedMemory = MemoryMonitor.getUsedMemory();
        long allocatedMemory = MemoryMonitor.getAllocatedMemory();
        long maximumMemory = MemoryMonitor.getMaximumMemory();

        TickMonitor tickMonitor = plugin.getTickMonitor();

        double tps = tickMonitor != null
                ? tickMonitor.getTPS() : 0;

        double tickInterval = tickMonitor != null
                ? tickMonitor.getAverageTickTime() : 0;

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Performance =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Online players: " + ChatColor.WHITE
                + Bukkit.getOnlinePlayers().size());

        sender.sendMessage(ChatColor.YELLOW
                + "Observed TPS: " + getTPSColor(tps)
                + String.format("%.2f", tps));

        sender.sendMessage(ChatColor.YELLOW
                + "Entities: " + ChatColor.WHITE + entities);

        sender.sendMessage(ChatColor.YELLOW
                + "Loaded chunks: " + ChatColor.WHITE + chunks);

        sender.sendMessage(ChatColor.YELLOW
                + "Used JVM heap: " + ChatColor.WHITE
                + usedMemory + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Allocated JVM heap: " + ChatColor.WHITE
                + allocatedMemory + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Maximum JVM heap: " + ChatColor.WHITE
                + maximumMemory + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Scheduler interval: " + ChatColor.WHITE
                + String.format("%.2f ms", tickInterval));

        sender.sendMessage(ChatColor.YELLOW
                + "Performance monitoring: "
                + (plugin.getConfig().getBoolean(
                "performance.enabled", true)
                ? ChatColor.GREEN + "Enabled"
                : ChatColor.RED + "Disabled"));

        sender.sendMessage(ChatColor.GREEN
                + "===============================");
    }

    private void sendMemoryReport(CommandSender sender) {

        long used = MemoryMonitor.getUsedMemory();
        long allocated = MemoryMonitor.getAllocatedMemory();
        long maximum = MemoryMonitor.getMaximumMemory();
        long available = MemoryMonitor.getAvailableMemory();

        double percentage =
                MemoryMonitor.getMemoryUsagePercentage();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC Memory =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Used heap: " + ChatColor.WHITE + used + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Allocated heap: " + ChatColor.WHITE
                + allocated + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Maximum heap: " + ChatColor.WHITE
                + maximum + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Available heap headroom: " + ChatColor.WHITE
                + available + " MB");

        sender.sendMessage(ChatColor.YELLOW
                + "Heap usage: " + ChatColor.WHITE
                + String.format("%.2f%%", percentage));

        sender.sendMessage(ChatColor.GREEN
                + "=========================");
    }

    private void sendTPSReport(CommandSender sender) {

        TickMonitor monitor = plugin.getTickMonitor();

        if (monitor == null) {
            sender.sendMessage(ChatColor.RED
                    + "Tick monitor is not available.");
            return;
        }

        double current = monitor.getTPS();
        double highest = monitor.getHighestTPS();
        double lowest = monitor.getLowestTPS();
        double interval = monitor.getAverageTickTime();

        sender.sendMessage(ChatColor.GREEN
                + "===== LushMC TPS Report =====");

        sender.sendMessage(ChatColor.YELLOW
                + "Current observed TPS: "
                + getTPSColor(current)
                + String.format("%.2f", current));

        sender.sendMessage(ChatColor.YELLOW
                + "Highest observed TPS: " + ChatColor.WHITE
                + String.format("%.2f", highest));

        sender.sendMessage(ChatColor.YELLOW
                + "Lowest observed TPS: " + ChatColor.WHITE
                + String.format("%.2f", lowest));

        sender.sendMessage(ChatColor.YELLOW
                + "Average scheduler interval: " + ChatColor.WHITE
                + String.format("%.2f ms", interval));

        sender.sendMessage(ChatColor.GRAY
                + "Note: TPS is an approximation based on scheduled callbacks.");

        sender.sendMessage(ChatColor.GREEN
                + "=============================");
    }

    private ChatColor getTPSColor(double tps) {

        if (tps >= 19.5) {
            return ChatColor.GREEN;
        }

        if (tps >= 18.0) {
            return ChatColor.YELLOW;
        }

        return ChatColor.RED;
    }

    private String getTPSStatus(double tps) {

        if (tps >= 19.5) {
            return "Excellent";
        }

        if (tps >= 18.0) {
            return "Fair";
        }

        return "Poor";
    }
}
