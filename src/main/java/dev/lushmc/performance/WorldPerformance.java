
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.World;

public class WorldPerformance {

    public static void printWorldStatistics() {

        Bukkit.getLogger().info("[LushMC] World Performance Report");

        for (World world : Bukkit.getWorlds()) {

            int entities = world.getEntities().size();
            int chunks = world.getLoadedChunks().length;

            Bukkit.getLogger().info(
                    "[LushMC] World: " + world.getName()
                            + " | Entities: " + entities
                            + " | Loaded Chunks: " + chunks
            );
        }
    }
}
