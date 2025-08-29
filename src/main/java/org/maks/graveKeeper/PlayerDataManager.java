// PlayerDataManager.java
package org.maks.graveKeeper;

import org.bukkit.Bukkit;
import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.PlayerData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private final GraveKeeper plugin;
    private final Map<UUID, PlayerData> playerDataCache;

    public PlayerDataManager(GraveKeeper plugin) {
        this.plugin = plugin;
        this.playerDataCache = new HashMap<>();
    }

    public PlayerData getPlayerData(UUID uuid) {
        if (!playerDataCache.containsKey(uuid)) {
            String playerName = Bukkit.getOfflinePlayer(uuid).getName();
            PlayerData data = plugin.getDatabaseManager().loadPlayerData(uuid, playerName);
            playerDataCache.put(uuid, data);
        }
        return playerDataCache.get(uuid);
    }

    public void savePlayerData(PlayerData data) {
        plugin.getDatabaseManager().savePlayerData(data);
    }

    public void savePlayerDataAsync(PlayerData data) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            savePlayerData(data);
        });
    }

    public void saveAllPlayerData() {
        for (PlayerData data : playerDataCache.values()) {
            savePlayerData(data);
        }
    }

    public void clearCache(UUID uuid) {
        playerDataCache.remove(uuid);
    }
}