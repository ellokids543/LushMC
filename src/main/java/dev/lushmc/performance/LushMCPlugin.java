
package dev.lushmc.performance;

import org.bukkit.plugin.java.JavaPlugin;

public final class LushMCPlugin extends JavaPlugin {

    private TickMonitor tickMonitor;
    private PerformanceMonitor performanceMonitor;

    @Override
    public void onEnable() {
        getLogger().info("LushMC Performance Engine enabled!");

        getCommand("lushmc").setExecutor(new LushMCCommand());

        tickMonitor = new TickMonitor();
        tickMonitor.runTaskTimer(this, 1L, 1L);

        performanceMonitor = new PerformanceMonitor();
        performanceMonitor.runTaskTimer(this, 20L, 1200L);

        getLogger().info("LushMC command registered!");
        getLogger().info("Tick monitor started!");
        getLogger().info("Performance monitor started!");
    }

    @Override
    public void onDisable() {
        if (tickMonitor != null) {
            tickMonitor.cancel();
        }

        if (performanceMonitor != null) {
            performanceMonitor.cancel();
        }

        getLogger().info("LushMC Performance Engine disabled.");
    }

    public TickMonitor getTickMonitor() {
        return tickMonitor;
    }
}
