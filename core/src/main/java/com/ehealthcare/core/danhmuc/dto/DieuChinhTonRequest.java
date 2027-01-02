package com.ehealthcare.core.danhmuc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record DieuChinhTonRequest(
        @NotNull(message = "Số lượng tồn thực tế không được để trống")
        @PositiveOrZero(message = "Số lượng tồn thực tế không được âm")
        Integer soLuongThucTe,

        @NotBlank(message = "Phải nhập lý do điều chỉnh tồn kho")
        @Size(max = 255, message = "Lý do tối đa 255 ký tự")
        String lyDo) {
}
