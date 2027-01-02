package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDate;

import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TinhTrangThe;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

/** tinhTrang tính theo ngày được hỏi, trangThai là giá trị lưu trong CSDL. */
public record TheBaoHiemResponse(
        String soThe, String maBn, String maLoaiBh, Integer mucHuong, LocalDate ngayBatDau, LocalDate ngayHetHan,
        String noiDkkcb, boolean dungTuyen, TrangThaiSuDung trangThai, TinhTrangThe tinhTrang) {

    public static TheBaoHiemResponse tu(TheBaoHiem t, LocalDate ngay) {
        return new TheBaoHiemResponse(t.getSoThe(), t.getMaBn(), t.getMaLoaiBh(), t.getMucHuong(), t.getNgayBatDau(),
                t.getNgayHetHan(), t.getNoiDkkcb(), t.isDkTaiBenhVien(), t.getTrangThai(), t.tinhTrang(ngay));
    }
}
