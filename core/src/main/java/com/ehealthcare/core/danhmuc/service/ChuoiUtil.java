package com.ehealthcare.core.danhmuc.service;

final class ChuoiUtil {

    private ChuoiUtil() {
    }

    /** Cắt khoảng trắng thừa, chuỗi rỗng thì trả về null để lưu NULL vào CSDL. */
    static String gon(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** Từ khóa người dùng nhập thành mẫu LIKE viết thường. */
    static String mauTimKiem(String tuKhoa) {
        return tuKhoa == null ? "%" : "%" + tuKhoa.trim().toLowerCase() + "%";
    }
}
