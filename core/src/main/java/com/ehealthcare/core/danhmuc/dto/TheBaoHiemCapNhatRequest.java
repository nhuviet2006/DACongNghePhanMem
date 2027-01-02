package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Gia hạn hoặc sửa thẻ. Không đổi được số thẻ, loại bảo hiểm và chủ thẻ. */
public record TheBaoHiemCapNhatRequest(
        // Chỉ có tác dụng với bảo hiểm thương mại
        @Min(value = 0, message = "Mức hưởng phải từ 0 đến 100")
        @Max(value = 100, message = "Mức hưởng phải từ 0 đến 100")
        Integer mucHuong,

        @NotNull(message = "Ngày bắt đầu không được để trống")
        LocalDate ngayBatDau,

        @NotNull(message = "Ngày hết hạn không được để trống")
        LocalDate ngayHetHan,

        @Size(max = 150, message = "Nơi đăng ký KCB tối đa 150 ký tự")
        String noiDkkcb,

        boolean dkTaiBenhVien) {
}
