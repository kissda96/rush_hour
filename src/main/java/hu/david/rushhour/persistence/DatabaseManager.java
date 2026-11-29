package hu.david.rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DatabaseManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DEFAULT_URL = "jdbc:sqlite:rushhour.db";

    private final String jdbcUrl;

    public DatabaseManager() {
        this(DEFAULT_URL);
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    private void initDatabase() {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS players(
                        name TEXT PRIMARY KEY,
                        wins INTEGER DEFAULT 0
                    )
                    """);
        } catch (SQLException e) {
            LOGGER.error("Adatbazis inicializalasi hiba", e);
        }
    }

    public void addWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return;
        }
        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE players SET wins = wins + 1 WHERE name = ?")) {
                update.setString(1, playerName.trim());
                int rows = update.executeUpdate();
                if (rows == 0) {
                    try (PreparedStatement insert = connection.prepareStatement(
                            "INSERT INTO players(name, wins) VALUES(?, 1)")) {
                        insert.setString(1, playerName.trim());
                        insert.executeUpdate();
                    }
                }
            }
            LOGGER.info("Gyozelem rogzitve: {}", playerName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a gyozelem mentésekor: {}", playerName, e);
        }
    }

    public Map<String, Integer> getHighScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT name, wins FROM players ORDER BY wins DESC, name ASC")) {
            while (resultSet.next()) {
                scores.put(resultSet.getString("name"), resultSet.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a high score lekerdezesekor", e);
        }
        return scores;
    }
}