package com.ehealthcare.core.danhmuc.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "the_bao_hiem")
@Getter
@Setter
public class TheBaoHiem {

    public static final String MAU_SO_THE_BHYT = "^[A-Z]{2}[1-5][0-9]{12}$";

    @Id
    @Column(name = "so_the")
    private String soThe;

    @Column(name = "ma_bn")
    private String maBn;

    @Column(name = "ma_loai_bh")
    private String maLoaiBh;

    @Column(name = "muc_huong")
    private Integer mucHuong;

    @Column(name = "ngay_bat_dau")
    private LocalDate ngayBatDau;

    @Column(name = "ngay_het_han")
    private LocalDate ngayHetHan;

    @Column(name = "noi_dkkcb")
    private String noiDkkcb;

    /** true: đăng ký khám ban đầu tại bệnh viện, tức là đúng tuyến. */
    @Column(name = "dk_tai_benh_vien")
    private boolean dkTaiBenhVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThaiSuDung trangThai = TrangThaiSuDung.DANG_DUNG;

    /** Mức hưởng suy từ ký tự thứ 3 của số thẻ BHYT: 3 là 95%, 4 là 80%, còn lại (1, 2, 5) là 100%. */
    public static int mucHuongTheoSoThe(String soThe) {
        return switch (soThe.charAt(2)) {
            case '3' -> 95;
            case '4' -> 80;
            default -> 100;
        };
    }

    public TinhTrangThe tinhTrang(LocalDate ngay) {
        if (trangThai == TrangThaiSuDung.NGUNG) {
            return TinhTrangThe.NGUNG;
        }
        if (ngay.isAfter(ngayHetHan)) {
            return TinhTrangThe.HET_HAN;
        }
        return ngay.isBefore(ngayBatDau) ? TinhTrangThe.CHUA_HIEU_LUC : TinhTrangThe.CON_HIEU_LUC;
    }
}
