package com.ehealthcare.core.danhmuc.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ehealthcare.core.common.dto.BaseResponse;
import com.ehealthcare.core.danhmuc.dto.ChiSoSucKhoeRequest;
import com.ehealthcare.core.danhmuc.dto.ChiSoSucKhoeResponse;
import com.ehealthcare.core.danhmuc.dto.HoSoSucKhoeRequest;
import com.ehealthcare.core.danhmuc.dto.SucKhoeResponse;
import com.ehealthcare.core.danhmuc.service.SucKhoeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/benh-nhan/{maBn}/suc-khoe")
@RequiredArgsConstructor
@Tag(name = "2. Hồ sơ sức khỏe", description = "MH-BN-02, UC-BEN-02")
public class SucKhoeController {

    private final SucKhoeService service;

    @GetMapping
    @Operation(summary = "Thông tin nền và lịch sử đo sinh hiệu")
    public BaseResponse<SucKhoeResponse> xem(@PathVariable String maBn) {
        return BaseResponse.success(service.xem(maBn));
    }

    @PutMapping
    @Operation(summary = "Lập hoặc cập nhật nhóm máu, dị ứng, tiền sử bệnh")
    public BaseResponse<SucKhoeResponse> luuThongTinNen(@PathVariable String maBn,
                                                        @Valid @RequestBody HoSoSucKhoeRequest yeuCau) {
        return BaseResponse.success(service.luuThongTinNen(maBn, yeuCau));
    }

    @PostMapping("/lan-do")
    @Operation(summary = "Thêm một lần đo mới, không ghi đè lần cũ")
    public BaseResponse<ChiSoSucKhoeResponse> themLanDo(@PathVariable String maBn,
                                                        @Valid @RequestBody ChiSoSucKhoeRequest yeuCau) {
        return BaseResponse.success(service.themLanDo(maBn, yeuCau));
    }
}
