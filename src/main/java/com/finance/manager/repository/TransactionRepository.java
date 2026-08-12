package com.finance.manager.repository;

import com.finance.manager.model.Transaction;
import com.finance.manager.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionRepository {
    public List<Transaction> findByAccountId(Long accountId) {
        String sql = "SELECT * FROM transactions WHERE account_id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, accountId);
            ResultSet rs = stmt.executeQuery();
            List<Transaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transaction> findByCategoryId(Long categoryId) {
        String sql = "SELECT * FROM transactions WHERE category_id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            List<Transaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transaction> findByDateBetween(java.time.LocalDate start, java.time.LocalDate end) {
        String sql = "SELECT * FROM transactions WHERE date >= ? AND date <= ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, start != null ? start.toString() : null);
            stmt.setString(2, end != null ? end.toString() : null);
            ResultSet rs = stmt.executeQuery();
            List<Transaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transaction> findByType(String type) {
        String sql = "SELECT * FROM transactions WHERE type = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            List<Transaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            String sql = "INSERT INTO transactions (description, amount, type, date, notes, status, account_id, category_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, transaction.getDescription());
                stmt.setBigDecimal(2, transaction.getAmount());
                stmt.setString(3, transaction.getType());
                stmt.setString(4, transaction.getDate() != null ? transaction.getDate().toString() : java.time.LocalDate.now().toString());
                stmt.setString(5, transaction.getNotes());
                stmt.setString(6, transaction.getStatus());
                stmt.setLong(7, transaction.getAccount() != null && transaction.getAccount().getId() != null ? transaction.getAccount().getId() : 0);
                if (transaction.getCategory() != null && transaction.getCategory().getId() != null) {
                    stmt.setLong(8, transaction.getCategory().getId());
                } else {
                    stmt.setNull(8, Types.INTEGER);
                }
                stmt.setString(9, transaction.getCreatedAt() != null ? transaction.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(10, transaction.getUpdatedAt() != null ? transaction.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    transaction.setId(rs.getLong(1));
                }
                return transaction;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE transactions SET description=?, amount=?, type=?, date=?, notes=?, status=?, account_id=?, category_id=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, transaction.getDescription());
                stmt.setBigDecimal(2, transaction.getAmount());
                stmt.setString(3, transaction.getType());
                stmt.setString(4, transaction.getDate() != null ? transaction.getDate().toString() : null);
                stmt.setString(5, transaction.getNotes());
                stmt.setString(6, transaction.getStatus());
                stmt.setLong(7, transaction.getAccount() != null && transaction.getAccount().getId() != null ? transaction.getAccount().getId() : 0);
                if (transaction.getCategory() != null && transaction.getCategory().getId() != null) {
                    stmt.setLong(8, transaction.getCategory().getId());
                } else {
                    stmt.setNull(8, Types.INTEGER);
                }
                stmt.setString(9, transaction.getUpdatedAt() != null ? transaction.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(10, transaction.getId());
                stmt.executeUpdate();
                return transaction;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<Transaction> findAll() {
        String sql = "SELECT * FROM transactions";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Transaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Transaction> findById(Long id) {
        String sql = "SELECT * FROM transactions WHERE id = ?";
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
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getLong("id"));
        transaction.setDescription(rs.getString("description"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setType(rs.getString("type"));
        String date = rs.getString("date");
        if (date != null) transaction.setDate(java.time.LocalDate.parse(date));
        transaction.setNotes(rs.getString("notes"));
        transaction.setStatus(rs.getString("status"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) transaction.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) transaction.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return transaction;
    }
}
