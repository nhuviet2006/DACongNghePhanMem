package com.ehealthcare.core.danhmuc.service;

import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.gon;
import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.mauTimKiem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ehealthcare.core.common.dto.TrangDuLieu;
import com.ehealthcare.core.common.nhatky.BangNhatKy;
import com.ehealthcare.core.common.nhatky.NhatKyService;
import com.ehealthcare.core.danhmuc.dto.BenhNhanChiTietResponse;
import com.ehealthcare.core.danhmuc.dto.BenhNhanRequest;
import com.ehealthcare.core.danhmuc.dto.BenhNhanResponse;
import com.ehealthcare.core.danhmuc.dto.LuotKhamResponse;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemResponse;
import com.ehealthcare.core.danhmuc.entity.BenhNhan;
import com.ehealthcare.core.danhmuc.entity.DoiTuongUuTien;
import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TrangThaiHoSo;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;
import com.ehealthcare.core.danhmuc.repository.BenhNhanRepository;
import com.ehealthcare.core.danhmuc.repository.TheBaoHiemRepository;
import com.ehealthcare.core.exception.NghiepVuException;

import lombok.RequiredArgsConstructor;

/** UC-BEN-01: hồ sơ hành chính và tra cứu bệnh nhân. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BenhNhanService {

    private static final String BHYT = "BHYT";

    private final BenhNhanRepository benhNhanRepo;
    private final TheBaoHiemRepository theRepo;
    private final SinhMaService sinhMa;
    private final NhatKyService nhatKy;
    private final JdbcClient jdbc;

    public TrangDuLieu<BenhNhanResponse> timKiem(String tuKhoa, TrangThaiHoSo trangThai, int trang, int kichThuoc) {
        Set<TrangThaiHoSo> trangThais = trangThai == null ? EnumSet.allOf(TrangThaiHoSo.class) : EnumSet.of(trangThai);
        Page<BenhNhan> page = benhNhanRepo.timKiem(mauTimKiem(tuKhoa), trangThais,
                PageRequest.of(trang - 1, kichThuoc, Sort.by("maBn").descending()));

        // Lấy thẻ BHYT của cả trang trong 1 câu truy vấn
        List<String> maBns = page.getContent().stream().map(BenhNhan::getMaBn).toList();
        Map<String, TheBaoHiem> the = theRepo
                .findByMaBnInAndMaLoaiBhAndTrangThai(maBns, BHYT, TrangThaiSuDung.DANG_DUNG).stream()
                .collect(Collectors.toMap(TheBaoHiem::getMaBn, t -> t));
        return TrangDuLieu.tu(page, b -> BenhNhanResponse.tu(b, the.get(b.getMaBn())));
    }

    public BenhNhanChiTietResponse chiTiet(String maBn) {
        BenhNhan b = layBenhNhan(maBn);
        List<TheBaoHiemResponse> the = theRepo.findByMaBnOrderByNgayHetHanDesc(maBn).stream()
                .map(t -> TheBaoHiemResponse.tu(t, LocalDate.now()))
                .toList();
        return new BenhNhanChiTietResponse(thongTin(b), the, lichSuKham(maBn));
    }

    public List<LuotKhamResponse> lichSuKham(String maBn) {
        layBenhNhan(maBn);
        return jdbc.sql("""
                SELECT p.ma_phieu_kham, p.ngay_gio_kham, ck.ten_ck, nv.ho_ten, p.benh_chan_doan
                FROM phieu_kham p
                JOIN chuyen_khoa ck ON ck.ma_ck = p.ma_ck
                JOIN nhan_vien nv   ON nv.ma_nv = p.ma_bac_si
                WHERE p.ma_bn = :maBn AND p.trang_thai IN ('DA_HOAN_TAT', 'DA_THANH_TOAN')
                ORDER BY p.ngay_gio_kham DESC
                """)
                .param("maBn", maBn)
                .query((rs, i) -> new LuotKhamResponse(rs.getString("ma_phieu_kham"),
                        rs.getObject("ngay_gio_kham", LocalDateTime.class),
                        rs.getString("ten_ck"), rs.getString("ho_ten"), rs.getString("benh_chan_doan")))
                .list();
    }

    @Transactional
    public BenhNhanResponse them(BenhNhanRequest yeuCau) {
        String cccd = gon(yeuCau.soCccd());
        if (cccd != null && benhNhanRepo.existsBySoCccd(cccd)) {
            throw NghiepVuException.xungDot("Số CCCD " + cccd + " đã có trong hệ thống");
        }
        BenhNhan b = new BenhNhan();
        b.setMaBn(sinhMa.maBenhNhan(LocalDate.now()));
        ganDuLieu(b, yeuCau);
        b = benhNhanRepo.saveAndFlush(b);
        nhatKy.ghi(BangNhatKy.BENH_NHAN, b.getMaBn(), "THEM", null);
        return thongTin(b);
    }

    @Transactional
    public BenhNhanResponse sua(String maBn, BenhNhanRequest yeuCau) {
        BenhNhan b = layBenhNhan(maBn);
        String cccd = gon(yeuCau.soCccd());
        if (cccd != null && benhNhanRepo.existsBySoCccdAndMaBnNot(cccd, maBn)) {
            throw NghiepVuException.xungDot("Số CCCD " + cccd + " đã thuộc về bệnh nhân khác");
        }
        String cu = nhatKy.chup(BangNhatKy.BENH_NHAN, maBn);
        ganDuLieu(b, yeuCau);
        benhNhanRepo.saveAndFlush(b);
        nhatKy.ghi(BangNhatKy.BENH_NHAN, maBn, "SUA", cu);
        return thongTin(b);
    }

    /** Không có chức năng xóa: hồ sơ chỉ được khóa để giữ lịch sử khám (BR-BEN-01). */
    @Transactional
    public BenhNhanResponse doiTrangThai(String maBn, TrangThaiHoSo trangThai) {
        BenhNhan b = layBenhNhan(maBn);
        String cu = nhatKy.chup(BangNhatKy.BENH_NHAN, maBn);
        b.setTrangThai(trangThai);
        benhNhanRepo.saveAndFlush(b);
        nhatKy.ghi(BangNhatKy.BENH_NHAN, maBn, trangThai == TrangThaiHoSo.NGUNG ? "KHOA" : "MO_KHOA", cu);
        return thongTin(b);
    }

    public BenhNhan layBenhNhan(String maBn) {
        return benhNhanRepo.findById(maBn)
                .orElseThrow(() -> NghiepVuException.khongTimThay("Không tìm thấy bệnh nhân " + maBn));
    }

    private BenhNhanResponse thongTin(BenhNhan b) {
        return BenhNhanResponse.tu(b, theRepo
                .findByMaBnAndMaLoaiBhAndTrangThai(b.getMaBn(), BHYT, TrangThaiSuDung.DANG_DUNG).orElse(null));
    }

    private void ganDuLieu(BenhNhan b, BenhNhanRequest yeuCau) {
        b.setHoTen(yeuCau.hoTen().trim());
        b.setNgaySinh(yeuCau.ngaySinh());
        b.setGioiTinh(yeuCau.gioiTinh());
        b.setSoCccd(gon(yeuCau.soCccd()));
        b.setSdt(yeuCau.sdt().trim());
        b.setDiaChi(gon(yeuCau.diaChi()));
        b.setDoiTuongUuTien(yeuCau.doiTuongUuTien() == null ? DoiTuongUuTien.KHONG : yeuCau.doiTuongUuTien());
    }
}
