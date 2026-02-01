package com.webtrak.leave_service.repository;

import com.webtrak.leave_service.entity.LeaveTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveTransactionRepository
        extends JpaRepository<LeaveTransaction, Long> {

    List<LeaveTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);
}
