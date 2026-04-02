package com.zorvyn.assessment.service;

import com.zorvyn.assessment.dto.FinancialRecordRequest;
import com.zorvyn.assessment.dto.FinancialRecordResponse;
import com.zorvyn.assessment.entity.FinancialRecord;
import com.zorvyn.assessment.entity.User;
import com.zorvyn.assessment.enums.RoleName;
import com.zorvyn.assessment.enums.TransactionType;
import com.zorvyn.assessment.exception.BadRequestException;
import com.zorvyn.assessment.exception.ResourceNotFoundException;
import com.zorvyn.assessment.exception.UnauthorizedException;
import com.zorvyn.assessment.repository.FinancialRecordRepository;
import com.zorvyn.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository financialRecordRepository;
    private final UserRepository userRepository;

    @Transactional
    public FinancialRecordResponse createRecord(FinancialRecordRequest request) {
        User currentUser = getCurrentUser();
        TransactionType type = parseTransactionType(request.getType());

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(type)
                .category(request.getCategory().trim())
                .date(request.getDate())
                .description(request.getDescription())
                .user(currentUser)
                .deleted(false)
                .build();

        financialRecordRepository.save(record);
        return mapToResponse(record);
    }

    public Page<FinancialRecordResponse> getAllRecords(String type, String category,
                                                       LocalDate startDate, LocalDate endDate,
                                                       Pageable pageable) {
        Long userId = getOwnershipScopedUserId();
        TransactionType transactionType = null;

        if (type != null && !type.isBlank()) {
            transactionType = parseTransactionType(type);
        }

        String categoryFilter = (category != null && !category.isBlank()) ? category.trim() : null;

        return financialRecordRepository.findAllWithFilters(
                userId, transactionType, categoryFilter, startDate, endDate, pageable
        ).map(this::mapToResponse);
    }

    public FinancialRecordResponse getRecordById(Long id) {
        FinancialRecord record;

        if (isAdmin()) {
            record = financialRecordRepository.findByIdAndDeletedFalse(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));
        } else {
            User currentUser = getCurrentUser();
            record = financialRecordRepository.findByIdAndUserIdAndDeletedFalse(id, currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));
        }

        return mapToResponse(record);
    }

    @Transactional
    public FinancialRecordResponse updateRecord(Long id, FinancialRecordRequest request) {
        FinancialRecord record = financialRecordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));

        TransactionType type = parseTransactionType(request.getType());

        record.setAmount(request.getAmount());
        record.setType(type);
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        financialRecordRepository.save(record);
        return mapToResponse(record);
    }

    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord record = financialRecordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));

        // Soft delete
        record.setDeleted(true);
        financialRecordRepository.save(record);
    }

    // ==================== Helper Methods ====================

    /**
     * Returns null for ADMIN (no ownership scoping), or the current user's ID
     * for ANALYST/VIEWER (ownership-scoped queries).
     */
    private Long getOwnershipScopedUserId() {
        if (isAdmin()) {
            return null; // ADMIN sees all records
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

    private TransactionType parseTransactionType(String type) {
        try {
            return TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid transaction type: '" + type +
                    "'. Allowed values: INCOME, EXPENSE");
        }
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
