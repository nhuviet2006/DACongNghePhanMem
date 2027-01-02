package com.ehealthcare.core.danhmuc.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HoSoSucKhoeRequest(
        @Pattern(regexp = "^(A|B|AB|O)?$", message = "Nhóm máu phải là A, B, AB hoặc O")
        String nhomMau,

        @Pattern(regexp = "^[+-]?$", message = "Yếu tố Rh phải là + hoặc -")
        String rh,

        @Size(max = 500, message = "Tiền sử dị ứng tối đa 500 ký tự")
        String tienSuDiUng,

        @Size(max = 500, message = "Tiền sử bệnh tối đa 500 ký tự")
        String tienSuBenh) {
}
