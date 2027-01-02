package com.ehealthcare.core.auth.controller;

import com.ehealthcare.core.auth.dto.*;
import com.ehealthcare.core.auth.entity.TrangThaiTaiKhoan;
import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.auth.service.AdminAuthService;
import com.ehealthcare.core.common.BaseResponse;
import com.ehealthcare.core.common.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tai-khoan")
@RequiredArgsConstructor
public class TaiKhoanAdminController {
    private final AdminAuthService adminAuthService;

    @GetMapping
    @PreAuthorize("@perm.canView('CN_PHAN_QUYEN')")
    public BaseResponse<List<TaiKhoanResponse>> list(
            @RequestParam(required = false) String maVaiTro,
            @RequestParam(required = false) TrangThaiTaiKhoan trangThai,
            @RequestParam(required = false) String keyword) {
        return BaseResponse.ok(adminAuthService.listTaiKhoan(maVaiTro, trangThai, keyword));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@perm.canEdit('CN_PHAN_QUYEN')")
    public BaseResponse<TaiKhoanResponse> create(@Valid @RequestBody CreateTaiKhoanRequest req,
                                                 @AuthenticationPrincipal CurrentUser actor,
                                                 HttpServletRequest httpReq) {
        return BaseResponse.ok("Tạo tài khoản thành công",
                adminAuthService.createTaiKhoan(req, actor, RequestUtils.getClientIp(httpReq)));
    }

    @PatchMapping("/{maTaiKhoan}/trang-thai")
    @PreAuthorize("@perm.canEdit('CN_PHAN_QUYEN')")
    public BaseResponse<TaiKhoanResponse> updateTrangThai(@PathVariable String maTaiKhoan,
                                                          @Valid @RequestBody UpdateTrangThaiRequest req,
                                                          @AuthenticationPrincipal CurrentUser actor,
                                                          HttpServletRequest httpReq) {
        return BaseResponse.ok("Cập nhật trạng thái thành công",
                adminAuthService.updateTrangThai(maTaiKhoan, req, actor, RequestUtils.getClientIp(httpReq)));
    }

    @PutMapping("/{maTaiKhoan}/vai-tro")
    @PreAuthorize("@perm.canEdit('CN_PHAN_QUYEN')")
    public BaseResponse<TaiKhoanResponse> updateVaiTro(@PathVariable String maTaiKhoan,
                                                       @Valid @RequestBody UpdateVaiTroRequest req,
                                                       @AuthenticationPrincipal CurrentUser actor,
                                                       HttpServletRequest httpReq) {
        return BaseResponse.ok("Cập nhật vai trò thành công",
                adminAuthService.updateVaiTro(maTaiKhoan, req, actor, RequestUtils.getClientIp(httpReq)));
    }

    @PutMapping("/{maTaiKhoan}/dat-lai-mat-khau")
    @PreAuthorize("@perm.canEdit('CN_PHAN_QUYEN')")
    public BaseResponse<Void> resetPassword(@PathVariable String maTaiKhoan,
                                            @Valid @RequestBody ResetPasswordRequest req,
                                            @AuthenticationPrincipal CurrentUser actor,
                                            HttpServletRequest httpReq) {
        adminAuthService.resetPassword(maTaiKhoan, req, actor, RequestUtils.getClientIp(httpReq));
        return BaseResponse.ok("Đặt lại mật khẩu thành công", null);
    }
}