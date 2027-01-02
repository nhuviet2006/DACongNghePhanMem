// ChangePasswordRequest.java
package com.ehealthcare.core.auth.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ChangePasswordRequest(
        @NotBlank(message = "Mật khẩu cũ không được để trống") String matKhauCu,
        @NotBlank(message = "Mật khẩu mới không được để trống")
        @Size(min = 8, max = 100, message = "Mật khẩu mới từ 8 đến 100 ký tự") String matKhauMoi
) {}