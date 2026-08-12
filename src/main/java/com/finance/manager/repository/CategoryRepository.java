package com.finance.manager.repository;

import com.finance.manager.model.Category;
import com.finance.manager.util.Database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryRepository {
    public Category save(Category category) {
        if (category.getId() == null) {
            String sql = "INSERT INTO categories (name, type, description, color, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, category.getName());
                stmt.setString(2, category.getType());
                stmt.setString(3, category.getDescription());
                stmt.setString(4, category.getColor());
                stmt.setString(5, category.getCreatedAt() != null ? category.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(6, category.getUpdatedAt() != null ? category.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    category.setId(rs.getLong(1));
                }
                return category;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE categories SET name=?, type=?, description=?, color=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, category.getName());
                stmt.setString(2, category.getType());
                stmt.setString(3, category.getDescription());
                stmt.setString(4, category.getColor());
                stmt.setString(5, category.getUpdatedAt() != null ? category.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(6, category.getId());
                stmt.executeUpdate();
                return category;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<Category> findAll() {
        String sql = "SELECT * FROM categories";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Category> categories = new ArrayList<>();
            while (rs.next()) {
                categories.add(mapRow(rs));
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Category> findById(Long id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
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

    public void deleteById(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        category.setType(rs.getString("type"));
        category.setDescription(rs.getString("description"));
        category.setColor(rs.getString("color"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) category.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) category.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return category;
    }
}
