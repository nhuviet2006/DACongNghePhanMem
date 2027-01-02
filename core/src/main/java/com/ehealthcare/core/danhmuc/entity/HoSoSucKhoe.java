package com.ehealthcare.core.danhmuc.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Thông tin sức khỏe nền, quan hệ 1-1 với BenhNhan (dùng chung khóa ma_bn). */
@Entity
@Table(name = "ho_so_suc_khoe")
@Getter
@Setter
public class HoSoSucKhoe {

    @Id
    @Column(name = "ma_bn")
    private String maBn;

    @Column(name = "nhom_mau")
    private String nhomMau;

    @Column(name = "rh")
    private String rh;

    @Column(name = "tien_su_di_ung")
    private String tienSuDiUng;

    @Column(name = "tien_su_benh")
    private String tienSuBenh;

    @Column(name = "ngay_lap", updatable = false)
    private LocalDate ngayLap = LocalDate.now();

    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat = LocalDateTime.now();
}
