package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Khi sửa, mã loại và laBhyt lấy theo dữ liệu cũ, hai trường này gửi lên sẽ không có tác dụng. */
public record LoaiBaoHiemRequest(
        @NotBlank(message = "Mã loại bảo hiểm không được để trống")
        @Pattern(regexp = "^([A-Z0-9_]{2,15})?$", message = "Mã loại bảo hiểm gồm 2-15 ký tự in hoa, số hoặc dấu gạch dưới")
        String maLoaiBh,

        @NotBlank(message = "Tên loại bảo hiểm không được để trống")
        @Size(max = 100, message = "Tên loại bảo hiểm tối đa 100 ký tự")
        String tenLoaiBh,

        @NotNull(message = "Phải chọn là BHYT hay bảo hiểm thương mại")
        Boolean laBhyt,

        // Bỏ trống là không áp trần
        @PositiveOrZero(message = "Mức trần không được âm")
        BigDecimal mucTran,

        @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
        String moTa) {
}
