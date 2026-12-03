
package dev.lushmc.performance;

import org.bukkit.plugin.java.JavaPlugin;

public final class LushMCPlugin extends JavaPlugin {

    private TickMonitor tickMonitor;
    private PerformanceMonitor performanceMonitor;

    private long startupTimeNanos;

    @Override
    public void onEnable() {
        startupTimeNanos = System.nanoTime();

        saveDefaultConfig();

        getLogger().info("LushMC Performance Engine enabled!");

        if (getCommand("lushmc") != null) {
            getCommand("lushmc").setExecutor(new LushMCCommand(this));
        }

        tickMonitor = new TickMonitor();
        tickMonitor.runTaskTimer(this, 1L, 1L);

        restartPerformanceMonitor();

        getLogger().info("LushMC command registered!");
        getLogger().info("Tick monitor started!");
    }

    public void restartPerformanceMonitor() {
        if (performanceMonitor != null) {
            performanceMonitor.cancel();
        }

        if (!getConfig().getBoolean("performance.enabled", true)) {
            getLogger().info("Performance monitoring is disabled.");
            return;
        }

        performanceMonitor = new PerformanceMonitor(this);

        long checkInterval = getConfig()
                .getLong("performance.check-interval", 60);

        checkInterval = Math.max(1, checkInterval);

        performanceMonitor.runTaskTimer(
                this,
                20L,
                checkInterval * 20L
        );

        getLogger().info("Performance monitor started!");
    }

    public long getUptimeSeconds() {
        return (System.nanoTime() - startupTimeNanos)
                / 1_000_000_000L;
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

    public PerformanceMonitor getPerformanceMonitor() {
        return performanceMonitor;
    }

    public TickMonitor getTickMonitor() {
        return tickMonitor;
    }
}
