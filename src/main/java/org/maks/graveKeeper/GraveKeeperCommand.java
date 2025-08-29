package org.maks.graveKeeper;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.GraveKeeperGUI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GraveKeeperCommand implements CommandExecutor, TabCompleter {

    private final GraveKeeper plugin;
    private final GraveKeeperGUI gui;

    public GraveKeeperCommand(GraveKeeper plugin) {
        this.plugin = plugin;
        this.gui = new GraveKeeperGUI(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        // Check permission
        if (!player.hasPermission("gravekeeper.use")) {
            player.sendMessage(ChatColor.RED + "✗ You don't have permission to use this command!");
            return true;
        }

        if (args.length == 0) {
            // Open the GUI
            gui.openGUI(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help":
                sendHelpMessage(player);
                break;

            case "reload":
                if (!player.hasPermission("gravekeeper.admin")) {
                    player.sendMessage(ChatColor.RED + "✗ You don't have permission to reload the plugin!");
                    return true;
                }

                plugin.reloadConfig();
                player.sendMessage(ChatColor.GREEN + "✓ GraveKeeper configuration reloaded!");
                break;

            case "stats":
                sendStatsMessage(player);
                break;

            default:
                player.sendMessage(ChatColor.RED + "Unknown subcommand. Use " + ChatColor.YELLOW + "/grave_keeper help" + ChatColor.RED + " for help.");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            completions.add("help");
            completions.add("stats");

            if (sender.hasPermission("gravekeeper.admin")) {
                completions.add("reload");
            }

            return filterCompletions(completions, args[0]);
        }

        return null;
    }

    private List<String> filterCompletions(List<String> completions, String input) {
        List<String> filtered = new ArrayList<>();
        String lowercaseInput = input.toLowerCase();

        for (String completion : completions) {
            if (completion.toLowerCase().startsWith(lowercaseInput)) {
                filtered.add(completion);
            }
        }

        return filtered;
    }

    private void sendHelpMessage(Player player) {
        player.sendMessage("");
        player.sendMessage(ChatColor.DARK_PURPLE + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage(ChatColor.LIGHT_PURPLE + "       GRAVE KEEPER HELP");
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + " /grave_keeper" + ChatColor.WHITE + " - Open the Grave Keeper GUI");
        player.sendMessage(ChatColor.YELLOW + " /grave_keeper help" + ChatColor.WHITE + " - Show this help message");
        player.sendMessage(ChatColor.YELLOW + " /grave_keeper stats" + ChatColor.WHITE + " - View your statistics");

        if (player.hasPermission("gravekeeper.admin")) {
            player.sendMessage(ChatColor.YELLOW + " /grave_keeper reload" + ChatColor.WHITE + " - Reload the configuration");
        }

        player.sendMessage("");
        player.sendMessage(ChatColor.GRAY + " Hunt creatures to gain knowledge and");
        player.sendMessage(ChatColor.GRAY + " unlock powerful bonuses against them!");
        player.sendMessage(ChatColor.DARK_PURPLE + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage("");
    }

    private void sendStatsMessage(Player player) {
        var data = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());

        player.sendMessage("");
        player.sendMessage(ChatColor.DARK_PURPLE + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage(ChatColor.LIGHT_PURPLE + "       YOUR GRAVE KEEPER STATISTICS");
        player.sendMessage("");

        long totalKills = 0;
        for (var family : org.maks.graveKeeper.MobFamily.values()) {
            long kills = data.getKills(family);
            totalKills += kills;
            var tier = data.getTier(family);

            String tierDisplay = tier == org.maks.graveKeeper.KnowledgeTier.NONE ?
                    ChatColor.GRAY + "None" :
                    ChatColor.GREEN + "Tier " + tier.getTier();

            player.sendMessage(ChatColor.YELLOW + " " + family.getDisplayName() + ": " +
                    ChatColor.WHITE + kills + " kills " +
                    ChatColor.DARK_GRAY + "(" + tierDisplay + ChatColor.DARK_GRAY + ")");
        }

        player.sendMessage("");
        player.sendMessage(ChatColor.GOLD + " Total Kills: " + ChatColor.WHITE + totalKills);

        if (data.getTrophy() != null) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + " Active Trophy: " + data.getTrophy().getItemMeta().getDisplayName());
        }

        player.sendMessage(ChatColor.DARK_PURPLE + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage("");
    }
}