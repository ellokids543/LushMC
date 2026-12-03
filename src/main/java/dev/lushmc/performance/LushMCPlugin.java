
package dev.lushmc.performance;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;

public final class LushMCPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("LushMC Performance Engine enabled!");
        getLogger().info("Running on Minecraft " +
                Bukkit.getBukkitVersion());

        getLogger().info("LushMC is ready!");
    }

    @Override
    public void onDisable() {
        getLogger().info("LushMC Performance Engine disabled.");
    }
}
