package com.millionaire.dao;

import com.millionaire.model.Player;
import com.millionaire.database.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Player
 * Demonstrates: Separation of concerns, SOLID principles
 */
public class PlayerDAO {
    private static final Logger LOGGER = Logger.getLogger(PlayerDAO.class.getName());
    private final DatabaseManager dbManager;

    public PlayerDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Save a player's game result
     * @param player Player to save
     * @return The ID of the saved player, or -1 if failed
     */
    public int savePlayer(Player player) {
        String insertSQL = """
            INSERT INTO players (name, score, date_played, questions_answered)
            VALUES (?, ?, ?, ?)
            """;

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                insertSQL, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, player.getName());
            pstmt.setInt(2, player.getScore());
            pstmt.setTimestamp(3, Timestamp.valueOf(player.getDatePlayed()));
            pstmt.setInt(4, player.getQuestionsAnswered());

            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        LOGGER.info("Player saved with ID: " + id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving player", e);
        }

        return -1;
    }

    /**
     * Get all players ordered by score (high scores)
     * @return List of players
     */
    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        String query = "SELECT * FROM players ORDER BY score DESC, date_played DESC";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                players.add(mapResultSetToPlayer(rs));
            }
            LOGGER.info("Retrieved " + players.size() + " players");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all players", e);
        }

        return players;
    }

    /**
     * Get top N players (high scores)
     * @param limit Number of players to retrieve
     * @return List of top players
     */
    public List<Player> getTopPlayers(int limit) {
        List<Player> players = new ArrayList<>();
        String query = "SELECT * FROM players ORDER BY score DESC, date_played DESC FETCH FIRST ? ROWS ONLY";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    players.add(mapResultSetToPlayer(rs));
                }
            }
            LOGGER.info("Retrieved top " + limit + " players");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving top players", e);
        }

        return players;
    }

    /**
     * Get player by ID
     * @param id Player ID
     * @return Player object or null if not found
     */
    public Player getPlayerById(int id) {
        String query = "SELECT * FROM players WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPlayer(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving player by ID", e);
        }

        return null;
    }

    /**
     * Get the highest score ever achieved
     * @return Highest score
     */
    public int getHighestScore() {
        String query = "SELECT MAX(score) FROM players";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting highest score", e);
        }

        return 0;
    }

    /**
     * Map ResultSet to Player object
     * @param rs ResultSet
     * @return Player object
     */
    private Player mapResultSetToPlayer(ResultSet rs) throws SQLException {
        Player player = new Player();
        player.setId(rs.getInt("id"));
        player.setName(rs.getString("name"));
        player.setScore(rs.getInt("score"));
        player.setDatePlayed(rs.getTimestamp("date_played").toLocalDateTime());
        player.setQuestionsAnswered(rs.getInt("questions_answered"));
        return player;
    }
}
