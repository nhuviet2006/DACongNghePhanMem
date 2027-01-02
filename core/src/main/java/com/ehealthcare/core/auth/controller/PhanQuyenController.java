package com.ehealthcare.core.auth.controller;

import com.ehealthcare.core.auth.dto.PhanQuyenItemRequest;
import com.ehealthcare.core.auth.dto.PhanQuyenMatrixResponse;
import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.auth.service.AdminAuthService;
import com.ehealthcare.core.common.BaseResponse;
import com.ehealthcare.core.common.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/phan-quyen")
@RequiredArgsConstructor
public class PhanQuyenController {
    private final AdminAuthService adminAuthService;

    @GetMapping
    @PreAuthorize("@perm.canView('CN_PHAN_QUYEN')")
    public BaseResponse<PhanQuyenMatrixResponse> getMatrix() {
        return BaseResponse.ok(adminAuthService.getPhanQuyenMatrix());
    }

    @PutMapping
    @PreAuthorize("@perm.canEdit('CN_PHAN_QUYEN')")
    public BaseResponse<PhanQuyenMatrixResponse> updateMatrix(
            @RequestBody List<@Valid PhanQuyenItemRequest> items,
            @AuthenticationPrincipal CurrentUser actor,
            HttpServletRequest httpReq) {
        return BaseResponse.ok("Cập nhật phân quyền thành công",
                adminAuthService.updatePhanQuyen(items, actor, RequestUtils.getClientIp(httpReq)));
    }
}