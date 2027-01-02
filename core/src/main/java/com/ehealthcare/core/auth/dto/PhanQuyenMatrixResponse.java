// PhanQuyenMatrixResponse.java
package com.ehealthcare.core.auth.dto;
import com.ehealthcare.core.auth.entity.ChucNang;
import com.ehealthcare.core.auth.entity.VaiTro;
import java.util.List;
public record PhanQuyenMatrixResponse(
        List<VaiTro> vaiTro,
        List<ChucNang> chucNang,
        List<Cell> maTran
) {
    public record Cell(String maVaiTro, String maChucNang, boolean quyenXem, boolean quyenSua) {}
}