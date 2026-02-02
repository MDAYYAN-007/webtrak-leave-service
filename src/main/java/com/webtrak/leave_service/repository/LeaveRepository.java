package com.webtrak.leave_service.repository;

import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    Page<Leave> findByUserId(Long userId, Pageable pageable);

    Page<Leave> findByStatus(LeaveStatus status, Pageable pageable);

    @Query("""
        SELECT l FROM Leave l
        WHERE l.userId = :userId
          AND l.status IN ('PENDING', 'APPROVED')
          AND l.fromDate <= :toDate
          AND l.toDate >= :fromDate
    """)
    List<Leave> findOverlappingLeaves(
            Long userId,
            LocalDate fromDate,
            LocalDate toDate
    );

    Optional<Leave> findByUserIdAndFromDateAndToDateAndStatusIn(
            Long userId,
            LocalDate fromDate,
            LocalDate toDate,
            List<LeaveStatus> statuses
    );

    @Query("""
        SELECT l FROM Leave l
        WHERE l.status = :status
          AND l.fromDate = :today
          AND l.leaveType IN ('LEAVE', 'WFH')
    """)
    List<Leave> findPendingLeavesStartingToday(
            LocalDate today,
            LeaveStatus status
    );
}
