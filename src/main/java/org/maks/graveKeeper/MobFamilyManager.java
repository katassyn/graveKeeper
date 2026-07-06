package org.maks.graveKeeper;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.MobFamily;

import java.util.*;

public class MobFamilyManager {

    private final GraveKeeper plugin;
    private final Map<String, Set<MobFamily>> mobFamilyMap;
    private final Set<String> bosses;

    public MobFamilyManager(GraveKeeper plugin) {
        this.plugin = plugin;
        this.mobFamilyMap = new HashMap<>();
        this.bosses = new HashSet<>();

        loadMobFamilies();
        identifyBosses();
    }

    private void loadMobFamilies() {
        FileConfiguration config = plugin.getConfig();

        for (MobFamily family : MobFamily.values()) {
            List<String> mobs = config.getStringList(family.getConfigKey());
            for (String mob : mobs) {
                mobFamilyMap.computeIfAbsent(mob, k -> new HashSet<>()).add(family);
            }
        }

        plugin.getLogger().info("Loaded " + mobFamilyMap.size() + " mob configurations");
    }

    private void identifyBosses() {
        // Boss names from quests
        String[] bossNames = {
                "grimmor", "grimmag",
                "araksha", "arachna",
                "heredorn", "heredur",
                "bearok", "bearach",
                "kalith", "khalys",
                "mortrix", "mortis",
                "harbinger", "herald",
                "sigrosmar", "sigrismarr",
                "m`edara", "medusa",
                "gorgra", "gorga"
        };

        String[] difficulties = {"_inf", "_hell", "_blood"};

        for (String bossName : bossNames) {
            for (String difficulty : difficulties) {
                // Check various patterns
                for (String mob : mobFamilyMap.keySet()) {
                    if (mob.toLowerCase().contains(bossName) && mob.toLowerCase().contains(difficulty)) {
                        bosses.add(mob);
                    }
                }
            }
        }

        plugin.getLogger().info("Identified " + bosses.size() + " boss variants");
    }

    public Set<MobFamily> getMobFamilies(String mobName) {
        return mobFamilyMap.getOrDefault(mobName, new HashSet<>());
    }

    public boolean isBoss(String mobName) {
        return bosses.contains(mobName);
    }

    public Set<String> getAllMobsInFamily(MobFamily family) {
        Set<String> mobs = new HashSet<>();
        for (Map.Entry<String, Set<MobFamily>> entry : mobFamilyMap.entrySet()) {
            if (entry.getValue().contains(family)) {
                mobs.add(entry.getKey());
            }
        }
        return mobs;
    }
}