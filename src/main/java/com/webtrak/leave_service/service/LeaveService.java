package com.webtrak.leave_service.service;

import com.webtrak.leave_service.dto.request.ApplyLeaveRequest;
import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.LeaveStatus;
import com.webtrak.leave_service.repository.LeaveRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final LeaveBalanceService leaveBalanceService;

    @Transactional
    public Leave applyLeave(Long userId, ApplyLeaveRequest request) {

        boolean alreadyApplied =
                leaveRepository.findByUserIdAndFromDateAndToDateAndStatusIn(
                        userId,
                        request.getFromDate(),
                        request.getToDate(),
                        List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED)
                ).isPresent();

        if (alreadyApplied) {
            throw new IllegalStateException(
                    "Leave already applied for the selected dates"
            );
        }

        List<Leave> overlapping = leaveRepository.findOverlappingLeaves(
                userId,
                request.getFromDate(),
                request.getToDate()
        );

        if (!overlapping.isEmpty()) {
            throw new IllegalStateException("Overlapping leave exists");
        }

        leaveBalanceService.validateBalanceForLeave(
                userId,
                request.getFromDate(),
                request.getToDate(),
                request.isHalfDay()
        );

        Leave leave = Leave.builder()
                .userId(userId)
                .leaveType(request.getLeaveType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .halfDay(request.isHalfDay())
                .reason(request.getReason())
                .attachmentUrl(request.getAttachmentUrl())
                .status(LeaveStatus.PENDING)
                .build();

        return leaveRepository.save(leave);
    }

    @Transactional(readOnly = true)
    public Page<Leave> getMyLeaves(Long userId, Pageable pageable) {
        return leaveRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public Leave updateLeave(Long userId, Long leaveId, ApplyLeaveRequest request) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave not found"));

        if (!leave.getUserId().equals(userId)) {
            throw new SecurityException("Not allowed to update this leave");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only PENDING leaves can be updated");
        }

        List<Leave> overlapping = leaveRepository.findOverlappingLeaves(
                userId,
                request.getFromDate(),
                request.getToDate()
        );

        overlapping.removeIf(l -> l.getId().equals(leaveId));

        if (!overlapping.isEmpty()) {
            throw new IllegalStateException("Overlapping leave exists");
        }

        leave.setFromDate(request.getFromDate());
        leave.setToDate(request.getToDate());
        leave.setHalfDay(request.isHalfDay());
        leave.setReason(request.getReason());
        leave.setAttachmentUrl(request.getAttachmentUrl());

        return leaveRepository.save(leave);
    }

    @Transactional
    public void cancelLeave(Long userId, Long leaveId) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave not found"));

        if (!leave.getUserId().equals(userId)) {
            throw new SecurityException("Not allowed to cancel this leave");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only PENDING leaves can be cancelled");
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        leaveRepository.save(leave);
    }
}
