package com.ehealthcare.core.danhmuc.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Một lần đo sinh hiệu. Chỉ được thêm mới, CSDL có trigger chặn sửa và xóa (BR-BEN-03). */
@Entity
@Table(name = "chi_so_suc_khoe")
@Getter
@Setter
public class ChiSoSucKhoe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_chi_so")
    private Long maChiSo;

    @Column(name = "ma_bn")
    private String maBn;

    @Column(name = "ngay_do")
    private LocalDate ngayDo;

    @Column(name = "can_nang")
    private BigDecimal canNang;

    @Column(name = "chieu_cao")
    private BigDecimal chieuCao;

    @Column(name = "nhip_tim")
    private Integer nhipTim;

    /** CSDL tự tính, ứng dụng chỉ đọc. */
    @Column(name = "bmi", insertable = false, updatable = false)
    private BigDecimal bmi;

    @Column(name = "ma_phieu_kham")
    private String maPhieuKham;

    @Column(name = "ma_nv")
    private String maNv;

    @Column(name = "ghi_chu")
    private String ghiChu;
}
