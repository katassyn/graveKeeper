package org.maks.graveKeeper;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ThreadWeavingGUI {

    public static final String TITLE_MAIN = ChatColor.DARK_PURPLE + "Thread Weaving";
    public static final String TITLE_WEAVE = ChatColor.DARK_PURPLE + "Weave Thread";
    public static final String TITLE_EXTRACT = ChatColor.DARK_PURPLE + "Extract Thread";

    private static ItemStack createFiller() {
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            glass.setItemMeta(meta);
        }
        return glass;
    }

    private static ItemStack createMenuItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) {
                meta.setLore(Arrays.asList(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public static void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE_MAIN);
        ItemStack filler = createFiller();

        // Fill with glass
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, filler);
        }

        // Main menu options
        inv.setItem(11, createMenuItem(Material.LOOM,
            ChatColor.GREEN + "Weave Thread",
            ChatColor.GRAY + "Add thread protection to armor",
            ChatColor.YELLOW + "Requires materials and money"));

        inv.setItem(15, createMenuItem(Material.SHEARS,
            ChatColor.RED + "Extract Thread",
            ChatColor.GRAY + "Remove thread protection from armor",
            ChatColor.YELLOW + "Costs 100M$ to extract"));

        player.openInventory(inv);
    }

    public static void openWeaveMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_WEAVE);
        ItemStack filler = createFiller();

        // Fill with glass
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, filler);
        }

        // Clear slots for armor piece
        inv.clear(13); // Armor slot

        // Thread type selection buttons (2x3 grid above quality)
        // Row 1: Shadow, Undead
        inv.setItem(19, createMenuItem(Material.COAL,
            ChatColor.GRAY + "Shadow Thread",
            ChatColor.GRAY + "Reduces damage from Shadow mobs"));

        inv.setItem(21, createMenuItem(Material.BONE,
            ChatColor.DARK_GRAY + "Undead Thread",
            ChatColor.GRAY + "Reduces damage from Undead mobs"));

        // Row 2: Fire, Water
        inv.setItem(23, createMenuItem(Material.BLAZE_POWDER,
            ChatColor.RED + "Fire Thread",
            ChatColor.GRAY + "Reduces damage from Fire mobs"));

        inv.setItem(25, createMenuItem(Material.WATER_BUCKET,
            ChatColor.BLUE + "Water Thread",
            ChatColor.GRAY + "Reduces damage from Water mobs"));

        // Row 3: Wild, Poison
        inv.setItem(28, createMenuItem(Material.VINE,
            ChatColor.GREEN + "Wild Thread",
            ChatColor.GRAY + "Reduces damage from Wild mobs"));

        inv.setItem(30, createMenuItem(Material.SLIME_BALL,
            ChatColor.DARK_GREEN + "Poison Thread",
            ChatColor.GRAY + "Reduces damage from Poison mobs"));

        // Quality selection buttons
        inv.setItem(38, createMenuItem(Material.IRON_INGOT,
            ChatColor.WHITE + "Basic Quality (2%)",
            "",
            ChatColor.GRAY + "Required Materials:",
            ChatColor.WHITE + "• 64x Thread Essence",
            ChatColor.WHITE + "• 16x Rare Thread Essence",
            ChatColor.WHITE + "• 2x Legendary Thread Essence",
            "",
            ChatColor.YELLOW + "Cost: " + ChatColor.GREEN + "250,000,000$"));

        inv.setItem(40, createMenuItem(Material.GOLD_INGOT,
            ChatColor.YELLOW + "Enhanced Quality (3%)",
            "",
            ChatColor.GRAY + "Required Materials:",
            ChatColor.WHITE + "• 256x Thread Essence",
            ChatColor.WHITE + "• 64x Rare Thread Essence",
            ChatColor.WHITE + "• 16x Legendary Thread Essence",
            "",
            ChatColor.YELLOW + "Cost: " + ChatColor.GREEN + "500,000,000$"));

        inv.setItem(42, createMenuItem(Material.DIAMOND,
            ChatColor.AQUA + "Superior Quality (5%)",
            "",
            ChatColor.GRAY + "Required Materials:",
            ChatColor.WHITE + "• 1024x Thread Essence",
            ChatColor.WHITE + "• 256x Rare Thread Essence",
            ChatColor.WHITE + "• 64x Legendary Thread Essence",
            "",
            ChatColor.YELLOW + "Cost: " + ChatColor.GREEN + "1,000,000,000$"));

        // Confirm button
        inv.setItem(49, createMenuItem(Material.ANVIL,
            ChatColor.GREEN + "Confirm Weaving",
            ChatColor.YELLOW + "Click to apply selected thread"));

        player.openInventory(inv);
    }

    public static void openExtractMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE_EXTRACT);
        ItemStack filler = createFiller();

        // Fill with glass
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, filler);
        }

        // Clear slot for armor piece
        inv.clear(13);

        // Confirm button
        inv.setItem(22, createMenuItem(Material.ANVIL,
            ChatColor.RED + "Confirm Extraction (100M$)",
            ChatColor.YELLOW + "Click to remove thread protection"));

        player.openInventory(inv);
    }
}