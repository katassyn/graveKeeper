// MobFamily.java
package org.maks.graveKeeper;

import org.bukkit.ChatColor;

public enum MobFamily {
    UNDEAD("Undead", ChatColor.DARK_GRAY, "undead"),
    SHADOW("Shadow", ChatColor.GRAY, "shadow"),
    FIRE("Fire", ChatColor.RED, "fire"),
    WATER("Water", ChatColor.BLUE, "water"),
    WILD("Wild", ChatColor.GREEN, "wild"),
    POISON("Poison", ChatColor.DARK_PURPLE, "poison");

    private final String displayName;
    private final ChatColor color;
    private final String configKey;

    MobFamily(String displayName, ChatColor color, String configKey) {
        this.displayName = displayName;
        this.color = color;
        this.configKey = configKey;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ChatColor getColor() {
        return color;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getColoredName() {
        return color + "" + ChatColor.BOLD + displayName.toUpperCase();
    }
}


