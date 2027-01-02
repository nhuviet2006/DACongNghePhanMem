package com.ehealthcare.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ehealthcare.core.common.dto.BaseResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //bắt toàn bộ các lỗi ngoại lệ (Exception) không lường trước được
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public BaseResponse<String> handleGeneralException(Exception ex) {
        // Có thể thay ex.getMessage() bằng câu thông báo chung chung nếu không muốn lộ lỗi DB
        return BaseResponse.error(500, "Đã xảy ra lỗi hệ thống: " + ex.getMessage());
    }

    //có thể viết thêm các @ExceptionHandler khác cho các lỗi cụ thể (vd: NotFound, Unauthorized) sau
}