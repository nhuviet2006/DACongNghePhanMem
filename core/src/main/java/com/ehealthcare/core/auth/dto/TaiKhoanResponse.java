// TaiKhoanResponse.java
package com.ehealthcare.core.auth.dto;
import com.ehealthcare.core.auth.entity.TrangThaiTaiKhoan;
import java.time.LocalDateTime;
public record TaiKhoanResponse(
        String maTaiKhoan,
        String tenDangNhap,
        String maNv,
        String hoTen,
        String maVaiTro,
        TrangThaiTaiKhoan trangThai,
        Integer soLanSai,
        LocalDateTime khoaDen,
        LocalDateTime lanDangNhapCuoi,
        LocalDateTime ngayTao
) {}