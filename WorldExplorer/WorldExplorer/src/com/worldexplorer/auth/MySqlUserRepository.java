package com.worldexplorer.auth;

import com.worldexplorer.db.MySqlDatabase;

import java.sql.SQLException;
import java.util.Optional;

public final class MySqlUserRepository implements UserRepository {
    private final MySqlDatabase database;

    public MySqlUserRepository(MySqlDatabase database) {
        this.database = database;
    }

    @Override
    public Optional<String> findPasswordHash(String username) {
        try (var connection = database.open();
             var statement = connection.prepareStatement("SELECT password_hash FROM users WHERE username = ?")) {
            statement.setString(1, username);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(rows.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw MySqlDatabase.failure("Account lookup", e);
        }
    }

    @Override
    public boolean create(String username, String hash) {
        try (var connection = database.open();
             var statement = connection.prepareStatement("INSERT INTO users (username, password_hash) VALUES (?, ?)")) {
            statement.setString(1, username);
            statement.setString(2, hash);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return false;
            throw MySqlDatabase.failure("Registration", e);
        }
    }

    @Override
    public void save(String username, String hash) {
        if (!create(username, hash)) throw new IllegalStateException("Username already exists.");
    }

    @Override
    public boolean isEmpty() {
        try (var connection = database.open();
             var statement = connection.prepareStatement("SELECT 1 FROM users LIMIT 1");
             var rows = statement.executeQuery()) {
            return !rows.next();
        } catch (SQLException e) {
            throw MySqlDatabase.failure("Account lookup", e);
        }
    }
}
