package com.ehealthcare.core.danhmuc.controller;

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
import com.ehealthcare.core.danhmuc.dto.DieuChinhTonRequest;
import com.ehealthcare.core.danhmuc.dto.NhapKhoRequest;
import com.ehealthcare.core.danhmuc.dto.ThuocRequest;
import com.ehealthcare.core.danhmuc.dto.ThuocResponse;
import com.ehealthcare.core.danhmuc.dto.TrangThaiSuDungRequest;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;
import com.ehealthcare.core.danhmuc.service.ThuocService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/thuoc")
@RequiredArgsConstructor
@Tag(name = "4. Thuốc và tồn kho", description = "MH-BN-04, UC-MED-01, UC-MED-02")
public class ThuocController {

    private final ThuocService service;

    @GetMapping
    @Operation(summary = "Tìm thuốc theo mã, tên, hoạt chất. chiDuoiNguong = true để xem cảnh báo tồn kho")
    public BaseResponse<TrangDuLieu<ThuocResponse>> timKiem(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) TrangThaiSuDung trangThai,
            @RequestParam(defaultValue = "false") boolean chiBhyt,
            @RequestParam(defaultValue = "false") boolean chiDuoiNguong,
            @RequestParam(defaultValue = "1") int trang,
            @RequestParam(defaultValue = "20") int kichThuoc) {
        return BaseResponse.success(service.timKiem(tuKhoa, trangThai, chiBhyt, chiDuoiNguong,
                PhanTrang.trang(trang), PhanTrang.kichThuoc(kichThuoc)));
    }

    @GetMapping("/{maThuoc}")
    @Operation(summary = "Chi tiết một thuốc")
    public BaseResponse<ThuocResponse> xem(@PathVariable String maThuoc) {
        return BaseResponse.success(service.xem(maThuoc));
    }

    @PostMapping
    @Operation(summary = "Thêm thuốc, mã tự sinh, tồn kho ban đầu bằng 0")
    public BaseResponse<ThuocResponse> them(@Valid @RequestBody ThuocRequest yeuCau) {
        return BaseResponse.success(service.them(yeuCau));
    }

    @PutMapping("/{maThuoc}")
    @Operation(summary = "Sửa thông tin, đơn giá, tỷ lệ BHYT")
    public BaseResponse<ThuocResponse> sua(@PathVariable String maThuoc, @Valid @RequestBody ThuocRequest yeuCau) {
        return BaseResponse.success(service.sua(maThuoc, yeuCau));
    }

    @PatchMapping("/{maThuoc}/trang-thai")
    @Operation(summary = "Ngừng (NGUNG) hoặc dùng lại (DANG_DUNG)")
    public BaseResponse<ThuocResponse> doiTrangThai(@PathVariable String maThuoc,
                                                    @Valid @RequestBody TrangThaiSuDungRequest yeuCau) {
        return BaseResponse.success(service.doiTrangThai(maThuoc, yeuCau.trangThai()));
    }

    @PostMapping("/{maThuoc}/nhap-kho")
    @Operation(summary = "Nhập kho, cộng dồn vào số lượng tồn")
    public BaseResponse<ThuocResponse> nhapKho(@PathVariable String maThuoc, @Valid @RequestBody NhapKhoRequest yeuCau) {
        return BaseResponse.success(service.nhapKho(maThuoc, yeuCau));
    }

    @PostMapping("/{maThuoc}/dieu-chinh-ton")
    @Operation(summary = "Điều chỉnh theo kiểm kê, bắt buộc có lý do")
    public BaseResponse<ThuocResponse> dieuChinhTon(@PathVariable String maThuoc,
                                                    @Valid @RequestBody DieuChinhTonRequest yeuCau) {
        return BaseResponse.success(service.dieuChinhTon(maThuoc, yeuCau));
    }
}
