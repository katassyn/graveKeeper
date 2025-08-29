
// GraveKeeperGUI.java
package org.maks.graveKeeper;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.KnowledgeTier;
import org.maks.graveKeeper.MobFamily;
import org.maks.graveKeeper.PlayerData;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class GraveKeeperGUI {

    private final GraveKeeper plugin;
    private static final DecimalFormat FORMAT = new DecimalFormat("#,###");

    public GraveKeeperGUI(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    public void openGUI(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());

        Inventory gui = Bukkit.createInventory(null, 54, ChatColor.DARK_GRAY + "» " + ChatColor.DARK_PURPLE + "Grave Keeper");

        // Add decorative border
        ItemStack border = createBorderItem();
        for (int i = 0; i < 9; i++) {
            gui.setItem(i, border);
            gui.setItem(45 + i, border);
        }
        for (int i = 9; i < 45; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }

        // Add mob family stats with custom positioning
        // Row 1: Undead(19), Shadow(22), Fire(25)
        // Row 2: Water(28), Wild(31), Poison(34)
        gui.setItem(19, createFamilyItem(data, MobFamily.UNDEAD));
        gui.setItem(22, createFamilyItem(data, MobFamily.SHADOW));
        gui.setItem(25, createFamilyItem(data, MobFamily.FIRE));
        gui.setItem(28, createFamilyItem(data, MobFamily.WATER));
        gui.setItem(31, createFamilyItem(data, MobFamily.WILD));
        gui.setItem(34, createFamilyItem(data, MobFamily.POISON));

        // Add trophy slot
        ItemStack trophySlot = createTrophySlot(data);
        gui.setItem(13, trophySlot);

        // Add player statistics overview
        gui.setItem(40, createStatisticsItem(data));

        // Add help/info item
        gui.setItem(49, createInfoItem());

        player.openInventory(gui);
    }

    private ItemStack createBorderItem() {
        ItemStack item = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GRAY + "");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFamilyItem(PlayerData data, MobFamily family) {
        Material material;
        switch (family) {
            case UNDEAD:
                material = Material.BONE;
                break;
            case SHADOW:
                material = Material.COAL;
                break;
            case FIRE:
                material = Material.BLAZE_POWDER;
                break;
            case WATER:
                material = Material.WATER_BUCKET;
                break;
            case WILD:
                material = Material.VINE;
                break;
            case POISON:
                material = Material.SLIME_BALL;
                break;
            default:
                material = Material.BARRIER;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        long kills = data.getKills(family);
        KnowledgeTier tier = data.getTier(family);
        KnowledgeTier nextTier = getNextTier(tier);

        meta.setDisplayName(family.getColoredName() + ChatColor.GRAY + " Knowledge");

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.YELLOW + "Current Tier: " + ChatColor.WHITE + getTierDisplay(tier));
        lore.add(ChatColor.YELLOW + "Total Kills: " + ChatColor.WHITE + FORMAT.format(kills));
        lore.add("");

        if (tier != KnowledgeTier.NONE) {
            double baseBonus = data.getBaseTierBonus(family);
            int trophyMultiplier = data.getTrophyMultiplierForFamily(family);
            double finalBonus = data.calculateBonus(family, true);
            
            lore.add(ChatColor.GREEN + "Active Bonuses:");
            
            // Base tier bonus
            lore.add(ChatColor.GRAY + " ► " + ChatColor.WHITE + "+" + (int)(baseBonus * 100) + "% " + ChatColor.GRAY + "Base (" + tier.getTier() + " tier)");
            
            // Trophy multiplier if applicable
            if (trophyMultiplier > 1) {
                lore.add(ChatColor.GRAY + " ► " + ChatColor.LIGHT_PURPLE + "x" + trophyMultiplier + " Trophy Multiplier");
                lore.add(ChatColor.GRAY + " ► " + ChatColor.YELLOW + "=" + (int)(finalBonus * 100) + "% " + ChatColor.GOLD + "TOTAL BONUS");
            } else {
                lore.add(ChatColor.GRAY + " ► " + ChatColor.YELLOW + "=" + (int)(finalBonus * 100) + "% " + ChatColor.GOLD + "TOTAL BONUS");
            }
            
            lore.add("");
            lore.add(ChatColor.GREEN + "Effects:");
            lore.add(ChatColor.GRAY + " • " + ChatColor.WHITE + "+" + (int)(finalBonus * 100) + "% " + ChatColor.GRAY + "Damage vs " + family.getDisplayName());
            lore.add(ChatColor.GRAY + " • " + ChatColor.WHITE + "+" + (int)(finalBonus * 100) + "% " + ChatColor.GRAY + "Defense vs " + family.getDisplayName());
        }

        if (nextTier != null) {
            lore.add("");
            lore.add(ChatColor.DARK_AQUA + "Next Tier: " + ChatColor.AQUA + "Tier " + nextTier.getTier());
            lore.add(ChatColor.DARK_AQUA + "Progress: " + ChatColor.AQUA + FORMAT.format(kills) + "/" + FORMAT.format(nextTier.getRequiredKills()));

            // Add progress bar
            double progress = (double) kills / nextTier.getRequiredKills();
            lore.add(ChatColor.DARK_AQUA + "Progress: " + createProgressBar(progress));
        } else {
            lore.add("");
            lore.add(ChatColor.GOLD + "★ " + ChatColor.YELLOW + "Maximum tier achieved!");
        }

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTrophySlot(PlayerData data) {
        ItemStack item;
        ItemMeta meta;

        if (data.getTrophy() != null) {
            item = data.getTrophy().clone();
            meta = item.getItemMeta();
            List<String> lore = meta.getLore() != null ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            lore.add("");
            lore.add(ChatColor.YELLOW + "» Click to remove trophy");
            meta.setLore(lore);
            item.setItemMeta(meta);
        } else {
            item = new ItemStack(Material.ITEM_FRAME);
            meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Trophy Slot");
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(ChatColor.GRAY + "Place a boss trophy here to");
            lore.add(ChatColor.GRAY + "multiply your knowledge bonuses!");
            lore.add("");
            lore.add(ChatColor.YELLOW + "» Click with trophy to equip");
            lore.add(ChatColor.DARK_GRAY + "(Limit: 1 trophy at a time)");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

    private ItemStack createStatisticsItem(PlayerData data) {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "📊 " + ChatColor.YELLOW + "Statistics Overview");

        List<String> lore = new ArrayList<>();
        lore.add("");

        long totalKills = 0;
        for (MobFamily family : MobFamily.values()) {
            totalKills += data.getKills(family);
        }

        lore.add(ChatColor.YELLOW + "Total Creature Kills: " + ChatColor.WHITE + FORMAT.format(totalKills));
        lore.add("");
        lore.add(ChatColor.YELLOW + "Knowledge Tiers Achieved:");

        for (MobFamily family : MobFamily.values()) {
            KnowledgeTier tier = data.getTier(family);
            String tierStr = tier == KnowledgeTier.NONE ? ChatColor.GRAY + "None" :
                    ChatColor.GREEN + "Tier " + tier.getTier();
            lore.add(ChatColor.GRAY + " ► " + family.getColor() + family.getDisplayName() + ": " + tierStr);
        }

        if (data.getTrophy() != null) {
            lore.add("");
            lore.add(ChatColor.LIGHT_PURPLE + "Active Trophy: " + data.getTrophy().getItemMeta().getDisplayName());
        }

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createInfoItem() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "ⓘ " + ChatColor.WHITE + "Information");

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.YELLOW + "Knowledge Tier Requirements:");
        lore.add(ChatColor.GRAY + " Tier 1: " + ChatColor.WHITE + "10,000 kills " + ChatColor.GREEN + "(+1% bonus)");
        lore.add(ChatColor.GRAY + " Tier 2: " + ChatColor.WHITE + "25,000 kills " + ChatColor.GREEN + "(+2% bonus)");
        lore.add(ChatColor.GRAY + " Tier 3: " + ChatColor.WHITE + "50,000 kills " + ChatColor.GREEN + "(+3% bonus)");
        lore.add(ChatColor.GRAY + " Tier 4: " + ChatColor.WHITE + "200,000 kills " + ChatColor.GREEN + "(+5% bonus)");
        lore.add("");
        lore.add(ChatColor.YELLOW + "Trophy Effects:");
        lore.add(ChatColor.GRAY + " [ I ] Trophies: " + ChatColor.WHITE + "2x multiplier");
        lore.add(ChatColor.GRAY + " [ II ] Trophies: " + ChatColor.WHITE + "3x multiplier");
        lore.add(ChatColor.GRAY + " [ III ] Trophies: " + ChatColor.WHITE + "4x multiplier");
        lore.add("");
        lore.add(ChatColor.DARK_GRAY + "Bonuses don't stack - only the");
        lore.add(ChatColor.DARK_GRAY + "highest bonus applies per creature!");

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private String getTierDisplay(KnowledgeTier tier) {
        switch (tier) {
            case NONE:
                return ChatColor.GRAY + "Unlearned";
            case TIER_1:
                return ChatColor.WHITE + "Tier " + ChatColor.GREEN + "I";
            case TIER_2:
                return ChatColor.WHITE + "Tier " + ChatColor.YELLOW + "II";
            case TIER_3:
                return ChatColor.WHITE + "Tier " + ChatColor.GOLD + "III";
            case TIER_4:
                return ChatColor.WHITE + "Tier " + ChatColor.RED + "IV";
            default:
                return ChatColor.GRAY + "Unknown";
        }
    }

    private KnowledgeTier getNextTier(KnowledgeTier current) {
        switch (current) {
            case NONE:
                return KnowledgeTier.TIER_1;
            case TIER_1:
                return KnowledgeTier.TIER_2;
            case TIER_2:
                return KnowledgeTier.TIER_3;
            case TIER_3:
                return KnowledgeTier.TIER_4;
            case TIER_4:
                return null;
            default:
                return null;
        }
    }

    private String createProgressBar(double progress) {
        int filled = (int) (progress * 20);
        filled = Math.min(filled, 20);

        StringBuilder bar = new StringBuilder();
        bar.append(ChatColor.GREEN);

        for (int i = 0; i < 20; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append(ChatColor.GRAY).append("█");
            }
        }

        bar.append(ChatColor.WHITE).append(" ").append((int)(progress * 100)).append("%");
        return bar.toString();
    }
}