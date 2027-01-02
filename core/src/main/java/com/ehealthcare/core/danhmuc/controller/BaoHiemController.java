package com.ehealthcare.core.danhmuc.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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
import com.ehealthcare.core.danhmuc.dto.LoaiBaoHiemRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemCapNhatRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemResponse;
import com.ehealthcare.core.danhmuc.dto.TrangThaiSuDungRequest;
import com.ehealthcare.core.danhmuc.entity.LoaiBaoHiem;
import com.ehealthcare.core.danhmuc.service.BaoHiemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "3. Bảo hiểm", description = "MH-BN-03, UC-INS-01, UC-INS-02")
public class BaoHiemController {

    private final BaoHiemService service;

    @GetMapping("/loai-bao-hiem")
    @Operation(summary = "Danh sách loại bảo hiểm")
    public BaseResponse<List<LoaiBaoHiem>> danhSachLoai() {
        return BaseResponse.success(service.danhSachLoai());
    }

    @PostMapping("/loai-bao-hiem")
    @Operation(summary = "Thêm loại bảo hiểm")
    public BaseResponse<LoaiBaoHiem> themLoai(@Valid @RequestBody LoaiBaoHiemRequest yeuCau) {
        return BaseResponse.success(service.themLoai(yeuCau));
    }

    @PutMapping("/loai-bao-hiem/{maLoaiBh}")
    @Operation(summary = "Sửa tên, mức trần, mô tả của loại bảo hiểm")
    public BaseResponse<LoaiBaoHiem> suaLoai(@PathVariable String maLoaiBh, @Valid @RequestBody LoaiBaoHiemRequest yeuCau) {
        return BaseResponse.success(service.suaLoai(maLoaiBh, yeuCau));
    }

    @GetMapping("/benh-nhan/{maBn}/the-bao-hiem")
    @Operation(summary = "Các thẻ của một bệnh nhân")
    public BaseResponse<List<TheBaoHiemResponse>> danhSachThe(@PathVariable String maBn) {
        return BaseResponse.success(service.danhSachThe(maBn));
    }

    @PostMapping("/benh-nhan/{maBn}/the-bao-hiem")
    @Operation(summary = "Thêm thẻ, mức hưởng BHYT tự suy từ ký tự thứ 3")
    public BaseResponse<TheBaoHiemResponse> themThe(@PathVariable String maBn, @Valid @RequestBody TheBaoHiemRequest yeuCau) {
        return BaseResponse.success(service.themThe(maBn, yeuCau));
    }

    @GetMapping("/the-bao-hiem/{soThe}")
    @Operation(summary = "Kiểm tra hiệu lực thẻ tại một ngày, bỏ trống là hôm nay")
    public BaseResponse<TheBaoHiemResponse> kiemTra(
            @PathVariable String soThe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return BaseResponse.success(service.kiemTra(soThe, ngay));
    }

    @PutMapping("/the-bao-hiem/{soThe}")
    @Operation(summary = "Gia hạn hoặc sửa thẻ")
    public BaseResponse<TheBaoHiemResponse> suaThe(@PathVariable String soThe,
                                                   @Valid @RequestBody TheBaoHiemCapNhatRequest yeuCau) {
        return BaseResponse.success(service.suaThe(soThe, yeuCau));
    }

    @PatchMapping("/the-bao-hiem/{soThe}/trang-thai")
    @Operation(summary = "Ngừng (NGUNG) hoặc kích hoạt lại (DANG_DUNG) thẻ")
    public BaseResponse<TheBaoHiemResponse> doiTrangThaiThe(@PathVariable String soThe,
                                                            @Valid @RequestBody TrangThaiSuDungRequest yeuCau) {
        return BaseResponse.success(service.doiTrangThaiThe(soThe, yeuCau.trangThai()));
    }
}
