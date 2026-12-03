
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class TickMonitor extends BukkitRunnable {

    private long lastTickTime;
    private double averageTickTime;

    public TickMonitor() {
        lastTickTime = System.nanoTime();
    }

    @Override
    public void run() {
        long currentTime = System.nanoTime();

        double tickTime = (currentTime - lastTickTime) / 1_000_000.0;

        lastTickTime = currentTime;

        if (averageTickTime == 0) {
            averageTickTime = tickTime;
        } else {
            averageTickTime = (averageTickTime * 0.8)
                    + (tickTime * 0.2);
        }
    }

    public double getAverageTickTime() {
        return averageTickTime;
    }
}
