
package dev.lushmc.performance;

import org.bukkit.plugin.java.JavaPlugin;

public final class LushMCPlugin extends JavaPlugin {

    private TickMonitor tickMonitor;

    @Override
    public void onEnable() {
        getLogger().info("LushMC Performance Engine enabled!");

        getCommand("lushmc").setExecutor(new LushMCCommand());

        tickMonitor = new TickMonitor();
        tickMonitor.runTaskTimer(this, 1L, 1L);

        getLogger().info("LushMC command registered!");
        getLogger().info("Tick monitor started!");
    }

    @Override
    public void onDisable() {
        if (tickMonitor != null) {
            tickMonitor.cancel();
        }

        getLogger().info("LushMC Performance Engine disabled.");
    }

    public TickMonitor getTickMonitor() {
        return tickMonitor;
    }
}
