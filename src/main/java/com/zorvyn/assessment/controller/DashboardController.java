package com.zorvyn.assessment.controller;

import com.zorvyn.assessment.dto.*;
import com.zorvyn.assessment.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummary>> getSummary() {
        DashboardSummary summary = dashboardService.getSummary();
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/category-totals")
    public ResponseEntity<ApiResponse<List<CategoryTotal>>> getCategoryTotals() {
        List<CategoryTotal> totals = dashboardService.getCategoryTotals();
        return ResponseEntity.ok(ApiResponse.success(totals));
    }

    @GetMapping("/monthly-trends")
    public ResponseEntity<ApiResponse<List<MonthlyTrend>>> getMonthlyTrends() {
        List<MonthlyTrend> trends = dashboardService.getMonthlyTrends();
        return ResponseEntity.ok(ApiResponse.success(trends));
    }

    @GetMapping("/recent-transactions")
    public ResponseEntity<ApiResponse<List<FinancialRecordResponse>>> getRecentTransactions(
            @RequestParam(defaultValue = "10") int count) {
        List<FinancialRecordResponse> transactions = dashboardService.getRecentTransactions(count);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
