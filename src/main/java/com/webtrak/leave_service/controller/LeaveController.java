package com.webtrak.leave_service.controller;

import com.webtrak.leave_service.dto.request.ApplyLeaveRequest;
import com.webtrak.leave_service.dto.response.ApiResponse;
import com.webtrak.leave_service.entity.Leave;
import com.webtrak.leave_service.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt",
            "fromDate",
            "toDate",
            "leaveType",
            "status"
    );


    /**
     * APPLY LEAVE
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Leave> applyLeave(
            @RequestBody ApplyLeaveRequest request
    ) {

        validateUserCanApplyLeave();

        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return ApiResponse.success(
                leaveService.applyLeave(userId, request)
        );
    }

    /**
     * GET MY LEAVES
     */
    @GetMapping("/my")
    public ApiResponse<Page<Leave>> getMyLeaves(Pageable pageable) {

        Pageable safePageable = sanitizePageable(pageable);

        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return ApiResponse.success(
                leaveService.getMyLeaves(userId, safePageable)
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

    /**
     * UPDATE PENDING LEAVE
     */
    @PutMapping("/{id}")
    public ApiResponse<Leave> updateLeave(
            @PathVariable Long id,
            @RequestBody ApplyLeaveRequest request
    ) {
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return ApiResponse.success(
                leaveService.updateLeave(userId, id, request)
        );
    }

    /**
     * CANCEL PENDING LEAVE
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Object> cancelLeave(@PathVariable Long id) {

        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        leaveService.cancelLeave(userId, id);

        return ApiResponse.success("Leave cancelled successfully");
    }


    private void validateUserCanApplyLeave() {

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        if (isAdmin) {
            throw new IllegalStateException("Admins cannot apply for leave");
        }
    }
}
