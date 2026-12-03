
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.List;

public class PerformanceMonitor extends BukkitRunnable {

    private final LushMCPlugin plugin;

    private long lastWarningTime = 0;
    private long totalWarnings = 0;
    private long lastWarningTimestamp = 0;

    private final Deque<String> warningHistory = new ArrayDeque<>();

    private static final int MAX_WARNING_HISTORY = 5;

    public PerformanceMonitor(LushMCPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {

        if (!plugin.getConfig().getBoolean(
                "performance.enabled", true)) {
            return;
        }

        if (!plugin.getConfig().getBoolean(
                "performance.health-warnings-enabled", true)) {
            return;
        }

        int maxEntities = plugin.getConfig()
                .getInt("performance.max-entities", 1000);

        int maxChunks = plugin.getConfig()
                .getInt("performance.max-chunks", 500);

        double memoryThreshold = plugin.getConfig()
                .getDouble("performance.memory-warning-threshold", 85);

        double tickThreshold = plugin.getConfig()
                .getDouble("performance.tick-warning-threshold-ms", 75);

        double tpsThreshold = plugin.getConfig()
                .getDouble("performance.tps-warning-threshold", 18.0);

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        double memoryUsage =
                MemoryMonitor.getMemoryUsagePercentage();

        TickMonitor tickMonitor = plugin.getTickMonitor();

        double tickInterval = tickMonitor != null
                ? tickMonitor.getAverageTickTime()
                : 0;

        double tps = tickMonitor != null
                ? tickMonitor.getTPS()
                : 0;

        StringBuilder warnings = new StringBuilder();

        if (entities > maxEntities) {
            warnings.append("High entity count: ")
                    .append(entities)
                    .append(" (Limit: ")
                    .append(maxEntities)
                    .append("). ");
        }

        if (chunks > maxChunks) {
            warnings.append("High loaded chunk count: ")
                    .append(chunks)
                    .append(" (Limit: ")
                    .append(maxChunks)
                    .append("). ");
        }

        if (memoryUsage >= memoryThreshold) {
            warnings.append("High JVM heap usage: ")
                    .append(String.format("%.2f", memoryUsage))
                    .append("% (Limit: ")
                    .append(memoryThreshold)
                    .append("%). ");
        }

        if (tickInterval >= tickThreshold) {
            warnings.append("High scheduler interval: ")
                    .append(String.format("%.2f", tickInterval))
                    .append(" ms (Limit: ")
                    .append(tickThreshold)
                    .append(" ms). ");
        }

        if (tps > 0 && tps < tpsThreshold) {
            warnings.append("Low observed TPS: ")
                    .append(String.format("%.2f", tps))
                    .append(" (Minimum: ")
                    .append(tpsThreshold)
                    .append("). ");
        }

        if (warnings.length() == 0) {
            return;
        }

        int cooldownSeconds = Math.max(0,
                plugin.getConfig().getInt(
                        "performance.warning-cooldown", 300));

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastWarningTime < cooldownSeconds * 1000L) {
            return;
        }

        lastWarningTime = currentTime;
        lastWarningTimestamp = currentTime;
        totalWarnings++;

        String warning = warnings.toString().trim();

        String timestamp = new SimpleDateFormat("HH:mm:ss")
                .format(new Date(currentTime));

        warningHistory.addFirst(timestamp + " - " + warning);

        while (warningHistory.size() > MAX_WARNING_HISTORY) {
            warningHistory.removeLast();
        }

        Bukkit.getLogger().warning("[LushMC Health] " + warning);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("lushmc.admin")) {
                player.sendMessage(
                        ChatColor.RED + "[LushMC Health] "
                                + ChatColor.YELLOW + warning
                );
            }
        }
    }

    public long getTotalWarnings() {
        return totalWarnings;
    }

    public long getLastWarningTimestamp() {
        return lastWarningTimestamp;
    }

    public List<String> getWarningHistory() {
        return new ArrayList<>(warningHistory);
    }
}
