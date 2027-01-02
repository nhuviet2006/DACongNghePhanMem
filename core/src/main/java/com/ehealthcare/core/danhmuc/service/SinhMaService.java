package com.ehealthcare.core.danhmuc.service;

import java.time.LocalDate;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/** Sinh mã tự tăng theo Form 6 mục 4. Khóa đến hết giao dịch nên 2 người thêm cùng lúc không trùng mã. */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class SinhMaService {

    private final JdbcClient jdbc;

    /** BN[2 số năm][6 số], ví dụ BN26000123. */
    public String maBenhNhan(LocalDate ngay) {
        khoa("ma_bn");
        String tienTo = "BN%02d".formatted(ngay.getYear() % 100);
        int so = jdbc.sql("SELECT COALESCE(MAX(CAST(SUBSTRING(ma_bn FROM 5) AS integer)), 0) + 1 FROM benh_nhan WHERE ma_bn LIKE :mau")
                .param("mau", tienTo + "%")
                .query((rs, i) -> rs.getInt(1))
                .single();
        return tienTo + "%06d".formatted(so);
    }

    /** TH[5 số], ví dụ TH00125. */
    public String maThuoc() {
        khoa("ma_thuoc");
        int so = jdbc.sql("SELECT COALESCE(MAX(CAST(SUBSTRING(ma_thuoc FROM 3) AS integer)), 0) + 1 FROM thuoc")
                .query((rs, i) -> rs.getInt(1))
                .single();
        return "TH%05d".formatted(so);
    }

    private void khoa(String ten) {
        jdbc.sql("SELECT CAST(pg_advisory_xact_lock(hashtext(:ten)) AS text)")
                .param("ten", ten)
                .query((rs, i) -> rs.getString(1))
                .list();
    }
}
