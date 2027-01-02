// UpdateCaTrucRequest.java
package com.ehealthcare.core.lichtruc.dto;

import com.ehealthcare.core.lichtruc.entity.TrangThaiCaTruc;
import jakarta.validation.constraints.NotNull;

public record UpdateCaTrucRequest(
        @NotNull(message = "Trạng thái không được để trống") TrangThaiCaTruc trangThai,
        String ghiChu
) {}