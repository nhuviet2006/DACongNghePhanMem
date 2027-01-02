package com.ehealthcare.core.lichtruc.controller;

import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.common.BaseResponse;
import com.ehealthcare.core.common.RequestUtils;
import com.ehealthcare.core.lichtruc.dto.*;
import com.ehealthcare.core.lichtruc.entity.TrangThaiCaTruc;
import com.ehealthcare.core.lichtruc.service.LichTrucService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/lich-truc")
@RequiredArgsConstructor
public class LichTrucController {
    private final LichTrucService lichTrucService;

    @GetMapping("/loai-ca")
    @PreAuthorize("@perm.canView('CN_XEP_CA')")
    public BaseResponse<List<LoaiCaResponse>> listLoaiCa() {
        return BaseResponse.ok(lichTrucService.listLoaiCa());
    }

    @GetMapping("/ca-truc")
    @PreAuthorize("@perm.canView('CN_XEP_CA')")
    public BaseResponse<List<CaTrucResponse>> searchCaTruc(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false) String maBs,
            @RequestParam(required = false) String maPhong,
            @RequestParam(required = false) String maLoaiCa,
            @RequestParam(required = false) TrangThaiCaTruc trangThai) {
        return BaseResponse.ok(lichTrucService.searchCaTruc(tuNgay, denNgay, maBs, maPhong, maLoaiCa, trangThai));
    }

    @PostMapping("/ca-truc")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@perm.canEdit('CN_XEP_CA')")
    public BaseResponse<CaTrucResponse> createCaTruc(
            @Valid @RequestBody CreateCaTrucRequest req,
            @AuthenticationPrincipal CurrentUser actor,
            HttpServletRequest httpReq) {
        return BaseResponse.ok("Xếp ca trực thành công",
                lichTrucService.createCaTruc(req, actor, RequestUtils.getClientIp(httpReq)));
    }

    @PatchMapping("/ca-truc/{maCaTruc}/chuyen-phong")
    @PreAuthorize("@perm.canEdit('CN_XEP_CA')")
    public BaseResponse<CaTrucResponse> chuyenPhong(
            @PathVariable String maCaTruc,
            @Valid @RequestBody ChuyenPhongRequest req,
            @AuthenticationPrincipal CurrentUser actor,
            HttpServletRequest httpReq) {
        return BaseResponse.ok("Điều chuyển phòng thành công",
                lichTrucService.chuyenPhong(maCaTruc, req, actor, RequestUtils.getClientIp(httpReq)));
    }

    @PatchMapping("/ca-truc/{maCaTruc}/trang-thai")
    @PreAuthorize("@perm.canEdit('CN_XEP_CA')")
    public BaseResponse<CaTrucResponse> updateTrangThai(
            @PathVariable String maCaTruc,
            @Valid @RequestBody UpdateCaTrucRequest req,
            @AuthenticationPrincipal CurrentUser actor,
            HttpServletRequest httpReq) {
        return BaseResponse.ok("Cập nhật trạng thái ca trực thành công",
                lichTrucService.updateTrangThai(maCaTruc, req, actor, RequestUtils.getClientIp(httpReq)));
    }
}