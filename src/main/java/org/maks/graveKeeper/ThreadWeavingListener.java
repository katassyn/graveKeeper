package org.maks.graveKeeper;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThreadWeavingListener implements Listener {

    private final GraveKeeper plugin;
    private final Map<Player, ThreadWeavingData> playerData = new HashMap<>();
    private Economy economy;

    // PouchAPI integration via reflection
    private static Class<?> pouchAPIClass;
    private static Method getItemQuantityMethod;
    private static Method updateItemQuantityMethod;
    private static Object pouchAPI;

    public ThreadWeavingListener(GraveKeeper plugin) {
        this.plugin = plugin;
        setupVault();
        setupPouchAPI();
    }

    private void setupVault() {
        if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
            var registration = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (registration != null) {
                economy = registration.getProvider();
            }
        }
    }

    private void setupPouchAPI() {
        if (Bukkit.getPluginManager().getPlugin("IngredientPouchPlugin") != null) {
            try {
                // Get the API class
                pouchAPIClass = Class.forName("com.maks.ingredientpouchplugin.api.PouchAPI");

                // Get the plugin instance
                org.bukkit.plugin.Plugin pouchPlugin = Bukkit.getPluginManager().getPlugin("IngredientPouchPlugin");
                if (pouchPlugin == null) {
                    plugin.getLogger().warning("IngredientPouchPlugin not found!");
                    return;
                }

                // Get the API instance from the plugin
                Class<?> pluginClass = Class.forName("com.maks.ingredientpouchplugin.IngredientPouchPlugin");
                Method getAPIMethod = pluginClass.getMethod("getAPI");
                Object apiInstance = getAPIMethod.invoke(pouchPlugin);

                // Get the API methods
                getItemQuantityMethod = pouchAPIClass.getMethod("getItemQuantity", String.class, String.class);
                updateItemQuantityMethod = pouchAPIClass.getMethod("updateItemQuantity", String.class, String.class, int.class);

                // Store the API instance
                pouchAPI = apiInstance;

                plugin.getLogger().info("Successfully initialized IngredientPouch API integration");
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to initialize IngredientPouch API: " + e.getMessage());
            }
        }
    }

    private static class ThreadWeavingData {
        String threadType = null;
        int quality = 0; // 0 = none, 1 = 2%, 2 = 3%, 3 = 5%
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        Inventory top = event.getView().getTopInventory();
        String title = event.getView().getTitle();

        if (title.equals(ThreadWeavingGUI.TITLE_MAIN)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null) return;

            if (clicked.getType() == Material.LOOM) {
                ThreadWeavingGUI.openWeaveMenu(player);
                playerData.put(player, new ThreadWeavingData());
            } else if (clicked.getType() == Material.SHEARS) {
                ThreadWeavingGUI.openExtractMenu(player);
            }
        } else if (title.equals(ThreadWeavingGUI.TITLE_WEAVE)) {
            handleWeaveMenu(event, player, top);
        } else if (title.equals(ThreadWeavingGUI.TITLE_EXTRACT)) {
            handleExtractMenu(event, player, top);
        }
    }

    private void handleWeaveMenu(InventoryClickEvent event, Player player, Inventory inv) {
        if (event.getClickedInventory() == inv) {
            int slot = event.getSlot();
            ThreadWeavingData data = playerData.getOrDefault(player, new ThreadWeavingData());

            if (slot == 13) {
                // Armor slot - allow placing/removing items
                event.setCancelled(false);
            } else if (slot == 19 || slot == 21 || slot == 23 || slot == 25 || slot == 28 || slot == 30) {
                // Thread type selection
                event.setCancelled(true);
                String threadType = "";
                switch (slot) {
                    case 19: threadType = "shadow"; break;
                    case 21: threadType = "undead"; break;
                    case 23: threadType = "fire"; break;
                    case 25: threadType = "water"; break;
                    case 28: threadType = "wild"; break;
                    case 30: threadType = "poison"; break;
                }
                data.threadType = threadType;
                playerData.put(player, data);
                updateWeaveDisplay(player, inv, data);
            } else if (slot == 38 || slot == 40 || slot == 42) {
                // Quality selection
                event.setCancelled(true);
                data.quality = slot == 38 ? 1 : (slot == 40 ? 2 : 3);
                playerData.put(player, data);
                updateWeaveDisplay(player, inv, data);
            } else if (slot == 49) {
                // Confirm weaving
                event.setCancelled(true);
                handleWeaveConfirm(player, inv, data);
            } else {
                event.setCancelled(true);
            }
        }
    }

    private void handleExtractMenu(InventoryClickEvent event, Player player, Inventory inv) {
        if (event.getClickedInventory() == inv) {
            int slot = event.getSlot();

            if (slot == 13) {
                // Armor slot - allow placing/removing items
                event.setCancelled(false);
            } else if (slot == 22) {
                // Confirm extraction
                event.setCancelled(true);
                handleExtractConfirm(player, inv);
            } else {
                event.setCancelled(true);
            }
        }
    }

    private void updateWeaveDisplay(Player player, Inventory inv, ThreadWeavingData data) {
        // Update thread type selection visual feedback
        int[] threadSlots = {19, 21, 23, 25, 28, 30};
        String[] threadTypes = {"shadow", "undead", "fire", "water", "wild", "poison"};

        for (int i = 0; i < threadSlots.length; i++) {
            ItemStack item = inv.getItem(threadSlots[i]);
            if (item != null) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    List<String> lore = meta.getLore();
                    if (lore == null) lore = new ArrayList<>();

                    // Remove old selection indicator
                    lore.removeIf(line -> line.contains("SELECTED"));

                    // Add selection indicator if this is selected
                    if (data.threadType != null && data.threadType.equals(threadTypes[i])) {
                        lore.add(ChatColor.GREEN + "✓ SELECTED");
                    }

                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
            }
        }

        // Update quality selection visual feedback
        int[] qualitySlots = {38, 40, 42};
        for (int i = 0; i < qualitySlots.length; i++) {
            ItemStack item = inv.getItem(qualitySlots[i]);
            if (item != null) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    List<String> lore = meta.getLore();
                    if (lore == null) lore = new ArrayList<>();

                    // Remove old selection indicator
                    lore.removeIf(line -> line.contains("SELECTED"));

                    // Add selection indicator if this quality is selected
                    if (data.quality == i + 1) {
                        lore.add(ChatColor.GREEN + "✓ SELECTED");
                    }

                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
            }
        }
    }

    private void handleWeaveConfirm(Player player, Inventory inv, ThreadWeavingData data) {
        ItemStack armor = inv.getItem(13);
        if (armor == null) {
            player.sendMessage(ChatColor.RED + "Please place an armor piece to weave.");
            return;
        }

        if (!isValidArmor(armor)) {
            player.sendMessage(ChatColor.RED + "Only chestplates and leggings can be thread woven.");
            return;
        }

        if (hasThreadWeaving(armor)) {
            player.sendMessage(ChatColor.RED + "This armor already has thread weaving. Extract it first.");
            return;
        }

        if (data.threadType == null || data.quality == 0) {
            player.sendMessage(ChatColor.RED + "Please select both thread type and quality.");
            return;
        }

        if (player.getLevel() < 50) {
            player.sendMessage(ChatColor.RED + "You need to be at least level 50!");
            return;
        }

        // Check materials and money
        if (!hasRequiredMaterials(player, data)) {
            if (pouchAPI == null) {
                player.sendMessage(ChatColor.RED + "Thread weaving system is not available (IngredientPouchPlugin not found).");
            } else {
                player.sendMessage(ChatColor.RED + "You don't have the required materials.");
                // Show what's needed vs what they have
                sendMaterialsInfo(player, data);
            }
            return;
        }

        long cost = getWeavingCost(data.quality);
        if (economy == null || !economy.has(player, cost)) {
            player.sendMessage(ChatColor.RED + "You don't have enough money. Cost: " + formatMoney(cost));
            return;
        }

        // Consume materials and money
        consumeMaterials(player, data);
        economy.withdrawPlayer(player, cost);

        // Apply thread weaving
        applyThreadWeaving(armor, data);
        player.sendMessage(ChatColor.GREEN + "Thread weaving applied successfully!");

        player.closeInventory();
    }

    private void handleExtractConfirm(Player player, Inventory inv) {
        ItemStack armor = inv.getItem(13);
        if (armor == null) {
            player.sendMessage(ChatColor.RED + "Please place an armor piece to extract from.");
            return;
        }

        if (!hasThreadWeaving(armor)) {
            player.sendMessage(ChatColor.RED + "This armor doesn't have thread weaving.");
            return;
        }

        long cost = 100000000L; // 100M
        if (economy == null || !economy.has(player, cost)) {
            player.sendMessage(ChatColor.RED + "You don't have enough money. Cost: " + formatMoney(cost));
            return;
        }

        economy.withdrawPlayer(player, cost);
        removeThreadWeaving(armor);
        player.sendMessage(ChatColor.GREEN + "Thread weaving extracted successfully!");

        player.closeInventory();
    }

    private boolean isValidArmor(ItemStack item) {
        Material type = item.getType();
        return type.name().endsWith("_CHESTPLATE") || type.name().endsWith("_LEGGINGS");
    }

    private boolean hasThreadWeaving(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) return false;

        for (String line : meta.getLore()) {
            if (ChatColor.stripColor(line).contains("Thread Weaving:")) {
                return true;
            }
        }
        return false;
    }

    private boolean hasRequiredMaterials(Player player, ThreadWeavingData data) {
        if (pouchAPI == null || getItemQuantityMethod == null) return false;

        try {
            String uuid = player.getUniqueId().toString();
            int[] basicRequired = {64, 256, 1024};
            int[] rareRequired = {16, 64, 256};
            int[] legendaryRequired = {2, 16, 64};

            int basicNeeded = basicRequired[data.quality - 1];
            int rareNeeded = rareRequired[data.quality - 1];
            int legendaryNeeded = legendaryRequired[data.quality - 1];

            String rareType = data.threadType + "_thread_essence";
            String legendaryType = "legendary_" + data.threadType + "_thread_essence";

            Object basicResult = getItemQuantityMethod.invoke(pouchAPI, uuid, "thread_essence");
            Object rareResult = getItemQuantityMethod.invoke(pouchAPI, uuid, rareType);
            Object legendaryResult = getItemQuantityMethod.invoke(pouchAPI, uuid, legendaryType);

            int basicAmount = basicResult instanceof Integer ? (Integer) basicResult : 0;
            int rareAmount = rareResult instanceof Integer ? (Integer) rareResult : 0;
            int legendaryAmount = legendaryResult instanceof Integer ? (Integer) legendaryResult : 0;

            return basicAmount >= basicNeeded && rareAmount >= rareNeeded && legendaryAmount >= legendaryNeeded;
        } catch (Exception e) {
            plugin.getLogger().warning("Error checking required materials: " + e.getMessage());
            return false;
        }
    }

    private void consumeMaterials(Player player, ThreadWeavingData data) {
        if (pouchAPI == null || updateItemQuantityMethod == null) return;

        try {
            String uuid = player.getUniqueId().toString();
            int[] basicRequired = {64, 256, 1024};
            int[] rareRequired = {16, 64, 256};
            int[] legendaryRequired = {2, 16, 64};

            int basicNeeded = basicRequired[data.quality - 1];
            int rareNeeded = rareRequired[data.quality - 1];
            int legendaryNeeded = legendaryRequired[data.quality - 1];

            String rareType = data.threadType + "_thread_essence";
            String legendaryType = "legendary_" + data.threadType + "_thread_essence";

            updateItemQuantityMethod.invoke(pouchAPI, uuid, "thread_essence", -basicNeeded);
            updateItemQuantityMethod.invoke(pouchAPI, uuid, rareType, -rareNeeded);
            updateItemQuantityMethod.invoke(pouchAPI, uuid, legendaryType, -legendaryNeeded);
        } catch (Exception e) {
            plugin.getLogger().warning("Error consuming materials: " + e.getMessage());
        }
    }

    private long getWeavingCost(int quality) {
        switch (quality) {
            case 1: return 250000000L; // 250M
            case 2: return 500000000L; // 500M
            case 3: return 1000000000L; // 1B
            default: return 0;
        }
    }

    private void applyThreadWeaving(ItemStack armor, ThreadWeavingData data) {
        ItemMeta meta = armor.getItemMeta();
        if (meta == null) return;

        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

        // Find insertion point (above rarity line)
        int insertIndex = lore.size();
        for (int i = 0; i < lore.size(); i++) {
            String stripped = ChatColor.stripColor(lore.get(i)).toLowerCase();
            if (stripped.contains("rarity:")) {
                insertIndex = i;
                break;
            }
        }

        // Add thread weaving line
        String qualityText = data.quality == 1 ? "2%" : (data.quality == 2 ? "3%" : "5%");
        String threadColor = getThreadColor(data.threadType);
        String threadName = capitalizeFirst(data.threadType);

        String threadLine = ChatColor.WHITE + "Thread Weaving: " + threadColor + threadName + " " + qualityText;
        lore.add(insertIndex, threadLine);

        // Normalize rarity line to ensure proper formatting
        normalizeRarityLine(lore);

        meta.setLore(lore);
        armor.setItemMeta(meta);
    }

    private void removeThreadWeaving(ItemStack armor) {
        ItemMeta meta = armor.getItemMeta();
        if (meta == null || !meta.hasLore()) return;

        List<String> lore = new ArrayList<>(meta.getLore());
        lore.removeIf(line -> ChatColor.stripColor(line).contains("Thread Weaving:"));

        meta.setLore(lore);
        armor.setItemMeta(meta);
    }

    private String getThreadColor(String threadType) {
        switch (threadType) {
            case "shadow": return ChatColor.GRAY.toString();
            case "undead": return ChatColor.DARK_GRAY.toString();
            case "fire": return ChatColor.RED.toString();
            case "water": return ChatColor.BLUE.toString();
            case "wild": return ChatColor.GREEN.toString();
            case "poison": return ChatColor.DARK_GREEN.toString();
            default: return ChatColor.WHITE.toString();
        }
    }

    private void normalizeRarityLine(List<String> lore) {
        boolean found = false;
        for (int i = 0; i < lore.size(); ) {
            String stripped = ChatColor.stripColor(lore.get(i)).trim().toLowerCase();
            if (stripped.startsWith("rarity:")) {
                if (!found) {
                    String line = lore.get(i);
                    int idx = line.toLowerCase().indexOf("rarity:");
                    String suffix = line.substring(idx + "rarity:".length());
                    if (suffix.startsWith(ChatColor.RESET.toString())) {
                        suffix = suffix.substring(ChatColor.RESET.toString().length());
                    }

                    lore.set(i, ChatColor.WHITE.toString() + ChatColor.BOLD + "Rarity:" + ChatColor.RESET + suffix);
                    found = true;
                    i++;
                } else {
                    lore.remove(i);
                }
            } else {
                i++;
            }
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void sendMaterialsInfo(Player player, ThreadWeavingData data) {
        if (pouchAPI == null || getItemQuantityMethod == null) return;

        try {
            String uuid = player.getUniqueId().toString();
            int[] basicRequired = {64, 256, 1024};
            int[] rareRequired = {16, 64, 256};
            int[] legendaryRequired = {2, 16, 64};

            int basicNeeded = basicRequired[data.quality - 1];
            int rareNeeded = rareRequired[data.quality - 1];
            int legendaryNeeded = legendaryRequired[data.quality - 1];

            String rareType = data.threadType + "_thread_essence";
            String legendaryType = "legendary_" + data.threadType + "_thread_essence";

            Object basicResult = getItemQuantityMethod.invoke(pouchAPI, uuid, "thread_essence");
            Object rareResult = getItemQuantityMethod.invoke(pouchAPI, uuid, rareType);
            Object legendaryResult = getItemQuantityMethod.invoke(pouchAPI, uuid, legendaryType);

            int basicHave = basicResult instanceof Integer ? (Integer) basicResult : 0;
            int rareHave = rareResult instanceof Integer ? (Integer) rareResult : 0;
            int legendaryHave = legendaryResult instanceof Integer ? (Integer) legendaryResult : 0;

            player.sendMessage(ChatColor.YELLOW + "Required materials:");
            player.sendMessage(ChatColor.WHITE + "• Thread Essence: " + (basicHave >= basicNeeded ? ChatColor.GREEN : ChatColor.RED) + basicHave + "/" + basicNeeded);
            player.sendMessage(ChatColor.WHITE + "• " + capitalizeFirst(data.threadType) + " Thread Essence: " + (rareHave >= rareNeeded ? ChatColor.GREEN : ChatColor.RED) + rareHave + "/" + rareNeeded);
            player.sendMessage(ChatColor.WHITE + "• Legendary " + capitalizeFirst(data.threadType) + " Thread Essence: " + (legendaryHave >= legendaryNeeded ? ChatColor.GREEN : ChatColor.RED) + legendaryHave + "/" + legendaryNeeded);
        } catch (Exception e) {
            plugin.getLogger().warning("Error getting materials info: " + e.getMessage());
        }
    }

    private String formatMoney(long amount) {
        if (amount >= 1000000000L) {
            return (amount / 1000000000L) + "B$";
        } else if (amount >= 1000000L) {
            return (amount / 1000000L) + "M$";
        } else if (amount >= 1000L) {
            return (amount / 1000L) + "K$";
        }
        return amount + "$";
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            String title = event.getView().getTitle();

            if (title.equals(ThreadWeavingGUI.TITLE_WEAVE) || title.equals(ThreadWeavingGUI.TITLE_EXTRACT)) {
                // Return any items left in the GUI slots
                Inventory inv = event.getInventory();
                ItemStack armor = null;

                if (title.equals(ThreadWeavingGUI.TITLE_WEAVE)) {
                    armor = inv.getItem(13);
                } else if (title.equals(ThreadWeavingGUI.TITLE_EXTRACT)) {
                    armor = inv.getItem(13);
                }

                if (armor != null) {
                    player.getInventory().addItem(armor);
                }

                playerData.remove(player);
            }
        }
    }
}