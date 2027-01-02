// NhatKyResponse.java
package com.ehealthcare.core.auth.dto;
import com.ehealthcare.core.auth.entity.NhatKy;
import java.time.LocalDateTime;
import java.util.Map;
public record NhatKyResponse(
        Long maLog,
        String maTaiKhoan,
        LocalDateTime thoiGian,
        String diaChiIp,
        String bangDoiTuong,
        String maDoiTuong,
        String hanhDong,
        Map<String, Object> giaTriCu,
        Map<String, Object> giaTriMoi
) {
    public static NhatKyResponse from(NhatKy n) {
        return new NhatKyResponse(n.getMaLog(), n.getMaTaiKhoan(), n.getThoiGian(),
                n.getDiaChiIp(), n.getBangDoiTuong(), n.getMaDoiTuong(),
                n.getHanhDong(), n.getGiaTriCu(), n.getGiaTriMoi());
    }
}