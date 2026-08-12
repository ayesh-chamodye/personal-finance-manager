package com.finance.manager.repository;

import com.finance.manager.model.Account;
import com.finance.manager.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountRepository {
    public Account save(Account account) {
        if (account.getId() == null) {
            String sql = "INSERT INTO accounts (name, type, currency, balance, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, account.getName());
                stmt.setString(2, account.getType());
                stmt.setString(3, account.getCurrency());
                stmt.setBigDecimal(4, account.getBalance());
                stmt.setString(5, account.getCreatedAt() != null ? account.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(6, account.getUpdatedAt() != null ? account.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    account.setId(rs.getLong(1));
                }
                return account;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE accounts SET name=?, type=?, currency=?, balance=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, account.getName());
                stmt.setString(2, account.getType());
                stmt.setString(3, account.getCurrency());
                stmt.setBigDecimal(4, account.getBalance());
                stmt.setString(5, account.getUpdatedAt() != null ? account.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(6, account.getId());
                stmt.executeUpdate();
                return account;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<Account> findAll() {
        String sql = "SELECT * FROM accounts";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Account> accounts = new ArrayList<>();
            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
            return accounts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Account> findById(Long id) {
        String sql = "SELECT * FROM accounts WHERE id = ?";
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
        String sql = "DELETE FROM accounts WHERE id = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setId(rs.getLong("id"));
        account.setName(rs.getString("name"));
        account.setType(rs.getString("type"));
        account.setCurrency(rs.getString("currency"));
        account.setBalance(rs.getBigDecimal("balance"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) account.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) account.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return account;
    }
}
