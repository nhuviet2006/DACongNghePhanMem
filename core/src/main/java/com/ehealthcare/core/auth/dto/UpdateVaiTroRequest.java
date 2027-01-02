// UpdateVaiTroRequest.java
package com.ehealthcare.core.auth.dto;
import jakarta.validation.constraints.NotBlank;
public record UpdateVaiTroRequest(@NotBlank String maVaiTro) {}