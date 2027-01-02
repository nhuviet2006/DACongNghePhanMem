package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.ehealthcare.core.danhmuc.entity.BenhNhan;
import com.ehealthcare.core.danhmuc.entity.DoiTuongUuTien;
import com.ehealthcare.core.danhmuc.entity.GioiTinh;
import com.ehealthcare.core.danhmuc.entity.TinhTrangThe;
import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TrangThaiHoSo;

/** Một dòng trên MH-BN-01. soTheBhyt và tinhTrangThe là null nếu chưa có thẻ BHYT đang dùng. */
public record BenhNhanResponse(
        String maBn, String hoTen, LocalDate ngaySinh, int tuoi, GioiTinh gioiTinh,
        String soCccd, String sdt, String diaChi, DoiTuongUuTien doiTuongUuTien,
        TrangThaiHoSo trangThai, LocalDateTime ngayTao,
        String soTheBhyt, TinhTrangThe tinhTrangThe) {

    public static BenhNhanResponse tu(BenhNhan b, TheBaoHiem the) {
        LocalDate homNay = LocalDate.now();
        return new BenhNhanResponse(b.getMaBn(), b.getHoTen(), b.getNgaySinh(), b.tinhTuoi(homNay), b.getGioiTinh(),
                b.getSoCccd(), b.getSdt(), b.getDiaChi(), b.getDoiTuongUuTien(), b.getTrangThai(), b.getNgayTao(),
                the == null ? null : the.getSoThe(),
                the == null ? null : the.tinhTrang(homNay));
    }
}
