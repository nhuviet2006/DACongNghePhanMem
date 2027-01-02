// UpdateTrangThaiRequest.java
package com.ehealthcare.core.auth.dto;
import com.ehealthcare.core.auth.entity.TrangThaiTaiKhoan;
import jakarta.validation.constraints.NotNull;
public record UpdateTrangThaiRequest(
        @NotNull TrangThaiTaiKhoan trangThai,
        String lyDo
) {}