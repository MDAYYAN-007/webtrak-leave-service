package com.webtrak.leave_service.cron;

import com.webtrak.leave_service.service.LeaveAccrualService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class LeaveAccrualJob {

    private final LeaveAccrualService accrualService;

    @Scheduled(cron = "0 0 0 1 * *")
    public void runMonthlyLeaveAccrual() {
        System.out.println(
                "Monthly Leave Accrual started at " + LocalDateTime.now()
        );

        accrualService.processMonthlyAccrual();

        System.out.println(
                "Monthly Leave Accrual completed at " + LocalDateTime.now()
        );
    }
}
