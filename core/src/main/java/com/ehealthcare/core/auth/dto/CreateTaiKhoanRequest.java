// CreateTaiKhoanRequest.java
package com.ehealthcare.core.auth.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record CreateTaiKhoanRequest(
        @NotBlank @Size(min = 3, max = 50) String tenDangNhap,
        @NotBlank @Size(min = 8, max = 100) String matKhau,
        @NotBlank String maNv,
        @NotBlank String maVaiTro
) {}