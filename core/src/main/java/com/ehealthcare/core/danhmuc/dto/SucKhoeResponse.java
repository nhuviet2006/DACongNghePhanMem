package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Dữ liệu màn hình MH-BN-02. coHoSo = false: bệnh nhân chưa có hồ sơ sức khỏe.
 * canDoLai = true: chưa đo lần nào hoặc lần đo gần nhất đã quá 1 năm (BR-BEN-03).
 */
public record SucKhoeResponse(
        String maBn, boolean coHoSo, String nhomMau, String rh, String tienSuDiUng, String tienSuBenh,
        LocalDateTime ngayCapNhat, boolean canDoLai, List<ChiSoSucKhoeResponse> lichSuDo) {
}
