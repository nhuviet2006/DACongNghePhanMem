package com.ehealthcare.core.danhmuc.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Không có số lượng tồn: muốn đổi tồn kho phải qua nhập kho hoặc điều chỉnh để có nhật ký. */
public record ThuocRequest(
        @NotBlank(message = "Tên thuốc không được để trống")
        @Size(max = 150, message = "Tên thuốc tối đa 150 ký tự")
        String tenThuoc,

        @NotBlank(message = "Hoạt chất không được để trống")
        @Size(max = 150, message = "Hoạt chất tối đa 150 ký tự")
        String hoatChat,

        @Size(max = 50, message = "Nhóm thuốc tối đa 50 ký tự")
        String nhomThuoc,

        @NotBlank(message = "Hàm lượng không được để trống")
        @Size(max = 50, message = "Hàm lượng tối đa 50 ký tự")
        String hamLuong,

        @NotBlank(message = "Đơn vị tính không được để trống")
        @Size(max = 30, message = "Đơn vị tính tối đa 30 ký tự")
        String donViTinh,

        @NotNull(message = "Đơn giá không được để trống")
        @Positive(message = "Đơn giá phải lớn hơn 0")
        BigDecimal donGia,

        // 0 là thuốc ngoài danh mục BHYT
        @NotNull(message = "Tỷ lệ BHYT không được để trống")
        @Min(value = 0, message = "Tỷ lệ BHYT phải từ 0 đến 100")
        @Max(value = 100, message = "Tỷ lệ BHYT phải từ 0 đến 100")
        Integer tyLeBhyt,

        @NotNull(message = "Ngưỡng tồn tối thiểu không được để trống")
        @PositiveOrZero(message = "Ngưỡng tồn tối thiểu không được âm")
        Integer nguongToiThieu) {
}
