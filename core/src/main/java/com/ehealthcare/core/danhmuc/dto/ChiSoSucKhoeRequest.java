package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/** Miền giá trị theo lưu đồ 5.6, Form 6. BMI không gửi lên vì CSDL tự tính. */
public record ChiSoSucKhoeRequest(
        // Bỏ trống thì lấy ngày hôm nay
        @PastOrPresent(message = "Ngày đo không được ở tương lai")
        LocalDate ngayDo,

        @NotNull(message = "Cân nặng không được để trống")
        @DecimalMin(value = "2", message = "Cân nặng phải từ 2 đến 300 kg")
        @DecimalMax(value = "300", message = "Cân nặng phải từ 2 đến 300 kg")
        BigDecimal canNang,

        @NotNull(message = "Chiều cao không được để trống")
        @DecimalMin(value = "30", message = "Chiều cao phải từ 30 đến 250 cm")
        @DecimalMax(value = "250", message = "Chiều cao phải từ 30 đến 250 cm")
        BigDecimal chieuCao,

        @NotNull(message = "Nhịp tim không được để trống")
        @Min(value = 30, message = "Nhịp tim phải từ 30 đến 250 nhịp/phút")
        @Max(value = 250, message = "Nhịp tim phải từ 30 đến 250 nhịp/phút")
        Integer nhipTim,

        String maPhieuKham,

        // Khi có đăng nhập thì lấy từ tài khoản đang dùng, bỏ trường này
        @NotBlank(message = "Mã nhân viên đo không được để trống")
        String maNv,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String ghiChu) {
}
