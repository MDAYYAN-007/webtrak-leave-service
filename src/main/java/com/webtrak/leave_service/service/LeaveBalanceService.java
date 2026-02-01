package com.webtrak.leave_service.service;

import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.entity.LeaveBalance;
import com.webtrak.leave_service.entity.LeaveTransaction;
import com.webtrak.leave_service.enums.BalanceType;
import com.webtrak.leave_service.enums.TransactionType;
import com.webtrak.leave_service.repository.LeaveBalanceRepository;
import com.webtrak.leave_service.repository.LeaveTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository balanceRepository;
    private final LeaveTransactionRepository transactionRepository;

    /**
     * GET OR CREATE BALANCE (used by controller)
     */
    @Transactional
    public LeaveBalance getOrCreateBalance(Long userId) {
        return balanceRepository.findByUserId(userId)
                .orElseGet(() -> balanceRepository.save(
                        LeaveBalance.builder()
                                .userId(userId)
                                .primaryLeave(BigDecimal.ZERO)
                                .secondaryLeave(BigDecimal.ZERO)
                                .carryForwardLeave(BigDecimal.ZERO)
                                .lastAccrualDate(LocalDate.now())
                                .build()
                ));
    }

    /**
     * VALIDATE BALANCE (allows till -3)
     */
    public void validateBalanceForLeave(
            Long userId,
            LocalDate from,
            LocalDate to,
            boolean halfDay
    ) {
        LeaveBalance balance = getOrCreateBalance(userId);

        long days = ChronoUnit.DAYS.between(from, to) + 1;
        BigDecimal required = halfDay
                ? BigDecimal.valueOf(0.5)
                : BigDecimal.valueOf(days);

        BigDecimal totalAvailable =
                balance.getPrimaryLeave()
                        .add(balance.getSecondaryLeave())
                        .add(balance.getCarryForwardLeave());

        if (totalAvailable.subtract(required)
                .compareTo(BigDecimal.valueOf(-3)) < 0) {
            throw new IllegalStateException("Insufficient leave balance");
        }
    }

    @Transactional
    public void deductLeaveBalance(Leave leave) {

        LeaveBalance balance = getOrCreateBalance(leave.getUserId());

        BigDecimal amount = BigDecimal.valueOf(
                leave.isHalfDay() ? 0.5 :
                        ChronoUnit.DAYS.between(
                                leave.getFromDate(),
                                leave.getToDate()
                        ) + 1
        );

        BigDecimal remaining = amount;

        // 1️⃣ Primary
        remaining = deductAllowNegative(balance, remaining, BalanceType.PRIMARY);

        // 2️⃣ Secondary
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            remaining = deductAllowNegative(balance, remaining, BalanceType.SECONDARY);
        }

        // 3️⃣ Carry forward
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            deductAllowNegative(balance, remaining, BalanceType.CARRY_FORWARD);
        }

        balanceRepository.save(balance);
    }

    private BigDecimal deduct(
            LeaveBalance balance,
            BigDecimal amount,
            BalanceType type
    ) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;

        BigDecimal available = switch (type) {
            case PRIMARY -> balance.getPrimaryLeave();
            case SECONDARY -> balance.getSecondaryLeave();
            case CARRY_FORWARD -> balance.getCarryForwardLeave();
        };

        BigDecimal used = available.min(amount);

        switch (type) {
            case PRIMARY -> balance.setPrimaryLeave(available.subtract(used));
            case SECONDARY -> balance.setSecondaryLeave(available.subtract(used));
            case CARRY_FORWARD -> balance.setCarryForwardLeave(available.subtract(used));
        }

        transactionRepository.save(
                LeaveTransaction.builder()
                        .userId(balance.getUserId())
                        .transactionType(TransactionType.DEBIT)
                        .balanceType(type)
                        .amount(used)
                        .reason("Leave approval")
                        .build()
        );

        return amount.subtract(used);
    }

    private BigDecimal deductAllowNegative(
            LeaveBalance balance,
            BigDecimal amount,
            BalanceType type
    ) {
        BigDecimal available = switch (type) {
            case PRIMARY -> balance.getPrimaryLeave();
            case SECONDARY -> balance.getSecondaryLeave();
            case CARRY_FORWARD -> balance.getCarryForwardLeave();
        };

        BigDecimal newValue = available.subtract(amount);

        // ❗ allow till -3 only
        if (newValue.compareTo(BigDecimal.valueOf(-3)) < 0) {
            throw new IllegalStateException("Leave balance overdraft limit exceeded");
        }

        switch (type) {
            case PRIMARY -> balance.setPrimaryLeave(newValue);
            case SECONDARY -> balance.setSecondaryLeave(newValue);
            case CARRY_FORWARD -> balance.setCarryForwardLeave(newValue);
        }

        transactionRepository.save(
                LeaveTransaction.builder()
                        .userId(balance.getUserId())
                        .transactionType(TransactionType.DEBIT)
                        .balanceType(type)
                        .amount(amount)
                        .reason("Leave approval")
                        .build()
        );

        return BigDecimal.ZERO;
    }

}
