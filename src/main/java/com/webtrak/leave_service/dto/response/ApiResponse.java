package com.webtrak.leave_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiResponse<T> {

    private ApiStatus status;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .status(ApiStatus.success())
                .message("Request processed successfully")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> created(T data) {
        return ApiResponse.<T>builder()
                .status(ApiStatus.created())
                .message("Resource created successfully")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String label, String message) {
        return ApiResponse.<T>builder()
                .status(ApiStatus.error(code, label))
                .message(message)
                .data(null)
                .build();
    }
}
