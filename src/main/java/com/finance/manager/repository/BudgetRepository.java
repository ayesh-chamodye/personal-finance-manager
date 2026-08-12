package com.finance.manager.repository;

import com.finance.manager.model.Budget;
import com.finance.manager.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BudgetRepository {
    public Budget save(Budget budget) {
        if (budget.getId() == null) {
            String sql = "INSERT INTO budgets (name, amount, start_date, end_date, period, spent, description, status, category_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, budget.getName());
                stmt.setBigDecimal(2, budget.getAmount());
                stmt.setString(3, budget.getStartDate() != null ? budget.getStartDate().toString() : null);
                stmt.setString(4, budget.getEndDate() != null ? budget.getEndDate().toString() : null);
                stmt.setString(5, budget.getPeriod());
                stmt.setBigDecimal(6, budget.getSpent());
                stmt.setString(7, budget.getDescription());
                stmt.setString(8, budget.getStatus());
                stmt.setLong(9, budget.getCategory() != null && budget.getCategory().getId() != null ? budget.getCategory().getId() : 0);
                stmt.setString(10, budget.getCreatedAt() != null ? budget.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(11, budget.getUpdatedAt() != null ? budget.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    budget.setId(rs.getLong(1));
                }
                return budget;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE budgets SET name=?, amount=?, start_date=?, end_date=?, period=?, spent=?, description=?, status=?, category_id=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, budget.getName());
                stmt.setBigDecimal(2, budget.getAmount());
                stmt.setString(3, budget.getStartDate() != null ? budget.getStartDate().toString() : null);
                stmt.setString(4, budget.getEndDate() != null ? budget.getEndDate().toString() : null);
                stmt.setString(5, budget.getPeriod());
                stmt.setBigDecimal(6, budget.getSpent());
                stmt.setString(7, budget.getDescription());
                stmt.setString(8, budget.getStatus());
                stmt.setLong(9, budget.getCategory() != null && budget.getCategory().getId() != null ? budget.getCategory().getId() : 0);
                stmt.setString(10, budget.getUpdatedAt() != null ? budget.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(11, budget.getId());
                stmt.executeUpdate();
                return budget;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<Budget> findAll() {
        String sql = "SELECT * FROM budgets";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Budget> budgets = new ArrayList<>();
            while (rs.next()) {
                budgets.add(mapRow(rs));
            }
            return budgets;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Budget> findById(Long id) {
        String sql = "SELECT * FROM budgets WHERE id = ?";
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
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Budget mapRow(ResultSet rs) throws SQLException {
        Budget budget = new Budget();
        budget.setId(rs.getLong("id"));
        budget.setName(rs.getString("name"));
        budget.setAmount(rs.getBigDecimal("amount"));
        String startDate = rs.getString("start_date");
        if (startDate != null) budget.setStartDate(java.time.LocalDate.parse(startDate));
        String endDate = rs.getString("end_date");
        if (endDate != null) budget.setEndDate(java.time.LocalDate.parse(endDate));
        budget.setPeriod(rs.getString("period"));
        budget.setSpent(rs.getBigDecimal("spent"));
        budget.setDescription(rs.getString("description"));
        budget.setStatus(rs.getString("status"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) budget.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) budget.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return budget;
    }
}
