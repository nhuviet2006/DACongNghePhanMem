package com.ehealthcare.core.danhmuc.controller;

final class PhanTrang {

    private PhanTrang() {
    }

    static int trang(int trang) {
        return Math.max(trang, 1);
    }

    static int kichThuoc(int kichThuoc) {
        return Math.min(Math.max(kichThuoc, 1), 100);
    }
}
