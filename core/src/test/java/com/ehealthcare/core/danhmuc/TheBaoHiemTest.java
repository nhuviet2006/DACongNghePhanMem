package com.ehealthcare.core.danhmuc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TinhTrangThe;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

/** Test quy tắc thẻ bảo hiểm, không cần CSDL. */
class TheBaoHiemTest {

    private TheBaoHiem the() {
        TheBaoHiem t = new TheBaoHiem();
        t.setNgayBatDau(LocalDate.of(2026, 1, 1));
        t.setNgayHetHan(LocalDate.of(2026, 12, 31));
        return t;
    }

    @Test
    void mucHuongSuyTuKyTuThuBa() {
        assertEquals(95, TheBaoHiem.mucHuongTheoSoThe("HT3790123456789"));
        assertEquals(80, TheBaoHiem.mucHuongTheoSoThe("DN4790000000112"));
        assertEquals(100, TheBaoHiem.mucHuongTheoSoThe("TE1790000000556"));
    }

    @Test
    void soTheBhytPhaiDu15KyTu() {
        assertTrue("HT3790123456789".matches(TheBaoHiem.MAU_SO_THE_BHYT));
        assertFalse("HT379012345".matches(TheBaoHiem.MAU_SO_THE_BHYT));
        assertFalse("HT9790123456789".matches(TheBaoHiem.MAU_SO_THE_BHYT));
    }

    @Test
    void theConHieuLucDenHetNgayCuoi() {
        assertEquals(TinhTrangThe.CHUA_HIEU_LUC, the().tinhTrang(LocalDate.of(2025, 12, 31)));
        assertEquals(TinhTrangThe.CON_HIEU_LUC, the().tinhTrang(LocalDate.of(2026, 1, 1)));
        assertEquals(TinhTrangThe.CON_HIEU_LUC, the().tinhTrang(LocalDate.of(2026, 12, 31)));
        assertEquals(TinhTrangThe.HET_HAN, the().tinhTrang(LocalDate.of(2027, 1, 1)));
    }

    @Test
    void theDaNgungThiLuonLaNgung() {
        TheBaoHiem t = the();
        t.setTrangThai(TrangThaiSuDung.NGUNG);
        assertEquals(TinhTrangThe.NGUNG, t.tinhTrang(LocalDate.of(2026, 6, 1)));
    }
}
