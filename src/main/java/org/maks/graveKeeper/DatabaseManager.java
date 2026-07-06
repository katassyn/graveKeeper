package org.maks.graveKeeper;

import org.maks.graveKeeper.GraveKeeper;
import org.maks.graveKeeper.PlayerData;
import org.maks.graveKeeper.MobFamily;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class DatabaseManager {

    private final GraveKeeper plugin;
    private HikariDataSource dataSource;
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;

    public DatabaseManager(GraveKeeper plugin, String host, int port, String database, String username, String password) {
        this.plugin = plugin;
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
    }

    public boolean connect() {
        try {
            if (dataSource != null && !dataSource.isClosed()) {
                return true;
            }

            synchronized (this) {
                if (dataSource != null && !dataSource.isClosed()) {
                    return true;
                }

                HikariConfig config = new HikariConfig();
                config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&autoReconnect=true");
                config.setUsername(username);
                config.setPassword(password);
                config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                
                // Connection pool settings
                config.setMaximumPoolSize(20); // Increased for 30+ players - grave data access
                config.setMinimumIdle(10); // Stable connections for grave retrieval
                config.setConnectionTimeout(30000);
                config.setIdleTimeout(600000);
                config.setMaxLifetime(1800000);
                config.setLeakDetectionThreshold(60000);
                
                dataSource = new HikariDataSource(config);

                createTables();
                plugin.getLogger().info("Successfully connected to MySQL database with HikariCP!");
                return true;
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not connect to database!", e);
            return false;
        }
    }

    private void createTables() throws SQLException {
        // Create player stats table
        String createStatsTable = "CREATE TABLE IF NOT EXISTS grave_keeper_stats (" +
                "uuid VARCHAR(36) PRIMARY KEY," +
                "player_name VARCHAR(16)," +
                "undead_kills BIGINT DEFAULT 0," +
                "shadow_kills BIGINT DEFAULT 0," +
                "fire_kills BIGINT DEFAULT 0," +
                "water_kills BIGINT DEFAULT 0," +
                "wild_kills BIGINT DEFAULT 0," +
                "poison_kills BIGINT DEFAULT 0," +
                "trophy_item TEXT," +
                "last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ");";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createStatsTable);
        }

        // Create boss drop tracking table
        String createBossDropTable = "CREATE TABLE IF NOT EXISTS grave_keeper_boss_drops (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "player_uuid VARCHAR(36)," +
                "boss_name VARCHAR(64)," +
                "trophy_type VARCHAR(32)," +
                "drop_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "INDEX idx_player (player_uuid)" +
                ");";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createBossDropTable);
        }
    }

    public void savePlayerData(PlayerData data) {
        String query = "INSERT INTO grave_keeper_stats (uuid, player_name, undead_kills, shadow_kills, " +
                "fire_kills, water_kills, wild_kills, poison_kills, trophy_item) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "player_name = VALUES(player_name), " +
                "undead_kills = VALUES(undead_kills), " +
                "shadow_kills = VALUES(shadow_kills), " +
                "fire_kills = VALUES(fire_kills), " +
                "water_kills = VALUES(water_kills), " +
                "wild_kills = VALUES(wild_kills), " +
                "poison_kills = VALUES(poison_kills), " +
                "trophy_item = VALUES(trophy_item);";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, data.getUuid().toString());
            statement.setString(2, data.getPlayerName());
            statement.setLong(3, data.getKills(MobFamily.UNDEAD));
            statement.setLong(4, data.getKills(MobFamily.SHADOW));
            statement.setLong(5, data.getKills(MobFamily.FIRE));
            statement.setLong(6, data.getKills(MobFamily.WATER));
            statement.setLong(7, data.getKills(MobFamily.WILD));
            statement.setLong(8, data.getKills(MobFamily.POISON));
            statement.setString(9, data.getSerializedTrophy());

            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save player data for " + data.getPlayerName(), e);
        }
    }

    public PlayerData loadPlayerData(UUID uuid, String playerName) {
        String query = "SELECT * FROM grave_keeper_stats WHERE uuid = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Map<MobFamily, Long> kills = new HashMap<>();
                    kills.put(MobFamily.UNDEAD, resultSet.getLong("undead_kills"));
                    kills.put(MobFamily.SHADOW, resultSet.getLong("shadow_kills"));
                    kills.put(MobFamily.FIRE, resultSet.getLong("fire_kills"));
                    kills.put(MobFamily.WATER, resultSet.getLong("water_kills"));
                    kills.put(MobFamily.WILD, resultSet.getLong("wild_kills"));
                    kills.put(MobFamily.POISON, resultSet.getLong("poison_kills"));

                    PlayerData data = new PlayerData(uuid, playerName);
                    data.setKills(kills);

                    String trophyData = resultSet.getString("trophy_item");
                    if (trophyData != null && !trophyData.isEmpty()) {
                        data.setSerializedTrophy(trophyData);
                    }

                    return data;
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load player data for " + uuid, e);
        }

        // Return new player data if none exists
        return new PlayerData(uuid, playerName);
    }

    public void recordBossDrop(UUID playerUuid, String bossName, String trophyType) {
        String query = "INSERT INTO grave_keeper_boss_drops (player_uuid, boss_name, trophy_type) VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, playerUuid.toString());
            statement.setString(2, bossName);
            statement.setString(3, trophyType);
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to record boss drop", e);
        }
    }

    public void closeConnection() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection pool closed.");
        }
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            connect();
        }
        return dataSource.getConnection();
    }
}