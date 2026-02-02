package com.webtrak.leave_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-service",
        url = "${user.service.url}"
)
public interface UserClient {

    @GetMapping("/internal/users/{userId}/employment-type")
    String getEmploymentType(@PathVariable("userId") Long userId);
}
