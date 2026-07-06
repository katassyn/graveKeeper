package org.maks.graveKeeper;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ThreadWeavingCommand implements CommandExecutor {

    private final GraveKeeper plugin;

    public ThreadWeavingCommand(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("gravekeeper.threadweaving")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to use thread weaving.");
            return true;
        }

        ThreadWeavingGUI.openMainMenu(player);
        return true;
    }
}