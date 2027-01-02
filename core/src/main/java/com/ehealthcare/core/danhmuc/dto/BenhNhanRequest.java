package com.ehealthcare.core.danhmuc.dto;

import java.time.LocalDate;

import com.ehealthcare.core.danhmuc.entity.DoiTuongUuTien;
import com.ehealthcare.core.danhmuc.entity.GioiTinh;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BenhNhanRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String hoTen,

        @NotNull(message = "Ngày sinh không được để trống")
        @PastOrPresent(message = "Ngày sinh không được ở tương lai")
        LocalDate ngaySinh,

        @NotNull(message = "Giới tính không được để trống")
        GioiTinh gioiTinh,

        // Trẻ em có thể chưa có CCCD
        @Pattern(regexp = "^([0-9]{12})?$", message = "Số CCCD phải đủ 12 chữ số")
        String soCccd,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^(0[0-9]{9,10})?$", message = "Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số")
        String sdt,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        DoiTuongUuTien doiTuongUuTien) {
}
