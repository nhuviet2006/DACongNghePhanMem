package com.ehealthcare.core.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.ehealthcare.core.common.dto.BaseResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Lỗi nghiệp vụ do service chủ động báo: 400, 404, 409
    @ExceptionHandler(NghiepVuException.class)
    public ResponseEntity<BaseResponse<String>> handleNghiepVu(NghiepVuException ex) {
        return ResponseEntity.status(ex.getCode()).body(BaseResponse.error(ex.getCode(), ex.getMessage()));
    }

    // Dữ liệu gửi lên sai ràng buộc @NotBlank, @Pattern...
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<String> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getAllErrors().stream()
                .map(loi -> loi.getDefaultMessage())
                .distinct()
                .sorted()
                .collect(Collectors.joining("; "));
        return BaseResponse.error(400, message);
    }

    // JSON sai cú pháp, sai kiểu, hoặc giá trị ngoài danh sách cho phép
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<String> handleSaiDinhDang(Exception ex) {
        return BaseResponse.error(400, "Dữ liệu gửi lên sai định dạng (kiểm tra ngày yyyy-MM-dd và các giá trị cho phép)");
    }

    // Lớp bảo vệ cuối: dữ liệu vi phạm ràng buộc trong CSDL
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<String> handleRangBuoc(DataIntegrityViolationException ex) {
        log.warn("Vi phạm ràng buộc CSDL", ex);
        return BaseResponse.error(409, "Dữ liệu bị trùng hoặc vi phạm ràng buộc, không thể lưu");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public BaseResponse<String> handleSaiDuongDan(NoResourceFoundException ex) {
        return BaseResponse.error(404, "Không tìm thấy đường dẫn");
    }

    //bắt toàn bộ các lỗi ngoại lệ (Exception) không lường trước được
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public BaseResponse<String> handleGeneralException(Exception ex) {
        log.error("Lỗi hệ thống", ex);      // chi tiết chỉ ghi ở log, không trả ra ngoài
        return BaseResponse.error(500, "Đã xảy ra lỗi hệ thống, vui lòng thử lại");
    }
}
