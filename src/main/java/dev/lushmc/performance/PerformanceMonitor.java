
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class PerformanceMonitor extends BukkitRunnable {

    private final LushMCPlugin plugin;
    private long lastWarningTime = 0;

    public PerformanceMonitor(LushMCPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {

        if (!plugin.getConfig().getBoolean(
                "performance.enabled", true)) {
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

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        double memoryUsage =
                MemoryMonitor.getMemoryUsagePercentage();

        double tickInterval = plugin.getTickMonitor() != null
                ? plugin.getTickMonitor().getAverageTickTime()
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

        String warning = warnings.toString().trim();

        Bukkit.getLogger().warning("[LushMC] " + warning);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("lushmc.admin")) {
                player.sendMessage(
                        ChatColor.RED + "[LushMC Warning] "
                                + ChatColor.YELLOW + warning
                );
            }
        }
    }
}
