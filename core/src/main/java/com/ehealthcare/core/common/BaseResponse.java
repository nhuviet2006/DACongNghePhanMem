package com.ehealthcare.core.common;

import java.time.LocalDateTime;
import java.time.ZoneId;

public record BaseResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    public static <T> BaseResponse<T> ok(T data) {
        return new BaseResponse<>(true, "Thành công", data, LocalDateTime.now(VN_ZONE));
    }

    public static <T> BaseResponse<T> ok(String message, T data) {
        return new BaseResponse<>(true, message, data, LocalDateTime.now(VN_ZONE));
    }

    public static BaseResponse<Void> error(String message) {
        return new BaseResponse<>(false, message, null, LocalDateTime.now(VN_ZONE));
    }

    public static <T> BaseResponse<T> error(String message, T data) {
        return new BaseResponse<>(false, message, data, LocalDateTime.now(VN_ZONE));
    }
}