package com.webtrak.leave_service.service;

import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.ApprovalSource;
import com.webtrak.leave_service.enums.LeaveStatus;
import com.webtrak.leave_service.event.LeaveEvent;
import com.webtrak.leave_service.producer.LeaveEventProducer;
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
    private final LeaveEventProducer leaveEventProducer;


    @Transactional(readOnly = true)
    public Page<Leave> getPendingLeaves(Pageable pageable) {
        return leaveRepository.findByStatus(LeaveStatus.PENDING, pageable);
    }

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

        leaveBalanceService.deductLeaveBalance(leave);

        leave.setStatus(LeaveStatus.APPROVED);

        ApprovalSource finalSource =
                (source == ApprovalSource.ADMIN)
                        ? ApprovalSource.ADMIN
                        : ApprovalSource.HR;

        leave.setApprovalSource(finalSource);

        Leave saved = leaveRepository.save(leave);

        leaveEventProducer.publishLeaveEvent(
                new LeaveEvent(
                        saved.getId(),
                        saved.getUserId(),
                        saved.getStatus(),
                        saved.getApprovalSource()
                )
        );

        return saved;
    }

    @Transactional
    public Leave rejectLeave(
            Long approverId,
            Long leaveId,
            String reason,
            ApprovalSource source
    ) {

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

        leave.setApprovalSource(source);

        Leave saved = leaveRepository.save(leave);

        leaveEventProducer.publishLeaveEvent(
                new LeaveEvent(
                        saved.getId(),
                        saved.getUserId(),
                        saved.getStatus(),
                        saved.getApprovalSource()
                )
        );

        return saved;
    }
}
