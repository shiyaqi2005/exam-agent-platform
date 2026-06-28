package com.examagent.common.response;

public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        ApiError error
) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "SUCCESS", "Request processed successfully", data, null);
    }

    public static <T> ApiResponse<T> failure(String code, String message, ApiError error) {
        return new ApiResponse<>(false, code, message, null, error);
    }
}
