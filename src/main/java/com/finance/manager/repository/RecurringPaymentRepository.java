package com.finance.manager.repository;

import com.finance.manager.model.RecurringPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RecurringPaymentRepository extends JpaRepository<RecurringPayment, Long> {
    List<RecurringPayment> findByStatusAndNextDueDateLessThanEqual(String status, LocalDate date);
}
