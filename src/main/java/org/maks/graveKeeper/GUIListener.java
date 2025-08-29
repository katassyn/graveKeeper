package org.maks.graveKeeper;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.PlayerData;

public class GUIListener implements Listener {

    private final GraveKeeper plugin;

    public GUIListener(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().contains("Grave Keeper")) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());
        
        // Allow interaction with player's own inventory (bottom slots)
        if (event.getClickedInventory() == player.getInventory()) {
            return; // Don't cancel - allow normal inventory interaction
        }
        
        // Cancel clicks on GUI slots (except trophy slot)
        event.setCancelled(true);

        // Handle trophy slot (slot 13)
        if (event.getSlot() == 13) {
            handleTrophySlotClick(event, player, data);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!event.getView().getTitle().contains("Grave Keeper")) {
            return;
        }

        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());

        // Save data when GUI is closed
        plugin.getPlayerDataManager().savePlayerDataAsync(data);
    }
    
    private void handleTrophySlotClick(InventoryClickEvent event, Player player, PlayerData data) {
        ItemStack cursor = event.getCursor();
        ItemStack currentTrophy = data.getTrophy();
        ClickType clickType = event.getClick();
        
        // Handle different click types
        if (clickType == ClickType.LEFT || clickType == ClickType.RIGHT) {
            if (cursor != null && cursor.getType() != Material.AIR) {
                // Player has item on cursor - try to equip as trophy
                if (plugin.getTrophyManager().isValidTrophy(cursor)) {
                    // Equip new trophy and give back old one
                    ItemStack newTrophy = cursor.clone();
                    newTrophy.setAmount(1); // Only take 1 item
                    
                    data.setTrophy(newTrophy);
                    
                    // Update cursor
                    if (cursor.getAmount() > 1) {
                        cursor.setAmount(cursor.getAmount() - 1);
                        event.setCursor(cursor);
                    } else {
                        event.setCursor(currentTrophy);
                    }
                    
                    player.sendMessage(ChatColor.GREEN + "✓ Trophy equipped successfully!");
                    plugin.getPlayerDataManager().savePlayerDataAsync(data);
                    refreshGUI(player);
                } else {
                    player.sendMessage(ChatColor.RED + "✗ This item is not a valid trophy!");
                }
            } else if (currentTrophy != null) {
                // Remove current trophy
                data.setTrophy(null);
                event.setCursor(currentTrophy);
                
                player.sendMessage(ChatColor.YELLOW + "Trophy removed!");
                plugin.getPlayerDataManager().savePlayerDataAsync(data);
                refreshGUI(player);
            }
        } else if (clickType == ClickType.SHIFT_LEFT || clickType == ClickType.SHIFT_RIGHT) {
            // Handle shift-click from player inventory
            if (currentTrophy != null) {
                // Try to give trophy back to player
                if (player.getInventory().addItem(currentTrophy).isEmpty()) {
                    data.setTrophy(null);
                    player.sendMessage(ChatColor.YELLOW + "Trophy moved to inventory!");
                    plugin.getPlayerDataManager().savePlayerDataAsync(data);
                    refreshGUI(player);
                } else {
                    player.sendMessage(ChatColor.RED + "✗ Not enough space in inventory!");
                }
            }
        }
    }
    
    private void refreshGUI(Player player) {
        // Small delay to prevent flickering
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getGraveKeeperGUI().openGUI(player);
        }, 1L);
    }
}