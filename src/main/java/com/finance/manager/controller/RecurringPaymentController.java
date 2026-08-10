package com.finance.manager.controller;

import com.finance.manager.model.RecurringPayment;
import com.finance.manager.service.RecurringPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-payments")
@CrossOrigin(origins = "*")
public class RecurringPaymentController {
    private final RecurringPaymentService recurringPaymentService;

    public RecurringPaymentController(RecurringPaymentService recurringPaymentService) {
        this.recurringPaymentService = recurringPaymentService;
    }

    @GetMapping
    public ResponseEntity<List<RecurringPayment>> getAllPayments() {
        return ResponseEntity.ok(recurringPaymentService.getAllPayments());
    }

    @PostMapping
    public ResponseEntity<RecurringPayment> createPayment(@RequestBody RecurringPayment payment) {
        return ResponseEntity.ok(recurringPaymentService.createPayment(payment));
    }
}
