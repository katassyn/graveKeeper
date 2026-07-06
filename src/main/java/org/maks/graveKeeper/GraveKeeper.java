package org.maks.graveKeeper;

import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.maks.graveKeeper.GraveKeeperCommand;
import org.maks.graveKeeper.DatabaseManager;
import org.maks.graveKeeper.GraveKeeperGUI;
import org.maks.graveKeeper.DamageHandler;
import org.maks.graveKeeper.GUIListener;
import org.maks.graveKeeper.PlayerDataManager;
import org.maks.graveKeeper.TrophyManager;
import org.maks.graveKeeper.MobFamilyManager;

import java.util.logging.Level;

public final class GraveKeeper extends JavaPlugin {

    private static GraveKeeper instance;
    private DatabaseManager databaseManager;
    private PlayerDataManager playerDataManager;
    private TrophyManager trophyManager;
    private MobFamilyManager mobFamilyManager;
    private ThreadEssenceManager threadEssenceManager;
    private MythicBukkit mythicBukkit;
    private GraveKeeperGUI graveKeeperGUI;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize MythicMobs API
        if (!setupMythicMobs()) {
            getLogger().log(Level.SEVERE, "MythicMobs not found! Disabling GraveKeeper...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize database
        if (!setupDatabase()) {
            getLogger().log(Level.SEVERE, "Failed to connect to database! Disabling GraveKeeper...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize managers
        mobFamilyManager = new MobFamilyManager(this);
        playerDataManager = new PlayerDataManager(this);
        trophyManager = new TrophyManager(this);
        threadEssenceManager = new ThreadEssenceManager(this);
        graveKeeperGUI = new GraveKeeperGUI(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new MobKillListener(this), this);
        getServer().getPluginManager().registerEvents(new DamageHandler(this), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new ThreadWeavingListener(this), this);

        // Register command and tab completer
        GraveKeeperCommand commandExecutor = new GraveKeeperCommand(this);
        getCommand("grave_keeper").setExecutor(commandExecutor);
        getCommand("grave_keeper").setTabCompleter(commandExecutor);

        // Register thread weaving command
        ThreadWeavingCommand threadWeavingCommand = new ThreadWeavingCommand(this);
        getCommand("thread_weaving").setExecutor(threadWeavingCommand);

        getLogger().info("GraveKeeper has been enabled successfully!");
    }

    @Override
    public void onDisable() {
        // Save all player data
        if (playerDataManager != null) {
            playerDataManager.saveAllPlayerData();
        }

        // Close database connection
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }

        getLogger().info("GraveKeeper has been disabled!");
    }

    private boolean setupMythicMobs() {
        if (getServer().getPluginManager().getPlugin("MythicMobs") != null) {
            mythicBukkit = MythicBukkit.inst();
            return true;
        }
        return false;
    }

    private boolean setupDatabase() {
        FileConfiguration config = getConfig();
        String host = config.getString("database.host");
        int port = config.getInt("database.port");
        String database = config.getString("database.name");
        String username = config.getString("database.user");
        String password = config.getString("database.password");

        databaseManager = new DatabaseManager(this, host, port, database, username, password);
        return databaseManager.connect();
    }

    public static GraveKeeper getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public TrophyManager getTrophyManager() {
        return trophyManager;
    }

    public MobFamilyManager getMobFamilyManager() {
        return mobFamilyManager;
    }

    public MythicBukkit getMythicBukkit() {
        return mythicBukkit;
    }

    public GraveKeeperGUI getGraveKeeperGUI() {
        return graveKeeperGUI;
    }

    public ThreadEssenceManager getThreadEssenceManager() {
        return threadEssenceManager;
    }
}