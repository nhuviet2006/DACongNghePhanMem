package com.ehealthcare.core.auth.controller;

import com.ehealthcare.core.auth.dto.NhatKyResponse;
import com.ehealthcare.core.auth.service.NhatKyService;
import com.ehealthcare.core.common.BaseResponse;
import com.ehealthcare.core.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/nhat-ky")
@RequiredArgsConstructor
public class NhatKyController {
    private final NhatKyService nhatKyService;

    @GetMapping
    @PreAuthorize("@perm.canView('CN_NHAT_KY')")
    public BaseResponse<PageResponse<NhatKyResponse>> search(
            @RequestParam(required = false) String maTaiKhoan,
            @RequestParam(required = false) String bangDoiTuong,
            @RequestParam(required = false) String hanhDong,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return BaseResponse.ok(nhatKyService.search(maTaiKhoan, bangDoiTuong, hanhDong, tuNgay, denNgay, page, size));
    }
}