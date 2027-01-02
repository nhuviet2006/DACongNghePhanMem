package com.ehealthcare.core.danhmuc.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "thuoc")
@Getter
@Setter
public class Thuoc {

    @Id
    @Column(name = "ma_thuoc")
    private String maThuoc;

    @Column(name = "ten_thuoc")
    private String tenThuoc;

    @Column(name = "hoat_chat")
    private String hoatChat;

    /** Ví dụ Penicillin, dùng để dò tiền sử dị ứng khi kê đơn. */
    @Column(name = "nhom_thuoc")
    private String nhomThuoc;

    @Column(name = "ham_luong")
    private String hamLuong;

    @Column(name = "don_vi_tinh")
    private String donViTinh;

    @Column(name = "don_gia")
    private BigDecimal donGia;

    @Column(name = "thuoc_bhyt")
    private boolean thuocBhyt;

    @Column(name = "ty_le_bhyt")
    private int tyLeBhyt;

    @Column(name = "so_luong_ton")
    private int soLuongTon;

    @Column(name = "nguong_toi_thieu")
    private int nguongToiThieu;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai")
    private TrangThaiSuDung trangThai = TrangThaiSuDung.DANG_DUNG;

    public boolean duoiNguong() {
        return soLuongTon < nguongToiThieu;
    }
}
