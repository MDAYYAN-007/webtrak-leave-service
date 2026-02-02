package com.webtrak.leave_service.event;

import com.webtrak.leave_service.enums.ApprovalSource;
import com.webtrak.leave_service.enums.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveEvent {

    private Long leaveId;
    private Long userId;
    private LeaveStatus status;          // APPROVED, REJECTED, CANCELLED
    private ApprovalSource approvalSource; // HR, ADMIN, AUTO
}
