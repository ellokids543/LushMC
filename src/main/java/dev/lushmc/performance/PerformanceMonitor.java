
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class PerformanceMonitor extends BukkitRunnable {

    private final LushMCPlugin plugin;
    private int warningCooldown = 0;

    public PerformanceMonitor(LushMCPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {

        if (!plugin.getConfig().getBoolean("performance.enabled", true)) {
            return;
        }

        int maxEntities = plugin.getConfig()
                .getInt("performance.max-entities", 1000);

        int maxChunks = plugin.getConfig()
                .getInt("performance.max-chunks", 500);

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        if (warningCooldown > 0) {
            warningCooldown--;
            return;
        }

        String warning = null;

        if (entities > maxEntities) {
            warning = "High entity count: " + entities
                    + " (Limit: " + maxEntities + ")";
        }

        if (chunks > maxChunks) {
            warning = "High loaded chunk count: " + chunks
                    + " (Limit: " + maxChunks + ")";
        }

        if (warning != null) {
            Bukkit.getLogger().warning("[LushMC] " + warning);

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.hasPermission("lushmc.admin")) {
                    player.sendMessage(
                            ChatColor.RED + "[LushMC Warning] "
                                    + ChatColor.YELLOW + warning
                    );
                }
            }

            int cooldownSeconds = plugin.getConfig()
                    .getInt("performance.warning-cooldown", 300);

            warningCooldown = Math.max(1, cooldownSeconds / 60);
        }
    }
}
