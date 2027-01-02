package com.ehealthcare.core.common.nhatky;

import java.sql.Types;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import lombok.RequiredArgsConstructor;

/**
 * Ghi bảng nhat_ky (BR-AUT-09). Cách dùng trong service:
 *   String cu = nhatKy.chup(BangNhatKy.THUOC, ma);   // trước khi sửa
 *   ... repository.saveAndFlush(...)                  // phải flush thì mới chụp được giá trị mới
 *   nhatKy.ghi(BangNhatKy.THUOC, ma, "SUA", cu);
 * Nhật ký nằm cùng giao dịch: lưu lỗi thì nhật ký cũng bị hủy theo.
 */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class NhatKyService {

    private static final String NGAN_CACH = "\u001F";

    private final JdbcClient jdbc;
    private final NguoiDungHienTai nguoiDung;

    /** Chụp nguyên dòng dữ liệu hiện tại thành JSON. */
    public String chup(BangNhatKy bang, Object ma) {
        // Tên bảng và cột lấy từ enum, không lấy từ dữ liệu người dùng nên không bị SQL injection
        return jdbc.sql("SELECT CAST(to_jsonb(t) AS text) FROM " + bang.tenBang + " t WHERE CAST(t." + bang.cotKhoa + " AS text) = :ma")
                .param("ma", ma.toString())
                .query((rs, i) -> rs.getString(1))
                .optional()
                .orElse(null);
    }

    public void ghi(BangNhatKy bang, Object ma, String hanhDong, String giaTriCu) {
        ghi(bang, ma, hanhDong, giaTriCu, Map.of());
    }

    /** boSung: thông tin không có trong bảng, ví dụ lý do điều chỉnh, nhà cung cấp. */
    public void ghi(BangNhatKy bang, Object ma, String hanhDong, String giaTriCu, Map<String, String> boSung) {
        String khoa = String.join(NGAN_CACH, boSung.keySet());
        String giaTri = boSung.values().stream()
                .map(v -> v.replace(NGAN_CACH, " "))
                .collect(Collectors.joining(NGAN_CACH));
        jdbc.sql("""
                INSERT INTO nhat_ky (ma_tai_khoan, dia_chi_ip, bang_doi_tuong, ma_doi_tuong, hanh_dong, gia_tri_cu, gia_tri_moi)
                VALUES (:taiKhoan, :ip, :bang, :ma, :hanhDong, CAST(:cu AS jsonb),
                        CAST(:moi AS jsonb) || jsonb_object(string_to_array(:khoa, chr(31)), string_to_array(:giaTri, chr(31))))
                """)
                .param("taiKhoan", nguoiDung.maTaiKhoan(), Types.VARCHAR)
                .param("ip", diaChiIp(), Types.VARCHAR)
                .param("bang", bang.tenBang)
                .param("ma", ma.toString())
                .param("hanhDong", hanhDong)
                .param("cu", giaTriCu, Types.VARCHAR)
                .param("moi", chup(bang, ma), Types.VARCHAR)
                .param("khoa", khoa)
                .param("giaTri", giaTri)
                .update();
    }

    private String diaChiIp() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes a
                ? a.getRequest().getRemoteAddr() : null;
    }
}
