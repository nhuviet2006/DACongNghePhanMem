package com.ehealthcare.core.common.nhatky;

/** Các bảng được phép ghi nhật ký: tên bảng và cột khóa chính. Thêm dòng mới khi module khác cần dùng. */
public enum BangNhatKy {
    BENH_NHAN("benh_nhan", "ma_bn"),
    HO_SO_SUC_KHOE("ho_so_suc_khoe", "ma_bn"),
    CHI_SO_SUC_KHOE("chi_so_suc_khoe", "ma_chi_so"),
    LOAI_BAO_HIEM("loai_bao_hiem", "ma_loai_bh"),
    THE_BAO_HIEM("the_bao_hiem", "so_the"),
    THUOC("thuoc", "ma_thuoc");

    final String tenBang;
    final String cotKhoa;

    BangNhatKy(String tenBang, String cotKhoa) {
        this.tenBang = tenBang;
        this.cotKhoa = cotKhoa;
    }
}
