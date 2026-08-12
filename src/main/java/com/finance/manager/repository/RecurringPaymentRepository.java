package com.finance.manager.repository;

import com.finance.manager.model.RecurringPayment;
import com.finance.manager.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecurringPaymentRepository {
    public List<RecurringPayment> findByStatusAndNextDueDateLessThanEqual(String status, java.time.LocalDate date) {
        String sql = "SELECT * FROM recurring_payments WHERE status = ? AND next_due_date <= ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, date != null ? date.toString() : null);
            ResultSet rs = stmt.executeQuery();
            List<RecurringPayment> payments = new ArrayList<>();
            while (rs.next()) {
                payments.add(mapRow(rs));
            }
            return payments;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public RecurringPayment save(RecurringPayment payment) {
        if (payment.getId() == null) {
            String sql = "INSERT INTO recurring_payments (name, description, amount, frequency, start_date, end_date, next_due_date, type, status, category_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, payment.getName());
                stmt.setString(2, payment.getDescription());
                stmt.setBigDecimal(3, payment.getAmount());
                stmt.setString(4, payment.getFrequency());
                stmt.setString(5, payment.getStartDate() != null ? payment.getStartDate().toString() : null);
                stmt.setString(6, payment.getEndDate() != null ? payment.getEndDate().toString() : null);
                stmt.setString(7, payment.getNextDueDate() != null ? payment.getNextDueDate().toString() : null);
                stmt.setString(8, payment.getType());
                stmt.setString(9, payment.getStatus());
                stmt.setLong(10, payment.getCategory() != null && payment.getCategory().getId() != null ? payment.getCategory().getId() : 0);
                stmt.setString(11, payment.getCreatedAt() != null ? payment.getCreatedAt().toString() : LocalDateTime.now().toString());
                stmt.setString(12, payment.getUpdatedAt() != null ? payment.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    payment.setId(rs.getLong(1));
                }
                return payment;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } else {
            String sql = "UPDATE recurring_payments SET name=?, description=?, amount=?, frequency=?, start_date=?, end_date=?, next_due_date=?, type=?, status=?, category_id=?, updated_at=? WHERE id=?";
            try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
                stmt.setString(1, payment.getName());
                stmt.setString(2, payment.getDescription());
                stmt.setBigDecimal(3, payment.getAmount());
                stmt.setString(4, payment.getFrequency());
                stmt.setString(5, payment.getStartDate() != null ? payment.getStartDate().toString() : null);
                stmt.setString(6, payment.getEndDate() != null ? payment.getEndDate().toString() : null);
                stmt.setString(7, payment.getNextDueDate() != null ? payment.getNextDueDate().toString() : null);
                stmt.setString(8, payment.getType());
                stmt.setString(9, payment.getStatus());
                stmt.setLong(10, payment.getCategory() != null && payment.getCategory().getId() != null ? payment.getCategory().getId() : 0);
                stmt.setString(11, payment.getUpdatedAt() != null ? payment.getUpdatedAt().toString() : LocalDateTime.now().toString());
                stmt.setLong(12, payment.getId());
                stmt.executeUpdate();
                return payment;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public List<RecurringPayment> findAll() {
        String sql = "SELECT * FROM recurring_payments";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<RecurringPayment> payments = new ArrayList<>();
            while (rs.next()) {
                payments.add(mapRow(rs));
            }
            return payments;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<RecurringPayment> findById(Long id) {
        String sql = "SELECT * FROM recurring_payments WHERE id = ?";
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

    private RecurringPayment mapRow(ResultSet rs) throws SQLException {
        RecurringPayment payment = new RecurringPayment();
        payment.setId(rs.getLong("id"));
        payment.setName(rs.getString("name"));
        payment.setDescription(rs.getString("description"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setFrequency(rs.getString("frequency"));
        String startDate = rs.getString("start_date");
        if (startDate != null) payment.setStartDate(java.time.LocalDate.parse(startDate));
        String endDate = rs.getString("end_date");
        if (endDate != null) payment.setEndDate(java.time.LocalDate.parse(endDate));
        String nextDueDate = rs.getString("next_due_date");
        if (nextDueDate != null) payment.setNextDueDate(java.time.LocalDate.parse(nextDueDate));
        payment.setType(rs.getString("type"));
        payment.setStatus(rs.getString("status"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) payment.setCreatedAt(LocalDateTime.parse(createdAt));
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) payment.setUpdatedAt(LocalDateTime.parse(updatedAt));
        return payment;
    }
}
