package com.ehealthcare.core.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponse<T> {
    private int code;
    private String message;
    private T data;

    // Hàm tiện ích trả về khi API xử lý thành công
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(200, "Thành công", data);
    }

    // Hàm tiện ích trả về khi API có lỗi nghiệp vụ
    public static <T> BaseResponse<T> error(int code, String message) {
        return new BaseResponse<>(code, message, null);
    }
}