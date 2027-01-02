package com.ehealthcare.core.auth.controller;

import com.ehealthcare.core.auth.dto.ChangePasswordRequest;
import com.ehealthcare.core.auth.dto.LoginRequest;
import com.ehealthcare.core.auth.dto.LoginResponse;
import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.auth.service.AuthService;
import com.ehealthcare.core.common.BaseResponse;
import com.ehealthcare.core.common.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req, HttpServletRequest httpReq) {
        return BaseResponse.ok("Đăng nhập thành công", authService.login(req, RequestUtils.getClientIp(httpReq)));
    }

    @GetMapping("/me")
    public BaseResponse<LoginResponse.UserInfo> me(@AuthenticationPrincipal CurrentUser user) {
        return BaseResponse.ok(authService.getMe(user));
    }

    @PostMapping("/change-password")
    public BaseResponse<Void> changePassword(@AuthenticationPrincipal CurrentUser user,
                                             @Valid @RequestBody ChangePasswordRequest req,
                                             HttpServletRequest httpReq) {
        authService.changePassword(user, req, RequestUtils.getClientIp(httpReq));
        return BaseResponse.ok("Đổi mật khẩu thành công", null);
    }
}