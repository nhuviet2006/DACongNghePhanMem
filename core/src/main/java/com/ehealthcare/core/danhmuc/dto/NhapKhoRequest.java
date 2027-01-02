package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NhapKhoRequest(
        @NotBlank(message = "Nhà cung cấp không được để trống")
        @Size(max = 150, message = "Nhà cung cấp tối đa 150 ký tự")
        String nhaCungCap,

        @NotNull(message = "Số lượng nhập không được để trống")
        @Positive(message = "Số lượng nhập phải lớn hơn 0")
        Integer soLuong,

        @NotNull(message = "Đơn giá nhập không được để trống")
        @Positive(message = "Đơn giá nhập phải lớn hơn 0")
        BigDecimal donGiaNhap,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String ghiChu) {
}
