package com.worldexplorer.engine;

import com.worldexplorer.db.MySqlDatabase;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MySqlScoreRepository implements ScoreRepository {
    private final MySqlDatabase database;

    public MySqlScoreRepository(MySqlDatabase database) {
        this.database = database;
    }

    @Override
    public void add(String player, int score) {
        addRound(UUID.randomUUID().toString(), player, "Unspecified", score, 0);
    }

    @Override
    public void addRound(String roundId, String player, String mode, int quizPoints, int bonusPoints) {
        String sql = """
                INSERT INTO game_scores (round_id, user_id, game_mode, quiz_points, bonus_points)
                SELECT ?, id, ?, ?, ? FROM users WHERE username = ?
                """;
        try (var connection = database.open(); var statement = connection.prepareStatement(sql)) {
            statement.setString(1, roundId);
            statement.setString(2, mode);
            statement.setInt(3, quizPoints);
            statement.setInt(4, bonusPoints);
            statement.setString(5, player);
            if (statement.executeUpdate() != 1) throw new IllegalStateException("The player account could not be found.");
        } catch (SQLException e) {
            // The round UUID is generated once per game and reused when a save is retried.
            if (e.getErrorCode() != 1062) throw MySqlDatabase.failure("Score save", e);
        }
    }

    @Override
    public List<ScoreEntry> top(int n) {
        return leaderboard(n, null);
    }

    @Override
    public List<ScoreEntry> leaderboard(int n, String player) {
        String sql = """
                WITH best AS (
                    SELECT user_id, MAX(total_points) AS points FROM game_scores GROUP BY user_id
                ), ranked AS (
                    SELECT u.username, best.points,
                           ROW_NUMBER() OVER (ORDER BY best.points DESC, u.username) AS place
                    FROM best JOIN users u ON u.id = best.user_id
                )
                SELECT username, points, place FROM ranked
                WHERE place <= ? OR username = ?
                ORDER BY place
                """;
        try (var connection = database.open(); var statement = connection.prepareStatement(sql)) {
            statement.setInt(1, n);
            statement.setString(2, player);
            try (var rows = statement.executeQuery()) {
                List<ScoreEntry> entries = new ArrayList<>();
                while (rows.next()) {
                    entries.add(new ScoreEntry(rows.getString(1), rows.getInt(2), rows.getInt(3)));
                }
                return entries;
            }
        } catch (SQLException e) {
            throw MySqlDatabase.failure("Leaderboard lookup", e);
        }
    }
}
