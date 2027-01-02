package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;

import com.ehealthcare.core.danhmuc.entity.Thuoc;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

public record ThuocResponse(
        String maThuoc, String tenThuoc, String hoatChat, String nhomThuoc, String hamLuong, String donViTinh,
        BigDecimal donGia, boolean thuocBhyt, int tyLeBhyt, int soLuongTon, int nguongToiThieu,
        boolean duoiNguong, TrangThaiSuDung trangThai) {

    public static ThuocResponse tu(Thuoc t) {
        return new ThuocResponse(t.getMaThuoc(), t.getTenThuoc(), t.getHoatChat(), t.getNhomThuoc(), t.getHamLuong(),
                t.getDonViTinh(), t.getDonGia(), t.isThuocBhyt(), t.getTyLeBhyt(), t.getSoLuongTon(),
                t.getNguongToiThieu(), t.duoiNguong(), t.getTrangThai());
    }
}
