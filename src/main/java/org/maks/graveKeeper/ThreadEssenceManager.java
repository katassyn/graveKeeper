package org.maks.graveKeeper;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class ThreadEssenceManager {

    private final GraveKeeper plugin;

    public ThreadEssenceManager(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    public enum ThreadEssenceType {
        BASIC("thread_essence", "§7Thread Essence", Material.NETHER_BRICK, "§o§7Basic Thread Weaving material"),
        SHADOW("shadow_thread_essence", "§5Shadow Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        UNDEAD("undead_thread_essence", "§8Undead Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        FIRE("fire_thread_essence", "§cFire Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        WATER("water_thread_essence", "§bWater Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        WILD("wild_thread_essence", "§aWild Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        POISON("poison_thread_essence", "§2Poison Thread Essence", Material.MAGMA_CREAM, "§o§aRare Thread Weaving material"),
        LEGENDARY_SHADOW("legendary_shadow_thread_essence", "§5§lLegendary Shadow Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material"),
        LEGENDARY_UNDEAD("legendary_undead_thread_essence", "§8§lLegendary Undead Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material"),
        LEGENDARY_FIRE("legendary_fire_thread_essence", "§c§lLegendary Fire Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material"),
        LEGENDARY_WATER("legendary_water_thread_essence", "§b§lLegendary Water Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material"),
        LEGENDARY_WILD("legendary_wild_thread_essence", "§a§lLegendary Wild Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material"),
        LEGENDARY_POISON("legendary_poison_thread_essence", "§2§lLegendary Poison Thread Essence", Material.RABBIT_FOOT, "§o§cLegendary Thread Weaving material");

        private final String id;
        private final String displayName;
        private final Material material;
        private final String lore;

        ThreadEssenceType(String id, String displayName, Material material, String lore) {
            this.id = id;
            this.displayName = displayName;
            this.material = material;
            this.lore = lore;
        }

        public String getId() {
            return id;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Material getMaterial() {
            return material;
        }

        public String getLore() {
            return lore;
        }

        public boolean isLegendary() {
            return name().startsWith("LEGENDARY_");
        }

        public boolean isRare() {
            return !isLegendary() && this != BASIC;
        }

        public MobFamily getAssociatedFamily() {
            String familyName = name().replace("LEGENDARY_", "").toLowerCase();
            try {
                return MobFamily.valueOf(familyName.toUpperCase());
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }

    public ItemStack createThreadEssence(ThreadEssenceType type) {
        ItemStack item = new ItemStack(type.getMaterial());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(type.getDisplayName());
            meta.setLore(Arrays.asList(type.getLore()));
            meta.addEnchant(Enchantment.DURABILITY, 10, true);
            meta.setUnbreakable(true);
            item.setItemMeta(meta);
        }

        return item;
    }

    public List<ThreadEssenceType> getDroppedEssences(String mobName, Set<MobFamily> mobFamilies) {
        List<ThreadEssenceType> drops = new ArrayList<>();
        boolean testingMode = plugin.getConfig().getBoolean("thread_weaving.testing", false);

        if (testingMode) {
            // In testing mode, drop all possible types
            drops.add(ThreadEssenceType.BASIC);
            for (MobFamily family : mobFamilies) {
                if (isThreadFamily(family)) {
                    drops.add(getRareEssenceForFamily(family));
                    drops.add(getLegendaryEssenceForFamily(family));
                }
            }
            return drops;
        }

        // Basic thread essence - 1% chance
        if (Math.random() <= 0.01) {
            drops.add(ThreadEssenceType.BASIC);
        }

        // Rare essences - 0.5% chance for appropriate families
        for (MobFamily family : mobFamilies) {
            if (isThreadFamily(family) && Math.random() <= 0.005) {
                drops.add(getRareEssenceForFamily(family));
            }
        }

        // Legendary essences - 0.1% chance for appropriate families
        for (MobFamily family : mobFamilies) {
            if (isThreadFamily(family) && Math.random() <= 0.001) {
                drops.add(getLegendaryEssenceForFamily(family));
            }
        }

        return drops;
    }

    private boolean isThreadFamily(MobFamily family) {
        return family == MobFamily.SHADOW || family == MobFamily.UNDEAD ||
               family == MobFamily.FIRE || family == MobFamily.WATER ||
               family == MobFamily.WILD || family == MobFamily.POISON;
    }

    private ThreadEssenceType getRareEssenceForFamily(MobFamily family) {
        switch (family) {
            case SHADOW: return ThreadEssenceType.SHADOW;
            case UNDEAD: return ThreadEssenceType.UNDEAD;
            case FIRE: return ThreadEssenceType.FIRE;
            case WATER: return ThreadEssenceType.WATER;
            case WILD: return ThreadEssenceType.WILD;
            case POISON: return ThreadEssenceType.POISON;
            default: return ThreadEssenceType.BASIC;
        }
    }

    private ThreadEssenceType getLegendaryEssenceForFamily(MobFamily family) {
        switch (family) {
            case SHADOW: return ThreadEssenceType.LEGENDARY_SHADOW;
            case UNDEAD: return ThreadEssenceType.LEGENDARY_UNDEAD;
            case FIRE: return ThreadEssenceType.LEGENDARY_FIRE;
            case WATER: return ThreadEssenceType.LEGENDARY_WATER;
            case WILD: return ThreadEssenceType.LEGENDARY_WILD;
            case POISON: return ThreadEssenceType.LEGENDARY_POISON;
            default: return ThreadEssenceType.BASIC;
        }
    }
}