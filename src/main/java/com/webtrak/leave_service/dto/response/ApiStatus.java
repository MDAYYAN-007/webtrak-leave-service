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
public class ApiStatus {

    private int code;
    private String label;

    public static ApiStatus success() {
        return ApiStatus.builder()
                .code(200)
                .label("SUCCESS")
                .build();
    }

    public static ApiStatus created() {
        return ApiStatus.builder()
                .code(201)
                .label("CREATED")
                .build();
    }

    public static ApiStatus error(int code, String label) {
        return ApiStatus.builder()
                .code(code)
                .label(label)
                .build();
    }
}
