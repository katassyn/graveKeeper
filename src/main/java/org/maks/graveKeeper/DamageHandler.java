// DamageHandler.java
package org.maks.graveKeeper;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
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

        // Calculate damage reduction from knowledge
        PlayerData playerData = plugin.getPlayerDataManager().getPlayerData(player.getUniqueId());
        double maxKnowledgeReduction = 0.0;

        for (MobFamily family : families) {
            double reduction = playerData.calculateBonus(family, false);
            if (reduction > maxKnowledgeReduction) {
                maxKnowledgeReduction = reduction;
            }
        }

        // Calculate thread weaving protection
        double threadWeavingReduction = calculateThreadWeavingReduction(player, families);

        // Apply total damage reduction
        double totalReduction = maxKnowledgeReduction + threadWeavingReduction;
        if (totalReduction > 0) {
            double originalDamage = event.getDamage();
            double newDamage = originalDamage * (1 - totalReduction);
            event.setDamage(newDamage);
        }
    }

    private double calculateThreadWeavingReduction(Player player, Set<MobFamily> attackerFamilies) {
        double maxReduction = 0.0;

        // Check chestplate
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate != null) {
            double reduction = getThreadWeavingReduction(chestplate, attackerFamilies);
            if (reduction > maxReduction) {
                maxReduction = reduction;
            }
        }

        // Check leggings
        ItemStack leggings = player.getInventory().getLeggings();
        if (leggings != null) {
            double reduction = getThreadWeavingReduction(leggings, attackerFamilies);
            if (reduction > maxReduction) {
                maxReduction = reduction;
            }
        }

        return maxReduction;
    }

    private double getThreadWeavingReduction(ItemStack armor, Set<MobFamily> attackerFamilies) {
        ItemMeta meta = armor.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return 0.0;
        }

        for (String line : meta.getLore()) {
            String stripped = ChatColor.stripColor(line).toLowerCase();
            if (stripped.contains("thread weaving:")) {
                // Parse the thread weaving line
                // Format: "Thread Weaving: <Type> <Percentage>"
                for (MobFamily family : attackerFamilies) {
                    if (stripped.contains(family.name().toLowerCase())) {
                        // Extract percentage
                        if (stripped.contains("5%")) {
                            return 0.05; // 5% reduction
                        } else if (stripped.contains("3%")) {
                            return 0.03; // 3% reduction
                        } else if (stripped.contains("2%")) {
                            return 0.02; // 2% reduction
                        }
                    }
                }
            }
        }

        return 0.0;
    }
}