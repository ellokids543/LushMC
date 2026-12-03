
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

public class WorldPerformance {

    public static void sendWorldStatistics(CommandSender sender) {

        sender.sendMessage(ChatColor.GOLD
                + "===== World Performance =====");

        for (World world : Bukkit.getWorlds()) {

            int entities = world.getEntities().size();
            int chunks = world.getLoadedChunks().length;

            sender.sendMessage(ChatColor.YELLOW
                    + "World: " + ChatColor.WHITE + world.getName());

            sender.sendMessage(ChatColor.GRAY
                    + "  Entities: " + ChatColor.WHITE + entities);

            sender.sendMessage(ChatColor.GRAY
                    + "  Loaded chunks: " + ChatColor.WHITE + chunks);
        }

        sender.sendMessage(ChatColor.GOLD
                + "==============================");
    }
}
