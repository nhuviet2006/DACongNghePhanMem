// CreateCaTrucRequest.java
package com.ehealthcare.core.lichtruc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateCaTrucRequest(
        @NotBlank(message = "Mã bác sĩ không được để trống") String maBs,
        @NotBlank(message = "Mã phòng không được để trống") String maPhong,
        @NotBlank(message = "Mã loại ca không được để trống") String maLoaiCa,
        @NotNull(message = "Ngày trực không được để trống") LocalDate ngayTruc,
        String ghiChu
) {}