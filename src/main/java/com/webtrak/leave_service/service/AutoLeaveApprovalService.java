package com.webtrak.leave_service.service;

import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.ApprovalSource;
import com.webtrak.leave_service.enums.LeaveStatus;
import com.webtrak.leave_service.event.LeaveEvent;
import com.webtrak.leave_service.producer.LeaveEventProducer;
import com.webtrak.leave_service.repository.LeaveRepository;
import com.webtrak.leave_service.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AutoLeaveApprovalService {

    private final LeaveRepository leaveRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final LeaveEventProducer leaveEventProducer;

    @Transactional
    public void autoApproveLeavesForToday() {

        LocalDate today = LocalDate.now();

        List<Leave> leaves =
                leaveRepository.findPendingLeavesStartingToday(today);

        for (Leave leave : leaves) {

            try {
                // Deduct balance
                leaveBalanceService.deductLeaveBalance(leave);

                leave.setStatus(LeaveStatus.APPROVED);
                leave.setApprovalSource(ApprovalSource.AUTO);

                leaveRepository.save(leave);

                LeaveEvent event = new LeaveEvent(
                        leave.getId(),
                        leave.getUserId(),
                        leave.getStatus(),
                        leave.getApprovalSource()
                );

                leaveEventProducer.publishLeaveEvent(event);

            } catch (Exception ex) {
                System.err.println(
                        "Auto approval failed for leaveId=" + leave.getId()
                );
            }
        }
    }
}
