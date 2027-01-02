package com.ehealthcare.core.lichtruc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(name = "loai_ca")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LoaiCa {
    @Id
    @Column(name = "ma_loai_ca", length = 15, nullable = false)
    private String maLoaiCa;

    @Column(name = "ten_loai_ca", length = 50, nullable = false, unique = true)
    private String tenLoaiCa;

    @Column(name = "gio_bat_dau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "gio_ket_thuc", nullable = false)
    private LocalTime gioKetThuc;

    @Column(name = "qua_ngay", nullable = false)
    private Boolean quaNgay = false;

    @Column(name = "trang_thai", length = 20, nullable = false)
    private String trangThai = "HOAT_DONG";

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;
}