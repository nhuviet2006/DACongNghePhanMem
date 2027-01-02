package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDateTime;

/** Một lượt khám đã hoàn tất, chỉ để xem (BR-BEN-02). */
public record LuotKhamResponse(
        String maPhieuKham, LocalDateTime ngayGioKham, String tenChuyenKhoa, String tenBacSi, String chanDoan) {
}
