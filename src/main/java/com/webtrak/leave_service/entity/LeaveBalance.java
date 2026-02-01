package com.webtrak.leave_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "leave_balances",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "primary_leave", nullable = false)
    private BigDecimal primaryLeave;

    @Column(name = "secondary_leave", nullable = false)
    private BigDecimal secondaryLeave;

    @Column(name = "carry_forward_leave", nullable = false)
    private BigDecimal carryForwardLeave;

    @Column(name = "last_accrual_date")
    private LocalDate lastAccrualDate;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
