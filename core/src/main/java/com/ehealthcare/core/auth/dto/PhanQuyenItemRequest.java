// PhanQuyenItemRequest.java
package com.ehealthcare.core.auth.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record PhanQuyenItemRequest(
        @NotBlank String maVaiTro,
        @NotBlank String maChucNang,
        @NotNull Boolean quyenXem,
        @NotNull Boolean quyenSua
) {}