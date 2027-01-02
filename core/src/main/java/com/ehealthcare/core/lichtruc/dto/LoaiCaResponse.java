// LoaiCaResponse.java
package com.ehealthcare.core.lichtruc.dto;

import com.ehealthcare.core.lichtruc.entity.LoaiCa;
import java.time.LocalTime;

public record LoaiCaResponse(
        String maLoaiCa,
        String tenLoaiCa,
        LocalTime gioBatDau,
        LocalTime gioKetThuc,
        Boolean quaNgay,
        String trangThai,
        String ghiChu
) {
    public static LoaiCaResponse from(LoaiCa lc) {
        return new LoaiCaResponse(lc.getMaLoaiCa(), lc.getTenLoaiCa(),
                lc.getGioBatDau(), lc.getGioKetThuc(),
                lc.getQuaNgay(), lc.getTrangThai(), lc.getGhiChu());
    }
}