package com.ehealthcare.core.auth.service;

import com.ehealthcare.core.auth.dto.ChangePasswordRequest;
import com.ehealthcare.core.auth.dto.LoginRequest;
import com.ehealthcare.core.auth.dto.LoginResponse;
import com.ehealthcare.core.auth.entity.TaiKhoan;
import com.ehealthcare.core.auth.entity.TrangThaiTaiKhoan;
import com.ehealthcare.core.auth.repository.PhanQuyenRepository;
import com.ehealthcare.core.auth.repository.TaiKhoanRepository;
import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.auth.security.JwtService;
import com.ehealthcare.core.common.RequestUtils;
import com.ehealthcare.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final TaiKhoanRepository taiKhoanRepository;
    private final PhanQuyenRepository phanQuyenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final NhatKyService nhatKyService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResponse login(LoginRequest req, String ip) {
        LocalDateTime now = RequestUtils.nowVn();
        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(req.tenDangNhap().trim())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu"));

        if (tk.getTrangThai() == TrangThaiTaiKhoan.BI_KHOA) {
            if (tk.getKhoaDen() == null) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa bởi quản trị viên");
            }
            if (tk.getKhoaDen().isAfter(now)) {
                throw new BusinessException(HttpStatus.LOCKED,
                        "Tài khoản đang bị tạm khóa đến " + tk.getKhoaDen().format(FMT));
            }
            // Hết 15 phút khóa tạm -> tự mở lại trước khi kiểm tra mật khẩu
            tk.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
            tk.setSoLanSai(0);
            tk.setKhoaDen(null);
        }

        if (!passwordEncoder.matches(req.matKhau(), tk.getMatKhauBam())) {
            int sai = tk.getSoLanSai() + 1;
            tk.setSoLanSai(sai);
            if (sai >= MAX_FAILED_ATTEMPTS) {
                LocalDateTime khoaDen = now.plusMinutes(LOCK_MINUTES);
                tk.setTrangThai(TrangThaiTaiKhoan.BI_KHOA);
                tk.setKhoaDen(khoaDen);
                taiKhoanRepository.save(tk);
                nhatKyService.ghiLog(tk.getMaTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(),
                        "KHOA_TK", Map.of("trang_thai", "HOAT_DONG"),
                        Map.of("trang_thai", "BI_KHOA", "khoa_den", khoaDen.toString()));
                throw new BusinessException(HttpStatus.LOCKED,
                        "Nhập sai " + MAX_FAILED_ATTEMPTS + " lần liên tiếp. Tài khoản bị khóa tạm "
                                + LOCK_MINUTES + " phút (đến " + khoaDen.format(FMT) + ").");
            }
            taiKhoanRepository.save(tk);
            throw new BusinessException(HttpStatus.UNAUTHORIZED,
                    "Sai tên đăng nhập hoặc mật khẩu. Còn " + (MAX_FAILED_ATTEMPTS - sai) + " lần thử.");
        }

        tk.setSoLanSai(0);
        tk.setKhoaDen(null);
        tk.setLanDangNhapCuoi(now);
        taiKhoanRepository.save(tk);

        nhatKyService.ghiLog(tk.getMaTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(),
                "DANG_NHAP", null, null);

        CurrentUser currentUser = new CurrentUser(tk.getMaTaiKhoan(), tk.getTenDangNhap(), tk.getMaNv(), tk.getMaVaiTro());
        String token = jwtService.generateToken(currentUser);
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), buildUserInfo(tk));
    }

    @Transactional(readOnly = true)
    public LoginResponse.UserInfo getMe(CurrentUser user) {
        TaiKhoan tk = taiKhoanRepository.findById(user.maTaiKhoan())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        return buildUserInfo(tk);
    }

    @Transactional
    public void changePassword(CurrentUser user, ChangePasswordRequest req, String ip) {
        TaiKhoan tk = taiKhoanRepository.findById(user.maTaiKhoan())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        if (!passwordEncoder.matches(req.matKhauCu(), tk.getMatKhauBam())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Mật khẩu cũ không đúng");
        }
        tk.setMatKhauBam(passwordEncoder.encode(req.matKhauMoi()));
        taiKhoanRepository.save(tk);
        nhatKyService.ghiLog(user.maTaiKhoan(), ip, "tai_khoan", tk.getMaTaiKhoan(),
                "DOI_MAT_KHAU", null, null);
    }

    private LoginResponse.UserInfo buildUserInfo(TaiKhoan tk) {
        String hoTen = jdbcTemplate.query(
                "SELECT ho_ten FROM nhan_vien WHERE ma_nv = ?",
                (rs, rowNum) -> rs.getString("ho_ten"),
                tk.getMaNv()
        ).stream().findFirst().orElse(null);

        List<LoginResponse.PermissionItem> perms = phanQuyenRepository
                .findByIdMaVaiTroOrderByIdMaChucNangAsc(tk.getMaVaiTro())
                .stream()
                .map(p -> new LoginResponse.PermissionItem(
                        p.getId().getMaChucNang(),
                        Boolean.TRUE.equals(p.getQuyenXem()),
                        Boolean.TRUE.equals(p.getQuyenSua())))
                .toList();

        return new LoginResponse.UserInfo(tk.getMaTaiKhoan(), tk.getTenDangNhap(),
                tk.getMaNv(), hoTen, tk.getMaVaiTro(), perms);
    }
}