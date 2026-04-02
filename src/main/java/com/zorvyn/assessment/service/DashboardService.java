package com.zorvyn.assessment.service;

import com.zorvyn.assessment.dto.*;
import com.zorvyn.assessment.entity.FinancialRecord;
import com.zorvyn.assessment.entity.User;
import com.zorvyn.assessment.enums.TransactionType;
import com.zorvyn.assessment.exception.UnauthorizedException;
import com.zorvyn.assessment.repository.FinancialRecordRepository;
import com.zorvyn.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository financialRecordRepository;
    private final UserRepository userRepository;

    public DashboardSummary getSummary() {
        Long userId = getOwnershipScopedUserId();

        BigDecimal totalIncome = financialRecordRepository.sumByType(TransactionType.INCOME, userId);
        BigDecimal totalExpenses = financialRecordRepository.sumByType(TransactionType.EXPENSE, userId);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        return DashboardSummary.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .build();
    }

    public List<CategoryTotal> getCategoryTotals() {
        Long userId = getOwnershipScopedUserId();

        List<Object[]> results = financialRecordRepository.sumGroupByCategory(userId);

        return results.stream()
                .map(row -> CategoryTotal.builder()
                        .category((String) row[0])
                        .total((BigDecimal) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    public List<MonthlyTrend> getMonthlyTrends() {
        Long userId = getOwnershipScopedUserId();

        List<Object[]> results = financialRecordRepository.sumGroupByMonth(userId);

        // Group by year-month, then merge INCOME and EXPENSE
        Map<String, MonthlyTrend> trendMap = new LinkedHashMap<>();

        for (Object[] row : results) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type = TransactionType.valueOf((String) row[2]);
            BigDecimal amount = (BigDecimal) row[3];

            String key = year + "-" + month;
            MonthlyTrend trend = trendMap.computeIfAbsent(key, k ->
                    MonthlyTrend.builder()
                            .year(year)
                            .month(month)
                            .totalIncome(BigDecimal.ZERO)
                            .totalExpenses(BigDecimal.ZERO)
                            .netBalance(BigDecimal.ZERO)
                            .build()
            );

            if (type == TransactionType.INCOME) {
                trend.setTotalIncome(amount);
            } else {
                trend.setTotalExpenses(amount);
            }
            trend.setNetBalance(trend.getTotalIncome().subtract(trend.getTotalExpenses()));
        }

        return new ArrayList<>(trendMap.values());
    }

    public List<FinancialRecordResponse> getRecentTransactions(int count) {
        Long userId = getOwnershipScopedUserId();

        List<FinancialRecord> records = financialRecordRepository
                .findRecentTransactions(userId, PageRequest.of(0, count));

        return records.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==================== Helper Methods ====================

    private Long getOwnershipScopedUserId() {
        if (isAdmin()) {
            return null; // ADMIN sees all data
        }
        return getCurrentUser().getId();
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Current user not found"));
    }

    private FinancialRecordResponse mapToResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType().name())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .userId(record.getUser().getId())
                .username(record.getUser().getUsername())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
