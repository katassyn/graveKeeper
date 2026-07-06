// MobKillListener.java
package org.maks.graveKeeper;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.KnowledgeTier;
import org.maks.graveKeeper.MobFamily;
import org.maks.graveKeeper.PlayerData;

import java.util.*;

public class MobKillListener implements Listener {

    private final GraveKeeper plugin;
    private final Random random = new Random();

    public MobKillListener(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMythicMobDeath(MythicMobDeathEvent event) {
        if (event.getKiller() == null || !(event.getKiller() instanceof Player)) {
            return;
        }

        Player killer = (Player) event.getKiller();
        String mobName = event.getMobType().getInternalName();

        // Get mob families for this mob
        Set<MobFamily> families = plugin.getMobFamilyManager().getMobFamilies(mobName);
        if (families.isEmpty()) {
            return;
        }

        // Update kill counts for each family
        PlayerData playerData = plugin.getPlayerDataManager().getPlayerData(killer.getUniqueId());
        boolean leveledUp = false;

        for (MobFamily family : families) {
            long oldKills = playerData.getKills(family);
            playerData.addKill(family);
            long newKills = playerData.getKills(family);

            // Check for tier advancement
            KnowledgeTier oldTier = KnowledgeTier.getTierByKills(oldKills);
            KnowledgeTier newTier = KnowledgeTier.getTierByKills(newKills);

            if (oldTier != newTier) {
                leveledUp = true;
                sendTierAdvancementMessage(killer, family, newTier);
            }
        }

        // Check for boss trophy drops
        if (plugin.getMobFamilyManager().isBoss(mobName)) {
            handleBossTrophyDrop(killer, mobName, playerData);
        }

        // Save player data asynchronously
        plugin.getPlayerDataManager().savePlayerDataAsync(playerData);
    }

    private void sendTierAdvancementMessage(Player player, MobFamily family, KnowledgeTier tier) {
        player.sendMessage("");
        player.sendMessage(ChatColor.GOLD + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage(ChatColor.YELLOW + "  " + ChatColor.BOLD + "KNOWLEDGE ADVANCEMENT!");
        player.sendMessage("");
        player.sendMessage(ChatColor.WHITE + "  You've reached " + ChatColor.GREEN + "Tier " + tier.getTier() +
                ChatColor.WHITE + " knowledge of " + family.getColoredName() + ChatColor.WHITE + " creatures!");
        player.sendMessage(ChatColor.WHITE + "  Bonus: " + ChatColor.AQUA + "+" + tier.getBonusPercent() + "%" +
                ChatColor.WHITE + " damage & defense");
        player.sendMessage("");
        player.sendMessage(ChatColor.GOLD + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        player.sendMessage("");
    }

    private void handleBossTrophyDrop(Player player, String bossName, PlayerData playerData) {
        // Check if player has Tier 3 in any relevant family
        Set<MobFamily> bossFamilies = plugin.getMobFamilyManager().getMobFamilies(bossName);
        boolean hasTier3 = false;

        for (MobFamily family : bossFamilies) {
            if (playerData.getTier(family).getTier() >= 3) {
                hasTier3 = true;
                break;
            }
        }

        if (!hasTier3) {
            return;
        }

        // Determine drop chance based on boss difficulty
        double dropChance;
        if (bossName.endsWith("_blood")) {
            dropChance = 0.02; // 2% for blood difficulty
        } else {
            dropChance = 0.01; // 1% for inf and hell difficulty
        }

        if (random.nextDouble() > dropChance) {
            return;
        }

        // Create and drop trophy
        ItemStack trophy = createTrophy(bossName);
        if (trophy != null) {
            player.getWorld().dropItemNaturally(player.getLocation(), trophy);

            // Record the drop in database
            plugin.getDatabaseManager().recordBossDrop(player.getUniqueId(), bossName, trophy.getItemMeta().getDisplayName());

            // Announce the drop
            player.sendMessage("");
            player.sendMessage(ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "★ LEGENDARY TROPHY DROP! ★");
            player.sendMessage(ChatColor.LIGHT_PURPLE + "You've obtained a " + trophy.getItemMeta().getDisplayName() + ChatColor.LIGHT_PURPLE + "!");
            player.sendMessage("");
        }
    }

    private ItemStack createTrophy(String bossName) {
        String baseName = bossName.toLowerCase()
                .replace("_inf", "")
                .replace("_hell", "")
                .replace("_blood", "");

        // Determine which boss and create appropriate trophy (always Tier I)
        if (baseName.contains("grimmor") || baseName.contains("grimmag")) {
            return createGrimmagTrophy();
        } else if (baseName.contains("araksha") || baseName.contains("arachna")) {
            return createArachnaTrophy();
        } else if (baseName.contains("heredorn") || baseName.contains("heredur")) {
            return createHeredurTrophy();
        } else if (baseName.contains("bearok") || baseName.contains("bearach")) {
            return createBearachTrophy();
        } else if (baseName.contains("kalith") || baseName.contains("khalys")) {
            return createKhalysTrophy();
        } else if (baseName.contains("mortrix") || baseName.contains("mortis")) {
            return createMortisTrophy();
        } else if (baseName.contains("harbinger") || baseName.contains("herald")) {
            return createHeraldTrophy();
        } else if (baseName.contains("sigrosmar") || baseName.contains("sigrismarr")) {
            return createSigrismarrTrophy();
        } else if (baseName.contains("m`edara") || baseName.contains("medusa")) {
            return createMedusaTrophy();
        } else if (baseName.contains("gorgra") || baseName.contains("gorga")) {
            return createGorgaTrophy();
        }

        return null;
    }

    private ItemStack createGrimmagTrophy() {
        ItemStack trophy = new ItemStack(Material.SKELETON_SKULL);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.RED + "Grimmor Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.RED + ChatColor.BOLD + "FIRE" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_GRAY + ChatColor.BOLD + "UNDEAD"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createArachnaTrophy() {
        ItemStack trophy = new ItemStack(Material.WITHER_SKELETON_SKULL);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_GREEN + "Araksha Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_GREEN + ChatColor.BOLD + "WILD" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_PURPLE + ChatColor.BOLD + "POISON"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createHeredurTrophy() {
        ItemStack trophy = new ItemStack(Material.DRAGON_HEAD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_BLUE + "King Heredorn Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_GRAY + ChatColor.BOLD + "UNDEAD" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_BLUE + ChatColor.BOLD + "WATER"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createBearachTrophy() {
        ItemStack trophy = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_GREEN + "Bearok Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_GREEN + ChatColor.BOLD + "WILD" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_PURPLE + ChatColor.BOLD + "POISON"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createKhalysTrophy() {
        ItemStack trophy = new ItemStack(Material.ZOMBIE_HEAD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.GRAY + "Kalith Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.GRAY + ChatColor.BOLD + "SHADOW" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_GRAY + ChatColor.BOLD + "UNDEAD"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createMortisTrophy() {
        ItemStack trophy = new ItemStack(Material.CREEPER_HEAD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_GRAY + "Mortrix Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_GRAY + ChatColor.BOLD + "UNDEAD" +
                        ChatColor.GRAY + " & " + ChatColor.GRAY + ChatColor.BOLD + "SHADOW"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createHeraldTrophy() {
        ItemStack trophy = new ItemStack(Material.PIGLIN_HEAD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_RED + "Harbinger Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.GRAY + ChatColor.BOLD + "SHADOW" +
                        ChatColor.GRAY + " & " + ChatColor.RED + ChatColor.BOLD + "FIRE"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createSigrismarrTrophy() {
        ItemStack trophy = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.AQUA + "Sigrosmar Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_BLUE + ChatColor.BOLD + "WATER" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_GREEN + ChatColor.BOLD + "WILD"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createMedusaTrophy() {
        ItemStack trophy = new ItemStack(Material.LAPIS_LAZULI);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.GREEN + "M`Edara Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_PURPLE + ChatColor.BOLD + "POISON" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_GREEN + ChatColor.BOLD + "WILD"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }

    private ItemStack createGorgaTrophy() {
        ItemStack trophy = new ItemStack(Material.RAW_COPPER);
        ItemMeta meta = trophy.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "[ I ] " + ChatColor.DARK_AQUA + "Gorgra Trophy");
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Doubles gravekeeper bonuses for " + ChatColor.DARK_PURPLE + ChatColor.BOLD + "POISON" +
                        ChatColor.GRAY + " & " + ChatColor.DARK_BLUE + ChatColor.BOLD + "WATER"
        ));
        trophy.setItemMeta(meta);
        return trophy;
    }
}