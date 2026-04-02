package com.zorvyn.assessment.repository;

import com.zorvyn.assessment.entity.FinancialRecord;
import com.zorvyn.assessment.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    // ==================== Single Record Queries ====================

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    Optional<FinancialRecord> findByIdAndUserIdAndDeletedFalse(Long id, Long userId);

    // ==================== Filtered List Queries ====================

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.deleted = false " +
            "AND (:userId IS NULL OR fr.user.id = :userId) " +
            "AND (:type IS NULL OR fr.type = :type) " +
            "AND (:category IS NULL OR fr.category = :category) " +
            "AND (:startDate IS NULL OR fr.date >= :startDate) " +
            "AND (:endDate IS NULL OR fr.date <= :endDate)")
    Page<FinancialRecord> findAllWithFilters(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    // ==================== Dashboard Aggregation Queries ====================

    @Query("SELECT COALESCE(SUM(fr.amount), 0) FROM FinancialRecord fr " +
            "WHERE fr.deleted = false AND fr.type = :type " +
            "AND (:userId IS NULL OR fr.user.id = :userId)")
    BigDecimal sumByType(@Param("type") TransactionType type,
                         @Param("userId") Long userId);

    @Query("SELECT fr.category, COALESCE(SUM(fr.amount), 0) FROM FinancialRecord fr " +
            "WHERE fr.deleted = false " +
            "AND (:userId IS NULL OR fr.user.id = :userId) " +
            "GROUP BY fr.category ORDER BY SUM(fr.amount) DESC")
    List<Object[]> sumGroupByCategory(@Param("userId") Long userId);

    @Query("SELECT YEAR(fr.date), MONTH(fr.date), fr.type, COALESCE(SUM(fr.amount), 0) " +
            "FROM FinancialRecord fr WHERE fr.deleted = false " +
            "AND (:userId IS NULL OR fr.user.id = :userId) " +
            "GROUP BY YEAR(fr.date), MONTH(fr.date), fr.type " +
            "ORDER BY YEAR(fr.date), MONTH(fr.date)")
    List<Object[]> sumGroupByMonth(@Param("userId") Long userId);

    // ==================== Recent Transactions ====================

    @Query("SELECT fr FROM FinancialRecord fr WHERE fr.deleted = false " +
            "AND (:userId IS NULL OR fr.user.id = :userId) " +
            "ORDER BY fr.date DESC, fr.createdAt DESC")
    List<FinancialRecord> findRecentTransactions(@Param("userId") Long userId, Pageable pageable);
}
