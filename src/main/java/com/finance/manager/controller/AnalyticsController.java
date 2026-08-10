package com.finance.manager.controller;

import com.finance.manager.dto.AnalyticsResponse;
import com.finance.manager.model.RecurringPayment;
import com.finance.manager.model.SavingsGoal;
import com.finance.manager.service.AnalyticsService;
import com.finance.manager.service.RecurringPaymentService;
import com.finance.manager.service.SavingsGoalService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    private final SavingsGoalService savingsGoalService;
    private final RecurringPaymentService recurringPaymentService;

    public AnalyticsController(AnalyticsService analyticsService, SavingsGoalService savingsGoalService, RecurringPaymentService recurringPaymentService) {
        this.analyticsService = analyticsService;
        this.savingsGoalService = savingsGoalService;
        this.recurringPaymentService = recurringPaymentService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getAnalytics(startDate, endDate));
    }
}
