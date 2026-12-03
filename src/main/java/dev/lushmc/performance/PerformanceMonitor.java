
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class PerformanceMonitor extends BukkitRunnable {

    private static final int MAX_ENTITIES = 1000;
    private static final int MAX_CHUNKS = 500;

    private int warningCooldown = 0;

    @Override
    public void run() {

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

        if (entities > MAX_ENTITIES) {
            warning = "High entity count: " + entities;
        }

        if (chunks > MAX_CHUNKS) {
            warning = "High loaded chunk count: " + chunks;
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

            warningCooldown = 5;
        }
    }
}
