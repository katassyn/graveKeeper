package org.maks.graveKeeper;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public class PlayerData {

    private final UUID uuid;
    private final String playerName;
    private Map<MobFamily, Long> kills;
    private ItemStack trophy;

    public PlayerData(UUID uuid, String playerName) {
        this.uuid = uuid;
        this.playerName = playerName;
        this.kills = new HashMap<>();
        for (MobFamily family : MobFamily.values()) {
            kills.put(family, 0L);
        }
        this.trophy = null;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public long getKills(MobFamily family) {
        return kills.getOrDefault(family, 0L);
    }

    public void addKill(MobFamily family) {
        kills.put(family, kills.getOrDefault(family, 0L) + 1);
    }

    public void setKills(Map<MobFamily, Long> kills) {
        this.kills = kills;
    }

    public KnowledgeTier getTier(MobFamily family) {
        return KnowledgeTier.getTierByKills(getKills(family));
    }

    public ItemStack getTrophy() {
        return trophy;
    }

    public void setTrophy(ItemStack trophy) {
        this.trophy = trophy;
    }

    public String getSerializedTrophy() {
        if (trophy == null) return null;

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {

            dataOutput.writeObject(trophy);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setSerializedTrophy(String data) {
        if (data == null || data.isEmpty()) {
            trophy = null;
            return;
        }

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {

            trophy = (ItemStack) dataInput.readObject();

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            trophy = null;
        }
    }

    public double calculateBonus(MobFamily family, boolean isDamageBonus) {
        KnowledgeTier tier = getTier(family);
        double baseBonus = tier.getBonusPercent() / 100.0;

        // Apply trophy multiplier if applicable
        if (trophy != null && isTrophyApplicable(family)) {
            int multiplier = getTrophyMultiplier();
            baseBonus *= multiplier;
        }

        return baseBonus;
    }

    private boolean isTrophyApplicable(MobFamily family) {
        if (trophy == null || !trophy.hasItemMeta()) return false;

        String displayName = trophy.getItemMeta().getDisplayName();
        if (displayName == null) return false;
        
        String cleanName = displayName.toLowerCase();

        // Map trophy names to their applicable families
        switch (family) {
            case FIRE:
                return cleanName.contains("grimmor") || cleanName.contains("grimmag") ||
                       cleanName.contains("harbinger") || cleanName.contains("herald");
            case UNDEAD:
                return cleanName.contains("grimmor") || cleanName.contains("grimmag") ||
                       cleanName.contains("heredorn") || cleanName.contains("heredur") ||
                       cleanName.contains("kalith") || cleanName.contains("khalys") ||
                       cleanName.contains("mortrix") || cleanName.contains("mortis");
            case WATER:
                return cleanName.contains("heredorn") || cleanName.contains("heredur") ||
                       cleanName.contains("sigrosmar") || cleanName.contains("sigrismarr") ||
                       cleanName.contains("gorgra") || cleanName.contains("gorga");
            case WILD:
                return cleanName.contains("araksha") || cleanName.contains("arachna") ||
                       cleanName.contains("bearok") || cleanName.contains("bearach") ||
                       cleanName.contains("sigrosmar") || cleanName.contains("sigrismarr") ||
                       cleanName.contains("m`edara") || cleanName.contains("medusa");
            case POISON:
                return cleanName.contains("araksha") || cleanName.contains("arachna") ||
                       cleanName.contains("bearok") || cleanName.contains("bearach") ||
                       cleanName.contains("m`edara") || cleanName.contains("medusa") ||
                       cleanName.contains("gorgra") || cleanName.contains("gorga");
            case SHADOW:
                return cleanName.contains("kalith") || cleanName.contains("khalys") ||
                       cleanName.contains("mortrix") || cleanName.contains("mortis") ||
                       cleanName.contains("harbinger") || cleanName.contains("herald");
            default:
                return false;
        }
    }

    private int getTrophyMultiplier() {
        if (trophy == null || !trophy.hasItemMeta()) return 1;

        String displayName = trophy.getItemMeta().getDisplayName();
        if (displayName == null) return 1;

        // Check trophy tier in display name
        if (displayName.contains("[ III ]")) return 4;
        if (displayName.contains("[ II ]")) return 3;
        if (displayName.contains("[ I ]")) return 2;

        return 1;
    }
    
    public double getBaseTierBonus(MobFamily family) {
        KnowledgeTier tier = getTier(family);
        return tier.getBonusPercent() / 100.0;
    }
    
    public int getTrophyMultiplierForFamily(MobFamily family) {
        if (trophy == null || !isTrophyApplicable(family)) {
            return 1;
        }
        return getTrophyMultiplier();
    }
}
