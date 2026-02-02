package com.webtrak.leave_service.cron;

import com.webtrak.leave_service.service.AutoLeaveApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AutoLeaveApprovalJob {

    private final AutoLeaveApprovalService approvalService;

//    @Scheduled(fixedDelay = 60000)
//    public void testAutoApprovalCron() {
//        System.out.println("Auto approval cron triggered");
//        approvalService.autoApproveLeavesForToday();
//    }

    @Scheduled(cron = "0 0 0 1 * *")
    @Transactional
    public void runMonthlyLeaveAccrual() {
        System.out.println("Monthly Leave Accrual started at " + LocalDateTime.now());
        approvalService.autoApproveLeavesForToday();
        System.out.println("Monthly Leave Accrual completed at " + LocalDateTime.now());
    }
}

