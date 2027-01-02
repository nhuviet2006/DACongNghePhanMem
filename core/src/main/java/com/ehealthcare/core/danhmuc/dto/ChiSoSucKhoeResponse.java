package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ehealthcare.core.danhmuc.entity.ChiSoSucKhoe;

public record ChiSoSucKhoeResponse(
        Long maChiSo, LocalDate ngayDo, BigDecimal canNang, BigDecimal chieuCao, BigDecimal bmi,
        Integer nhipTim, String maPhieuKham, String maNv, String ghiChu) {

    public static ChiSoSucKhoeResponse tu(ChiSoSucKhoe c) {
        return new ChiSoSucKhoeResponse(c.getMaChiSo(), c.getNgayDo(), c.getCanNang(), c.getChieuCao(), c.getBmi(),
                c.getNhipTim(), c.getMaPhieuKham(), c.getMaNv(), c.getGhiChu());
    }
}
