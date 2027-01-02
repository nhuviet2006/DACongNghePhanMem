package com.ehealthcare.core.danhmuc.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ehealthcare.core.common.dto.BaseResponse;
import com.ehealthcare.core.common.dto.TrangDuLieu;
import com.ehealthcare.core.danhmuc.dto.BenhNhanChiTietResponse;
import com.ehealthcare.core.danhmuc.dto.BenhNhanRequest;
import com.ehealthcare.core.danhmuc.dto.BenhNhanResponse;
import com.ehealthcare.core.danhmuc.dto.LuotKhamResponse;
import com.ehealthcare.core.danhmuc.dto.TrangThaiHoSoRequest;
import com.ehealthcare.core.danhmuc.entity.TrangThaiHoSo;
import com.ehealthcare.core.danhmuc.service.BenhNhanService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/benh-nhan")
@RequiredArgsConstructor
@Tag(name = "1. Bệnh nhân", description = "MH-BN-01, UC-BEN-01")
public class BenhNhanController {

    private final BenhNhanService service;

    @GetMapping
    @Operation(summary = "Tìm bệnh nhân theo mã BN, họ tên, CCCD, SĐT hoặc số thẻ bảo hiểm")
    public BaseResponse<TrangDuLieu<BenhNhanResponse>> timKiem(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) TrangThaiHoSo trangThai,
            @RequestParam(defaultValue = "1") int trang,
            @RequestParam(defaultValue = "20") int kichThuoc) {
        return BaseResponse.success(service.timKiem(tuKhoa, trangThai, PhanTrang.trang(trang), PhanTrang.kichThuoc(kichThuoc)));
    }

    @GetMapping("/{maBn}")
    @Operation(summary = "Chi tiết: hành chính, thẻ bảo hiểm, lịch sử khám")
    public BaseResponse<BenhNhanChiTietResponse> chiTiet(@PathVariable String maBn) {
        return BaseResponse.success(service.chiTiet(maBn));
    }

    @GetMapping("/{maBn}/lich-su-kham")
    @Operation(summary = "Các lượt khám đã hoàn tất, mới nhất trước")
    public BaseResponse<List<LuotKhamResponse>> lichSuKham(@PathVariable String maBn) {
        return BaseResponse.success(service.lichSuKham(maBn));
    }

    @PostMapping
    @Operation(summary = "Thêm bệnh nhân, mã BN tự sinh")
    public BaseResponse<BenhNhanResponse> them(@Valid @RequestBody BenhNhanRequest yeuCau) {
        return BaseResponse.success(service.them(yeuCau));
    }

    @PutMapping("/{maBn}")
    @Operation(summary = "Sửa thông tin hành chính")
    public BaseResponse<BenhNhanResponse> sua(@PathVariable String maBn, @Valid @RequestBody BenhNhanRequest yeuCau) {
        return BaseResponse.success(service.sua(maBn, yeuCau));
    }

    @PatchMapping("/{maBn}/trang-thai")
    @Operation(summary = "Khóa (NGUNG) hoặc mở lại (HOAT_DONG) hồ sơ")
    public BaseResponse<BenhNhanResponse> doiTrangThai(@PathVariable String maBn,
                                                       @Valid @RequestBody TrangThaiHoSoRequest yeuCau) {
        return BaseResponse.success(service.doiTrangThai(maBn, yeuCau.trangThai()));
    }
}
