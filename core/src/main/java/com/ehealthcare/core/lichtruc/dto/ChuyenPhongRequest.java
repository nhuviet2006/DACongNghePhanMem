// ChuyenPhongRequest.java
package com.ehealthcare.core.lichtruc.dto;

import jakarta.validation.constraints.NotBlank;

public record ChuyenPhongRequest(
        @NotBlank(message = "Mã phòng mới không được để trống") String maPhongMoi,
        String lyDo
) {}