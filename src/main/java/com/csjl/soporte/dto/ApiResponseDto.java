package com.csjl.soporte.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ApiResponseDto<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponseDto<T> ok(T data) {
        return new ApiResponseDto<>(true, "Operación exitosa", data);
    }

    public static <T> ApiResponseDto<T> ok(String message, T data) {
        return new ApiResponseDto<>(true, message, data);
    }

    public static <T> ApiResponseDto<T> error(String message) {
        return new ApiResponseDto<>(false, message, null);
    }
}
