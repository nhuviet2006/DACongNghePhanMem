package com.ehealthcare.core.danhmuc.dto;

import com.ehealthcare.core.danhmuc.entity.TrangThaiHoSo;

import jakarta.validation.constraints.NotNull;

public record TrangThaiHoSoRequest(
        @NotNull(message = "Trạng thái không được để trống") TrangThaiHoSo trangThai) {
}
