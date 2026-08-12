package com.finance.manager.repository;

import com.finance.manager.model.User;
import com.finance.manager.util.Database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserRepository {
    public User save(User user) {
        if (user.getId() == null) {
            String sql = "INSERT INTO users (username, password, email, default_currency, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPassword());
                stmt.setString(3, user.getEmail());
                stmt.setString(4, user.getDefaultCurrency());
                stmt.setString(5, user.getCreatedAt() != null ? user.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(6, user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
                return user;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE users SET username=?, password=?, email=?, default_currency=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPassword());
                stmt.setString(3, user.getEmail());
                stmt.setString(4, user.getDefaultCurrency());
                stmt.setString(5, user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(6, user.getId());
                stmt.executeUpdate();
                return user;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setDefaultCurrency(rs.getString("default_currency"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) user.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) user.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return user;
    }
}
