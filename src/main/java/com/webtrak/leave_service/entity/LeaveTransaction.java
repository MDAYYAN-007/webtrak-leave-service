package com.webtrak.leave_service.entity;

import com.webtrak.leave_service.enums.BalanceType;
import com.webtrak.leave_service.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "leave_transactions",
        indexes = {
                @Index(name = "idx_txn_user", columnList = "user_id"),
                @Index(name = "idx_txn_leave", columnList = "leave_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "leave_id")
    private Long leaveId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "balance_type", nullable = false)
    private BalanceType balanceType;

    @Column(length = 200)
    private String reason;

    @CreationTimestamp
    private LocalDateTime createdAt;
}