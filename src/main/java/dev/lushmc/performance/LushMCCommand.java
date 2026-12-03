
package dev.lushmc.performance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class LushMCCommand implements CommandExecutor {

    private static final String PERMISSION = "lushmc.admin";

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(ChatColor.RED +
                    "You don't have permission to use this command.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            LushMCPlugin plugin = (LushMCPlugin) Bukkit
                    .getPluginManager().getPlugin("LushMC");

            if (plugin == null) {
                sender.sendMessage(ChatColor.RED
                        + "Could not find LushMC!");
                return true;
            }

            plugin.reloadConfig();
            plugin.restartPerformanceMonitor();

            sender.sendMessage(ChatColor.GREEN
                    + "LushMC configuration reloaded!");

            return true;
        }

        if (args.length > 0) {
            sender.sendMessage(ChatColor.RED
                    + "Usage: /lushmc or /lushmc reload");
            return true;
        }

        sender.sendMessage(ChatColor.GOLD + "===== LushMC =====");

        sender.sendMessage(ChatColor.YELLOW + "Version: "
                + ChatColor.WHITE + Bukkit.getBukkitVersion());

        sender.sendMessage(ChatColor.YELLOW + "Players online: "
                + ChatColor.WHITE + Bukkit.getOnlinePlayers().size());

        Runtime runtime = Runtime.getRuntime();

        long maxMemory = runtime.maxMemory() / 1024 / 1024;
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory())
                / 1024 / 1024;
        long freeMemory = maxMemory - usedMemory;

        sender.sendMessage(ChatColor.YELLOW + "Used memory: "
                + ChatColor.WHITE + usedMemory + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Free memory: "
                + ChatColor.WHITE + freeMemory + " MB");

        sender.sendMessage(ChatColor.YELLOW + "Maximum memory: "
                + ChatColor.WHITE + maxMemory + " MB");

        LushMCPlugin plugin = (LushMCPlugin) Bukkit.getPluginManager()
                .getPlugin("LushMC");

        if (plugin != null && plugin.getTickMonitor() != null) {
            double tickTime = plugin.getTickMonitor().getAverageTickTime();

            sender.sendMessage(ChatColor.YELLOW + "Tick interval: "
                    + ChatColor.WHITE + String.format("%.2f ms", tickTime));
        }

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        sender.sendMessage(ChatColor.YELLOW + "Loaded entities: "
                + ChatColor.WHITE + entities);

        sender.sendMessage(ChatColor.YELLOW + "Loaded chunks: "
                + ChatColor.WHITE + chunks);

        sender.sendMessage(ChatColor.GOLD + "==================");

        return true;
    }
}
