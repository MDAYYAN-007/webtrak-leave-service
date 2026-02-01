package com.webtrak.leave_service.controller;

import com.webtrak.leave_service.dto.response.ApiResponse;
import com.webtrak.leave_service.entity.LeaveBalance;
import com.webtrak.leave_service.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/leaves/balance")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    /**
     * GET MY LEAVE BALANCE
     */
    @GetMapping
    public ApiResponse<LeaveBalance> getMyBalance() {

        // 🔐 ADMIN check (controller responsibility)
        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        if (isAdmin) {
            throw new IllegalStateException("Admins do not have leave balance");
        }

        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return ApiResponse.success(
                leaveBalanceService.getOrCreateBalance(userId)
        );
    }
}
