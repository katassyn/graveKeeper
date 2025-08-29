// DamageHandler.java
package org.maks.graveKeeper;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.MobFamily;
import org.maks.graveKeeper.PlayerData;

import java.util.Optional;
import java.util.Set;

public class DamageHandler implements Listener {

    private final GraveKeeper plugin;

    public DamageHandler(GraveKeeper plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        // Check if a player is dealing damage
        if (event.getDamager() instanceof Player) {
            handlePlayerDealtDamage(event);
        }

        // Check if a player is receiving damage
        if (event.getEntity() instanceof Player) {
            handlePlayerReceivedDamage(event);
        }
    }

    private void handlePlayerDealtDamage(EntityDamageByEntityEvent event) {
        Player player = (Player) event.getDamager();
        Entity target = event.getEntity();

        // Check if target is a MythicMob
        Optional<ActiveMob> mobOptional = MythicBukkit.inst().getMobManager().getActiveMob(target.getUniqueId());
        if (!mobOptional.isPresent()) {
            return;
        }

        ActiveMob activeMob = mobOptional.get();
        String mobName = activeMob.getType().getInternalName();

        // Get mob families
        Set<MobFamily> families = plugin.getMobFamilyManager().getMobFamilies(mobName);
        if (families.isEmpty()) {
            return;
        }

        // Calculate damage bonus
        PlayerData playerData = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());
        double maxBonus = 0.0;

        for (MobFamily family : families) {
            double bonus = playerData.calculateBonus(family, true);
            if (bonus > maxBonus) {
                maxBonus = bonus;
            }
        }

        // Apply damage bonus
        if (maxBonus > 0) {
            double originalDamage = event.getDamage();
            double newDamage = originalDamage * (1 + maxBonus);
            event.setDamage(newDamage);
        }
    }

    private void handlePlayerReceivedDamage(EntityDamageByEntityEvent event) {
        Player player = (Player) event.getEntity();
        Entity damager = event.getDamager();

        // Check if damager is a MythicMob
        Optional<ActiveMob> mobOptional = MythicBukkit.inst().getMobManager().getActiveMob(damager.getUniqueId());
        if (!mobOptional.isPresent()) {
            return;
        }

        ActiveMob activeMob = mobOptional.get();
        String mobName = activeMob.getType().getInternalName();

        // Get mob families
        Set<MobFamily> families = plugin.getMobFamilyManager().getMobFamilies(mobName);
        if (families.isEmpty()) {
            return;
        }

        // Calculate damage reduction
        PlayerData playerData = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());
        double maxReduction = 0.0;

        for (MobFamily family : families) {
            double reduction = playerData.calculateBonus(family, false);
            if (reduction > maxReduction) {
                maxReduction = reduction;
            }
        }

        // Apply damage reduction
        if (maxReduction > 0) {
            double originalDamage = event.getDamage();
            double newDamage = originalDamage * (1 - maxReduction);
            event.setDamage(newDamage);
        }
    }
}