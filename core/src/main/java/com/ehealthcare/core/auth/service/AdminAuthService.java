package com.ehealthcare.core.auth.service;

import com.ehealthcare.core.auth.dto.*;
import com.ehealthcare.core.auth.entity.PhanQuyen;
import com.ehealthcare.core.auth.entity.PhanQuyenId;
import com.ehealthcare.core.auth.entity.TaiKhoan;
import com.ehealthcare.core.auth.entity.TrangThaiTaiKhoan;
import com.ehealthcare.core.auth.repository.ChucNangRepository;
import com.ehealthcare.core.auth.repository.PhanQuyenRepository;
import com.ehealthcare.core.auth.repository.TaiKhoanRepository;
import com.ehealthcare.core.auth.repository.VaiTroRepository;
import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.common.RequestUtils;
import com.ehealthcare.core.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminAuthService {
    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final ChucNangRepository chucNangRepository;
    private final PhanQuyenRepository phanQuyenRepository;
    private final PasswordEncoder passwordEncoder;
    private final NhatKyService nhatKyService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<TaiKhoanResponse> listTaiKhoan(String maVaiTro, TrangThaiTaiKhoan trangThai, String keyword) {
        Specification<TaiKhoan> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (maVaiTro != null && !maVaiTro.isBlank()) {
                ps.add(cb.equal(root.get("maVaiTro"), maVaiTro.trim()));
            }
            if (trangThai != null) {
                ps.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("tenDangNhap")), pattern),
                        cb.like(cb.lower(root.get("maNv")), pattern),
                        cb.like(cb.lower(root.get("maTaiKhoan")), pattern)
                ));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Map<String, String> hoTenMap = new HashMap<>();
        jdbcTemplate.query("SELECT ma_nv, ho_ten FROM nhan_vien", rs -> {
            hoTenMap.put(rs.getString("ma_nv"), rs.getString("ho_ten"));
        });

        return taiKhoanRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "maTaiKhoan"))
                .stream()
                .map(tk -> toResponse(tk, hoTenMap.get(tk.getMaNv())))
                .toList();
    }

    @Transactional
    public TaiKhoanResponse createTaiKhoan(CreateTaiKhoanRequest req, CurrentUser actor, String ip) {
        String username = req.tenDangNhap().trim();
        if (taiKhoanRepository.existsByTenDangNhap(username)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Tên đăng nhập đã tồn tại");
        }
        Integer nvCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM nhan_vien WHERE ma_nv = ?", Integer.class, req.maNv().trim());
        if (nvCount == null || nvCount == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên " + req.maNv());
        }
        if (taiKhoanRepository.existsByMaNv(req.maNv().trim())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Nhân viên này đã có tài khoản");
        }
        if (!vaiTroRepository.existsById(req.maVaiTro().trim())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Vai trò không hợp lệ: " + req.maVaiTro());
        }

        String maTk = String.format("TK%05d", taiKhoanRepository.findMaxAccountSequence() + 1);
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTaiKhoan(maTk);
        tk.setTenDangNhap(username);
        tk.setMatKhauBam(passwordEncoder.encode(req.matKhau()));
        tk.setMaNv(req.maNv().trim());
        tk.setMaVaiTro(req.maVaiTro().trim());
        tk.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        tk.setSoLanSai(0);
        tk.setNgayTao(RequestUtils.nowVn());
        taiKhoanRepository.save(tk);

        // Tuyệt đối không ghi mật khẩu vào nhật ký
        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "tai_khoan", maTk, "THEM", null,
                Map.of("ten_dang_nhap", tk.getTenDangNhap(), "ma_nv", tk.getMaNv(), "ma_vai_tro", tk.getMaVaiTro()));

        String hoTen = jdbcTemplate.query(
                "SELECT ho_ten FROM nhan_vien WHERE ma_nv = ?",
                (rs, rowNum) -> rs.getString("ho_ten"), tk.getMaNv()).stream().findFirst().orElse(null);
        return toResponse(tk, hoTen);
    }

    @Transactional
    public TaiKhoanResponse updateTrangThai(String maTaiKhoan, UpdateTrangThaiRequest req, CurrentUser actor, String ip) {
        TaiKhoan tk = findByIdOrThrow(maTaiKhoan);
        if (tk.getMaTaiKhoan().equals(actor.maTaiKhoan()) && req.trangThai() == TrangThaiTaiKhoan.BI_KHOA) {
            throw new BusinessException("Không thể tự khóa tài khoản của chính mình");
        }
        String cu = tk.getTrangThai().name();
        tk.setTrangThai(req.trangThai());
        tk.setKhoaDen(null); // khóa thủ công (không hết hạn tự động) hoặc mở khóa hẳn
        if (req.trangThai() == TrangThaiTaiKhoan.HOAT_DONG) {
            tk.setSoLanSai(0);
        }
        taiKhoanRepository.save(tk);

        Map<String, Object> moi = new HashMap<>();
        moi.put("trang_thai", req.trangThai().name());
        if (req.lyDo() != null && !req.lyDo().isBlank()) moi.put("ly_do", req.lyDo().trim());

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(),
                req.trangThai() == TrangThaiTaiKhoan.BI_KHOA ? "KHOA_TK" : "MO_KHOA_TK",
                Map.of("trang_thai", cu), moi);

        return toResponse(tk, findHoTen(tk.getMaNv()));
    }

    @Transactional
    public TaiKhoanResponse updateVaiTro(String maTaiKhoan, UpdateVaiTroRequest req, CurrentUser actor, String ip) {
        TaiKhoan tk = findByIdOrThrow(maTaiKhoan);
        String newRole = req.maVaiTro().trim();
        if (!vaiTroRepository.existsById(newRole)) {
            throw new BusinessException("Vai trò không hợp lệ: " + newRole);
        }
        if (tk.getMaTaiKhoan().equals(actor.maTaiKhoan()) && !"ADMIN".equals(newRole)) {
            throw new BusinessException("Không thể tự gỡ vai trò ADMIN của chính mình");
        }
        String oldRole = tk.getMaVaiTro();
        tk.setMaVaiTro(newRole);
        taiKhoanRepository.save(tk);

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(), "SUA",
                Map.of("ma_vai_tro", oldRole), Map.of("ma_vai_tro", newRole));
        return toResponse(tk, findHoTen(tk.getMaNv()));
    }

    @Transactional
    public void resetPassword(String maTaiKhoan, ResetPasswordRequest req, CurrentUser actor, String ip) {
        TaiKhoan tk = findByIdOrThrow(maTaiKhoan);
        tk.setMatKhauBam(passwordEncoder.encode(req.matKhauMoi()));
        tk.setSoLanSai(0);
        tk.setKhoaDen(null);
        tk.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        taiKhoanRepository.save(tk);

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(),
                "DAT_LAI_MAT_KHAU", null, null);
    }

    @Transactional(readOnly = true)
    public PhanQuyenMatrixResponse getPhanQuyenMatrix() {
        var vaiTro = vaiTroRepository.findAll(Sort.by("maVaiTro"));
        var chucNang = chucNangRepository.findAllByOrderByModuleAscMaChucNangAsc();
        var maTran = phanQuyenRepository.findAll().stream()
                .map(p -> new PhanQuyenMatrixResponse.Cell(
                        p.getId().getMaVaiTro(), p.getId().getMaChucNang(),
                        Boolean.TRUE.equals(p.getQuyenXem()),
                        Boolean.TRUE.equals(p.getQuyenSua())))
                .toList();
        return new PhanQuyenMatrixResponse(vaiTro, chucNang, maTran);
    }

    @Transactional
    public PhanQuyenMatrixResponse updatePhanQuyen(List<PhanQuyenItemRequest> items, CurrentUser actor, String ip) {
        for (PhanQuyenItemRequest item : items) {
            if (item.quyenSua() && !item.quyenXem()) {
                throw new BusinessException("Có quyền sửa thì bắt buộc phải có quyền xem ("
                        + item.maVaiTro() + " - " + item.maChucNang() + ")");
            }
            if ("ADMIN".equals(item.maVaiTro()) && "CN_PHAN_QUYEN".equals(item.maChucNang()) && !item.quyenSua()) {
                throw new BusinessException("Không được bỏ quyền sửa CN_PHAN_QUYEN của ADMIN");
            }
            if ("CN_NHAT_KY".equals(item.maChucNang()) && item.quyenSua()) {
                throw new BusinessException("Nhật ký hệ thống chỉ cho phép xem, không cấp quyền sửa");
            }
            if (!vaiTroRepository.existsById(item.maVaiTro()) || !chucNangRepository.existsById(item.maChucNang())) {
                throw new BusinessException("Vai trò hoặc chức năng không tồn tại: "
                        + item.maVaiTro() + " / " + item.maChucNang());
            }

            PhanQuyenId id = new PhanQuyenId(item.maVaiTro(), item.maChucNang());
            PhanQuyen pq = phanQuyenRepository.findById(id).orElse(new PhanQuyen(id, false, false));
            Map<String, Object> cu = Map.of("quyen_xem", Boolean.TRUE.equals(pq.getQuyenXem()),
                                            "quyen_sua", Boolean.TRUE.equals(pq.getQuyenSua()));
            pq.setQuyenXem(item.quyenXem());
            pq.setQuyenSua(item.quyenSua());
            phanQuyenRepository.save(pq);

            nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "phan_quyen",
                    item.maVaiTro() + ":" + item.maChucNang(), "SUA", cu,
                    Map.of("quyen_xem", item.quyenXem(), "quyen_sua", item.quyenSua()));
        }
        return getPhanQuyenMatrix();
    }

    private TaiKhoan findByIdOrThrow(String maTaiKhoan) {
        return taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản " + maTaiKhoan));
    }

    private String findHoTen(String maNv) {
        return jdbcTemplate.query("SELECT ho_ten FROM nhan_vien WHERE ma_nv = ?",
                (rs, rowNum) -> rs.getString("ho_ten"), maNv).stream().findFirst().orElse(null);
    }

    private TaiKhoanResponse toResponse(TaiKhoan tk, String hoTen) {
        return new TaiKhoanResponse(tk.getMaTaiKhoan(), tk.getTenDangNhap(), tk.getMaNv(), hoTen,
                tk.getMaVaiTro(), tk.getTrangThai(), tk.getSoLanSai(),
                tk.getKhoaDen(), tk.getLanDangNhapCuoi(), tk.getNgayTao());
    }
}