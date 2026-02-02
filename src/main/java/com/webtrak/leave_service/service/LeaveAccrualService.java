package com.webtrak.leave_service.service;

import com.webtrak.leave_service.client.UserClient;
import com.webtrak.leave_service.entity.LeaveBalance;
import com.webtrak.leave_service.repository.LeaveBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveAccrualService {

    private final LeaveBalanceRepository balanceRepository;
    private final UserClient userClient;

    @Transactional
    public void processMonthlyAccrual() {

        List<LeaveBalance> balances = balanceRepository.findAll();
        Month currentMonth = LocalDate.now().getMonth();

        for (LeaveBalance balance : balances) {

            Long userId = balance.getUserId();
            String employmentType = userClient.getEmploymentType(userId);

            if (!"EMPLOYEE".equals(employmentType)) {
                continue;
            }

            if (currentMonth == Month.JANUARY) {
                handleCarryForward(balance);
            }

            if (currentMonth.getValue() <= 7) {
                balance.setPrimaryLeave(
                        balance.getPrimaryLeave().add(BigDecimal.valueOf(1.5))
                );
            } else {
                balance.setSecondaryLeave(
                        balance.getSecondaryLeave().add(BigDecimal.valueOf(1.5))
                );
            }

            balance.setLastAccrualDate(LocalDate.now());
            balanceRepository.save(balance);
        }
    }

    private void handleCarryForward(LeaveBalance balance) {

        BigDecimal carryForward =
                balance.getPrimaryLeave().max(BigDecimal.ZERO);

        balance.setCarryForwardLeave(carryForward);
        balance.setPrimaryLeave(BigDecimal.ZERO);
        balance.setSecondaryLeave(BigDecimal.ZERO);
    }
}
