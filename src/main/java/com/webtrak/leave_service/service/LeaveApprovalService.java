package com.webtrak.leave_service.service;

import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.ApprovalSource;
import com.webtrak.leave_service.enums.LeaveStatus;
import com.webtrak.leave_service.repository.LeaveRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeaveApprovalService {

    private final LeaveRepository leaveRepository;
    private final LeaveBalanceService leaveBalanceService;

    /**
     * VIEW ALL PENDING LEAVES
     */
    @Transactional(readOnly = true)
    public Page<Leave> getPendingLeaves(Pageable pageable) {
        return leaveRepository.findByStatus(LeaveStatus.PENDING, pageable);
    }

    /**
     * APPROVE LEAVE
     */
    @Transactional
    public Leave approveLeave(Long approverId, Long leaveId, ApprovalSource source) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave not found"));

        if (leave.getUserId().equals(approverId)) {
            throw new IllegalStateException("Self approval is not allowed");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Leave already processed");
        }

        // Deduct balance
        leaveBalanceService.deductLeaveBalance(leave);

        leave.setStatus(LeaveStatus.APPROVED);
        leave.setApprovalSource(source);

        return leaveRepository.save(leave);
    }

    /**
     * REJECT LEAVE
     */
    @Transactional
    public Leave rejectLeave(Long approverId, Long leaveId, String reason) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave not found"));

        if (leave.getUserId().equals(approverId)) {
            throw new IllegalStateException("Self rejection is not allowed");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Leave already processed");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        leave.setReason(reason);

        return leaveRepository.save(leave);
    }
}
