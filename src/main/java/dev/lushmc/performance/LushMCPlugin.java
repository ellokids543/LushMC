
package dev.lushmc.performance;

import org.bukkit.plugin.java.JavaPlugin;

public final class LushMCPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("LushMC Performance Engine enabled!");

        getCommand("lushmc").setExecutor(new LushMCCommand());

        getLogger().info("LushMC command registered!");
    }

    @Override
    public void onDisable() {
        getLogger().info("LushMC Performance Engine disabled.");
    }
}
