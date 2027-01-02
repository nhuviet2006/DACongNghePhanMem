package com.ehealthcare.core.lichtruc.entity;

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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ca_truc")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CaTruc {
    @Id
    @Column(name = "ma_ca_truc", length = 25, nullable = false)
    private String maCaTruc;

    @Column(name = "ngay_truc", nullable = false)
    private LocalDate ngayTruc;

    @Column(name = "ma_loai_ca", length = 15, nullable = false)
    private String maLoaiCa;

    @Column(name = "ma_phong", length = 15, nullable = false)
    private String maPhong;

    @Column(name = "ma_bs", length = 20, nullable = false)
    private String maBs;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", length = 20, nullable = false)
    private TrangThaiCaTruc trangThai = TrangThaiCaTruc.DA_XEP;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;

    @Column(name = "nguoi_xep", length = 20, nullable = false)
    private String nguoiXep;

    @Column(name = "ngay_xep", nullable = false)
    private LocalDateTime ngayXep;
}