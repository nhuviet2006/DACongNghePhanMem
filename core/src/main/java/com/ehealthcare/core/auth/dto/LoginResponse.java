// LoginResponse.java
package com.ehealthcare.core.auth.dto;
import java.util.List;
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserInfo user
) {
    public record UserInfo(
            String maTaiKhoan,
            String tenDangNhap,
            String maNv,
            String hoTen,
            String maVaiTro,
            List<PermissionItem> permissions
    ) {}
    public record PermissionItem(String maChucNang, boolean quyenXem, boolean quyenSua) {}
}