package com.ehealthcare.core.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "nhat_ky")
@Getter @Setter @NoArgsConstructor
public class NhatKy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_log")
    private Long maLog;

    @Column(name = "ma_tai_khoan", length = 20)
    private String maTaiKhoan;

    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian;

    @Column(name = "dia_chi_ip", length = 45)
    private String diaChiIp;

    @Column(name = "bang_doi_tuong", length = 50, nullable = false)
    private String bangDoiTuong;

    @Column(name = "ma_doi_tuong", length = 30, nullable = false)
    private String maDoiTuong;

    @Column(name = "hanh_dong", length = 50, nullable = false)
    private String hanhDong;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gia_tri_cu", columnDefinition = "jsonb")
    private Map<String, Object> giaTriCu;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gia_tri_moi", columnDefinition = "jsonb")
    private Map<String, Object> giaTriMoi;
}