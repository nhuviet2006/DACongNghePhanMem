package com.ehealthcare.core.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tai_khoan")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TaiKhoan {
    @Id
    @Column(name = "ma_tai_khoan", length = 20, nullable = false)
    private String maTaiKhoan;

    @Column(name = "ten_dang_nhap", length = 50, nullable = false, unique = true)
    private String tenDangNhap;

    @Column(name = "mat_khau_bam", length = 255, nullable = false)
    private String matKhauBam;

    @Column(name = "ma_nv", length = 20, nullable = false, unique = true)
    private String maNv;

    @Column(name = "ma_vai_tro", length = 20, nullable = false)
    private String maVaiTro;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", length = 20, nullable = false)
    private TrangThaiTaiKhoan trangThai = TrangThaiTaiKhoan.HOAT_DONG;

    @Column(name = "so_lan_sai", nullable = false)
    private Integer soLanSai = 0;

    @Column(name = "khoa_den")
    private LocalDateTime khoaDen;

    @Column(name = "lan_dang_nhap_cuoi")
    private LocalDateTime lanDangNhapCuoi;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao;
}