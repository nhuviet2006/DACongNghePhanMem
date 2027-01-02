package com.ehealthcare.core.danhmuc.service;

import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.gon;
import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.mauTimKiem;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ehealthcare.core.common.dto.TrangDuLieu;
import com.ehealthcare.core.common.nhatky.BangNhatKy;
import com.ehealthcare.core.common.nhatky.NhatKyService;
import com.ehealthcare.core.danhmuc.dto.DieuChinhTonRequest;
import com.ehealthcare.core.danhmuc.dto.NhapKhoRequest;
import com.ehealthcare.core.danhmuc.dto.ThuocRequest;
import com.ehealthcare.core.danhmuc.dto.ThuocResponse;
import com.ehealthcare.core.danhmuc.entity.Thuoc;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;
import com.ehealthcare.core.danhmuc.repository.ThuocRepository;
import com.ehealthcare.core.exception.NghiepVuException;

import lombok.RequiredArgsConstructor;

/** UC-MED-01: danh mục thuốc. UC-MED-02: nhập kho và điều chỉnh tồn kho. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThuocService {

    private final ThuocRepository thuocRepo;
    private final SinhMaService sinhMa;
    private final NhatKyService nhatKy;

    public TrangDuLieu<ThuocResponse> timKiem(String tuKhoa, TrangThaiSuDung trangThai, boolean chiBhyt,
                                              boolean chiDuoiNguong, int trang, int kichThuoc) {
        Set<TrangThaiSuDung> trangThais = trangThai == null ? EnumSet.allOf(TrangThaiSuDung.class) : EnumSet.of(trangThai);
        return TrangDuLieu.tu(thuocRepo.timKiem(mauTimKiem(tuKhoa), trangThais, chiBhyt, chiDuoiNguong,
                PageRequest.of(trang - 1, kichThuoc, Sort.by("maThuoc"))), ThuocResponse::tu);
    }

    public ThuocResponse xem(String maThuoc) {
        return ThuocResponse.tu(thuocRepo.findById(maThuoc).orElseThrow(() -> khongThay(maThuoc)));
    }

    /** Thuốc mới có tồn kho bằng 0, sau đó nhập kho để tăng. */
    @Transactional
    public ThuocResponse them(ThuocRequest yeuCau) {
        Thuoc t = new Thuoc();
        t.setMaThuoc(sinhMa.maThuoc());
        ganDuLieu(t, yeuCau);
        t = thuocRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THUOC, t.getMaThuoc(), "THEM", null);
        return ThuocResponse.tu(t);
    }

    /** Đổi đơn giá không ảnh hưởng hóa đơn cũ vì hóa đơn lưu giá riêng ở chi_tiet_hoa_don. */
    @Transactional
    public ThuocResponse sua(String maThuoc, ThuocRequest yeuCau) {
        Thuoc t = khoaThuoc(maThuoc);
        String cu = nhatKy.chup(BangNhatKy.THUOC, maThuoc);
        ganDuLieu(t, yeuCau);
        thuocRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THUOC, maThuoc, "SUA", cu);
        return ThuocResponse.tu(t);
    }

    /** Không có chức năng xóa: thuốc chỉ được ngừng dùng (BR-MED-01). */
    @Transactional
    public ThuocResponse doiTrangThai(String maThuoc, TrangThaiSuDung trangThai) {
        Thuoc t = khoaThuoc(maThuoc);
        String cu = nhatKy.chup(BangNhatKy.THUOC, maThuoc);
        t.setTrangThai(trangThai);
        thuocRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THUOC, maThuoc, trangThai == TrangThaiSuDung.NGUNG ? "NGUNG" : "KICH_HOAT", cu);
        return ThuocResponse.tu(t);
    }

    @Transactional
    public ThuocResponse nhapKho(String maThuoc, NhapKhoRequest yeuCau) {
        Thuoc t = khoaThuoc(maThuoc);
        if (t.getTrangThai() == TrangThaiSuDung.NGUNG) {
            throw NghiepVuException.khongHopLe("Thuốc " + maThuoc + " đã ngừng dùng, không thể nhập kho");
        }
        long tonMoi = (long) t.getSoLuongTon() + yeuCau.soLuong();
        if (tonMoi > Integer.MAX_VALUE) {
            throw NghiepVuException.khongHopLe("Số lượng nhập quá lớn");
        }
        Map<String, String> chungTu = new LinkedHashMap<>();
        chungTu.put("nha_cung_cap", yeuCau.nhaCungCap().trim());
        chungTu.put("so_luong_nhap", yeuCau.soLuong().toString());
        chungTu.put("don_gia_nhap", yeuCau.donGiaNhap().toPlainString());
        if (gon(yeuCau.ghiChu()) != null) {
            chungTu.put("ghi_chu", gon(yeuCau.ghiChu()));
        }
        return doiTon(t, (int) tonMoi, "NHAP_KHO", chungTu);
    }

    @Transactional
    public ThuocResponse dieuChinhTon(String maThuoc, DieuChinhTonRequest yeuCau) {
        Thuoc t = khoaThuoc(maThuoc);
        return doiTon(t, yeuCau.soLuongThucTe(), "DIEU_CHINH_TON", Map.of("ly_do", yeuCau.lyDo().trim()));
    }

    /**
     * Cho module thu ngân gọi khi cấp phát thuốc. Bắt buộc gọi bên trong một @Transactional
     * để trừ kho và cập nhật đơn cùng thành công hoặc cùng bị hủy.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void truTonKho(String maThuoc, int soLuong, String maPhieuKham) {
        if (soLuong <= 0) {
            throw NghiepVuException.khongHopLe("Số lượng xuất phải lớn hơn 0");
        }
        Thuoc t = khoaThuoc(maThuoc);
        if (t.getSoLuongTon() < soLuong) {
            throw NghiepVuException.xungDot(t.getTenThuoc() + " chỉ còn " + t.getSoLuongTon() + " " + t.getDonViTinh()
                    + ", không đủ " + soLuong);
        }
        doiTon(t, t.getSoLuongTon() - soLuong, "XUAT_KHO", Map.of("ma_phieu_kham", maPhieuKham));
    }

    private ThuocResponse doiTon(Thuoc t, int tonMoi, String hanhDong, Map<String, String> boSung) {
        String cu = nhatKy.chup(BangNhatKy.THUOC, t.getMaThuoc());
        t.setSoLuongTon(tonMoi);
        thuocRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THUOC, t.getMaThuoc(), hanhDong, cu, boSung);
        return ThuocResponse.tu(t);
    }

    private Thuoc khoaThuoc(String maThuoc) {
        return thuocRepo.timVaKhoa(maThuoc).orElseThrow(() -> khongThay(maThuoc));
    }

    private NghiepVuException khongThay(String maThuoc) {
        return NghiepVuException.khongTimThay("Không tìm thấy thuốc " + maThuoc);
    }

    private void ganDuLieu(Thuoc t, ThuocRequest yeuCau) {
        t.setTenThuoc(yeuCau.tenThuoc().trim());
        t.setHoatChat(yeuCau.hoatChat().trim());
        t.setNhomThuoc(gon(yeuCau.nhomThuoc()));
        t.setHamLuong(yeuCau.hamLuong().trim());
        t.setDonViTinh(yeuCau.donViTinh().trim());
        t.setDonGia(yeuCau.donGia());
        t.setThuocBhyt(yeuCau.tyLeBhyt() > 0);
        t.setTyLeBhyt(yeuCau.tyLeBhyt());
        t.setNguongToiThieu(yeuCau.nguongToiThieu());
    }
}
