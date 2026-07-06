package org.maks.graveKeeper;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.maks.graveKeeper.GraveKeeper;

import java.util.Arrays;
import java.util.List;

public class TrophyManager {

    private final GraveKeeper plugin;
    // Support both legacy and updated trophy names
    private final List<String> validTrophyNames = Arrays.asList(
            "Grimmor Trophy", "Grimmag Trophy",
            "Araksha Trophy", "Arachna Trophy",
            "King Heredorn Trophy", "King Heredur Trophy",
            "Bearok Trophy", "Bearach Trophy",
            "Kalith Trophy", "Khalys Trophy",
            "Mortrix Trophy", "Mortis Trophy",
            "Harbinger Trophy", "Herald Trophy",
            "Sigrosmar Trophy", "Sigrismarr Trophy",
            "M`Edara Trophy", "Medusa Trophy",
            "Gorgra Trophy", "Gorga Trophy"
    );

    public TrophyManager(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    public boolean isValidTrophy(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (!meta.hasDisplayName()) {
            return false;
        }

        String displayName = ChatColor.stripColor(meta.getDisplayName());

        // Check if it contains any valid trophy name
        for (String trophyName : validTrophyNames) {
            if (displayName.contains(trophyName)) {
                // Check if it has the correct tier marking
                if (displayName.contains("[ I ]") ||
                        displayName.contains("[ II ]") ||
                        displayName.contains("[ III ]")) {
                    return true;
                }
            }
        }

        return false;
    }

    public int getTrophyTier(ItemStack trophy) {
        if (trophy == null || !trophy.hasItemMeta()) {
            return 0;
        }

        String displayName = trophy.getItemMeta().getDisplayName();

        if (displayName.contains("[ III ]")) {
            return 3;
        } else if (displayName.contains("[ II ]")) {
            return 2;
        } else if (displayName.contains("[ I ]")) {
            return 1;
        }

        return 0;
    }
}
