package com.ehealthcare.core.danhmuc.dto;

import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

import jakarta.validation.constraints.NotNull;

public record TrangThaiSuDungRequest(
        @NotNull(message = "Trạng thái không được để trống") TrangThaiSuDung trangThai) {
}
