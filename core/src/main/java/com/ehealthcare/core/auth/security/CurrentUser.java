package com.ehealthcare.core.auth.security;

public record CurrentUser(
        String maTaiKhoan,
        String tenDangNhap,
        String maNv,
        String maVaiTro
) {}