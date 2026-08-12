package com.finance.manager.repository;

import com.finance.manager.model.SavingsGoal;
import com.finance.manager.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SavingsGoalRepository {
    public SavingsGoal save(SavingsGoal goal) {
        if (goal.getId() == null) {
            String sql = "INSERT INTO savings_goals (name, description, target_amount, current_amount, target_date, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, goal.getName());
                stmt.setString(2, goal.getDescription());
                stmt.setBigDecimal(3, goal.getTargetAmount());
                stmt.setBigDecimal(4, goal.getCurrentAmount());
                stmt.setString(5, goal.getTargetDate() != null ? goal.getTargetDate().toString() : null);
                stmt.setString(6, goal.getStatus());
                stmt.setString(7, goal.getCreatedAt() != null ? goal.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(8, goal.getUpdatedAt() != null ? goal.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    goal.setId(rs.getLong(1));
                }
                return goal;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE savings_goals SET name=?, description=?, target_amount=?, current_amount=?, target_date=?, status=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, goal.getName());
                stmt.setString(2, goal.getDescription());
                stmt.setBigDecimal(3, goal.getTargetAmount());
                stmt.setBigDecimal(4, goal.getCurrentAmount());
                stmt.setString(5, goal.getTargetDate() != null ? goal.getTargetDate().toString() : null);
                stmt.setString(6, goal.getStatus());
                stmt.setString(7, goal.getUpdatedAt() != null ? goal.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(8, goal.getId());
                stmt.executeUpdate();
                return goal;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<SavingsGoal> findAll() {
        String sql = "SELECT * FROM savings_goals";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<SavingsGoal> goals = new ArrayList<>();
            while (rs.next()) {
                goals.add(mapRow(rs));
            }
            return goals;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SavingsGoal> findById(Long id) {
        String sql = "SELECT * FROM savings_goals WHERE id = ?";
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
        String sql = "DELETE FROM savings_goals WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private SavingsGoal mapRow(ResultSet rs) throws SQLException {
        SavingsGoal goal = new SavingsGoal();
        goal.setId(rs.getLong("id"));
        goal.setName(rs.getString("name"));
        goal.setDescription(rs.getString("description"));
        goal.setTargetAmount(rs.getBigDecimal("target_amount"));
        goal.setCurrentAmount(rs.getBigDecimal("current_amount"));
        String targetDate = rs.getString("target_date");
        if (targetDate != null) goal.setTargetDate(java.time.LocalDate.parse(targetDate));
        goal.setStatus(rs.getString("status"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) goal.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) goal.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return goal;
    }
}
