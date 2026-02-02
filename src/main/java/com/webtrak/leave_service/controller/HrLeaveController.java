package com.webtrak.leave_service.controller;

import com.webtrak.leave_service.dto.response.ApiResponse;
import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.enums.ApprovalSource;
import com.webtrak.leave_service.service.LeaveApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/hr/leaves")
@RequiredArgsConstructor
public class HrLeaveController {

    private final LeaveApprovalService approvalService;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt",
            "fromDate",
            "toDate",
            "leaveType",
            "status",
            "userId"
    );

    @GetMapping
    public ApiResponse<Page<Leave>> getPendingLeaves(Pageable pageable) {

        Pageable safePageable = sanitizePageable(pageable);

        return ApiResponse.success(
                approvalService.getPendingLeaves(safePageable)
        );
    }

    private Pageable sanitizePageable(Pageable pageable) {

        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "createdAt")
            );
        }

        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                return PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, "createdAt")
                );
            }
        }

        return pageable;
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<Leave> approveLeave(@PathVariable Long id) {

        Long approverId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        ApprovalSource source = isAdmin
                ? ApprovalSource.ADMIN
                : ApprovalSource.HR;

        return ApiResponse.success(
                approvalService.approveLeave(
                        approverId,
                        id,
                        source
                )
        );
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Leave> rejectLeave(
            @PathVariable Long id,
            @RequestParam String reason
    ) {

        Long approverId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        ApprovalSource source = isAdmin
                ? ApprovalSource.ADMIN
                : ApprovalSource.HR;

        return ApiResponse.success(
                approvalService.rejectLeave(
                        approverId,
                        id,
                        reason,
                        source
                )
        );
    }

}
