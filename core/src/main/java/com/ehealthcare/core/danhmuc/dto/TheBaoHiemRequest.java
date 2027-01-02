package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TheBaoHiemRequest(
        @NotBlank(message = "Số thẻ không được để trống")
        @Size(max = 20, message = "Số thẻ tối đa 20 ký tự")
        String soThe,

        @NotBlank(message = "Loại bảo hiểm không được để trống")
        String maLoaiBh,

        // Thẻ BHYT tự suy từ số thẻ, chỉ bảo hiểm thương mại mới cần nhập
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
