// CaTrucResponse.java
package com.ehealthcare.core.lichtruc.dto;

import com.ehealthcare.core.lichtruc.entity.TrangThaiCaTruc;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record CaTrucResponse(
        String maCaTruc,
        String maBs,
        String hoTenBs,
        String maPhong,
        String tenPhong,
        String maLoaiCa,
        String tenLoaiCa,
        LocalTime gioBatDau,
        LocalTime gioKetThuc,
        LocalDate ngayTruc,
        TrangThaiCaTruc trangThai,
        String ghiChu,
        String nguoiXep,
        LocalDateTime ngayXep
) {}