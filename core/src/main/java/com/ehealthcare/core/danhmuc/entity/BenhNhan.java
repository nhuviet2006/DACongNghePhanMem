package com.ehealthcare.core.danhmuc.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "benh_nhan")
@Getter
@Setter
public class BenhNhan {

    @Id
    @Column(name = "ma_bn")
    private String maBn;

    @Column(name = "ho_ten")
    private String hoTen;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "gioi_tinh")
    private GioiTinh gioiTinh;

    @Column(name = "so_cccd")
    private String soCccd;

    @Column(name = "sdt")
    private String sdt;

    @Column(name = "dia_chi")
    private String diaChi;

    @Enumerated(EnumType.STRING)
    @Column(name = "doi_tuong_uu_tien")
    private DoiTuongUuTien doiTuongUuTien = DoiTuongUuTien.KHONG;

    @Column(name = "ngay_tao", updatable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThaiHoSo trangThai = TrangThaiHoSo.HOAT_DONG;

    public int tinhTuoi(LocalDate ngay) {
        return Period.between(ngaySinh, ngay).getYears();
    }
}
