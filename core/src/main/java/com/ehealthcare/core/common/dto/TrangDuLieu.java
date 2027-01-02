package com.ehealthcare.core.common.dto;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** Một trang kết quả của danh sách. Trang đầu tiên là trang 1. */
public record TrangDuLieu<T>(List<T> noiDung, int trang, int kichThuoc, long tongSoDong, int tongSoTrang) {

    public static <E, T> TrangDuLieu<T> tu(Page<E> page, Function<E, T> chuyenDoi) {
        return new TrangDuLieu<>(page.getContent().stream().map(chuyenDoi).toList(),
                page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
