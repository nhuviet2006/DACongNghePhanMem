package com.ehealthcare.core.danhmuc.service;

import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.gon;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ehealthcare.core.common.nhatky.BangNhatKy;
import com.ehealthcare.core.common.nhatky.NhatKyService;
import com.ehealthcare.core.danhmuc.dto.LoaiBaoHiemRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemCapNhatRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemRequest;
import com.ehealthcare.core.danhmuc.dto.TheBaoHiemResponse;
import com.ehealthcare.core.danhmuc.entity.LoaiBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TinhTrangThe;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;
import com.ehealthcare.core.danhmuc.repository.LoaiBaoHiemRepository;
import com.ehealthcare.core.danhmuc.repository.TheBaoHiemRepository;
import com.ehealthcare.core.exception.NghiepVuException;

import lombok.RequiredArgsConstructor;

/** UC-INS-01: loại bảo hiểm. UC-INS-02: thẻ bảo hiểm của bệnh nhân. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BaoHiemService {

    private final BenhNhanService benhNhanService;
    private final LoaiBaoHiemRepository loaiRepo;
    private final TheBaoHiemRepository theRepo;
    private final NhatKyService nhatKy;

    // ------------------------------------------------------------ Loại bảo hiểm

    public List<LoaiBaoHiem> danhSachLoai() {
        return loaiRepo.findAll(Sort.by("maLoaiBh"));
    }

    @Transactional
    public LoaiBaoHiem themLoai(LoaiBaoHiemRequest yeuCau) {
        if (loaiRepo.existsById(yeuCau.maLoaiBh())) {
            throw NghiepVuException.xungDot("Mã loại bảo hiểm " + yeuCau.maLoaiBh() + " đã tồn tại");
        }
        LoaiBaoHiem l = new LoaiBaoHiem();
        l.setMaLoaiBh(yeuCau.maLoaiBh());
        l.setLaBhyt(yeuCau.laBhyt());
        ganLoai(l, yeuCau);
        l = loaiRepo.saveAndFlush(l);
        nhatKy.ghi(BangNhatKy.LOAI_BAO_HIEM, l.getMaLoaiBh(), "THEM", null);
        return l;
    }

    @Transactional
    public LoaiBaoHiem suaLoai(String maLoaiBh, LoaiBaoHiemRequest yeuCau) {
        LoaiBaoHiem l = layLoai(maLoaiBh);
        String cu = nhatKy.chup(BangNhatKy.LOAI_BAO_HIEM, maLoaiBh);
        ganLoai(l, yeuCau);
        loaiRepo.saveAndFlush(l);
        nhatKy.ghi(BangNhatKy.LOAI_BAO_HIEM, maLoaiBh, "SUA", cu);
        return l;
    }

    // ------------------------------------------------------------ Thẻ bảo hiểm

    public List<TheBaoHiemResponse> danhSachThe(String maBn) {
        benhNhanService.layBenhNhan(maBn);
        return theRepo.findByMaBnOrderByNgayHetHanDesc(maBn).stream()
                .map(t -> TheBaoHiemResponse.tu(t, LocalDate.now()))
                .toList();
    }

    /** Kiểm tra thẻ tại một ngày. Kiosk và quầy thu ngân dùng chung hàm này để không tính khác nhau. */
    public TheBaoHiemResponse kiemTra(String soThe, LocalDate ngay) {
        return TheBaoHiemResponse.tu(layThe(soThe), ngay == null ? LocalDate.now() : ngay);
    }

    @Transactional
    public TheBaoHiemResponse themThe(String maBn, TheBaoHiemRequest yeuCau) {
        benhNhanService.layBenhNhan(maBn);
        String soThe = yeuCau.soThe().trim().toUpperCase();
        LoaiBaoHiem loai = layLoai(yeuCau.maLoaiBh());
        int mucHuong = tinhMucHuong(loai, soThe, yeuCau.mucHuong());
        kiemTraThoiHan(yeuCau.ngayBatDau(), yeuCau.ngayHetHan());

        Optional<TheBaoHiem> trung = theRepo.findById(soThe);
        if (trung.isPresent()) {
            throw NghiepVuException.xungDot(trung.get().getMaBn().equals(maBn)
                    ? "Bệnh nhân đã có thẻ " + soThe + ", hãy sửa thời hạn của thẻ này để gia hạn"
                    : "Số thẻ " + soThe + " đã thuộc về bệnh nhân khác");
        }
        nhuongCho(maBn, loai.getMaLoaiBh(), soThe);

        TheBaoHiem t = new TheBaoHiem();
        t.setSoThe(soThe);
        t.setMaBn(maBn);
        t.setMaLoaiBh(loai.getMaLoaiBh());
        t.setMucHuong(mucHuong);
        t.setNgayBatDau(yeuCau.ngayBatDau());
        t.setNgayHetHan(yeuCau.ngayHetHan());
        t.setNoiDkkcb(gon(yeuCau.noiDkkcb()));
        t.setDkTaiBenhVien(yeuCau.dkTaiBenhVien());
        t = theRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THE_BAO_HIEM, soThe, "THEM", null);
        return TheBaoHiemResponse.tu(t, LocalDate.now());
    }

    @Transactional
    public TheBaoHiemResponse suaThe(String soThe, TheBaoHiemCapNhatRequest yeuCau) {
        TheBaoHiem t = layThe(soThe);
        kiemTraThoiHan(yeuCau.ngayBatDau(), yeuCau.ngayHetHan());
        LoaiBaoHiem loai = layLoai(t.getMaLoaiBh());
        String cu = nhatKy.chup(BangNhatKy.THE_BAO_HIEM, soThe);
        if (!loai.isLaBhyt() && yeuCau.mucHuong() != null) {
            t.setMucHuong(yeuCau.mucHuong());
        }
        t.setNgayBatDau(yeuCau.ngayBatDau());
        t.setNgayHetHan(yeuCau.ngayHetHan());
        t.setNoiDkkcb(gon(yeuCau.noiDkkcb()));
        t.setDkTaiBenhVien(yeuCau.dkTaiBenhVien());
        theRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THE_BAO_HIEM, soThe, "SUA", cu);
        return TheBaoHiemResponse.tu(t, LocalDate.now());
    }

    @Transactional
    public TheBaoHiemResponse doiTrangThaiThe(String soThe, TrangThaiSuDung trangThai) {
        TheBaoHiem t = layThe(soThe);
        if (trangThai == TrangThaiSuDung.DANG_DUNG) {
            nhuongCho(t.getMaBn(), t.getMaLoaiBh(), soThe);
        }
        String cu = nhatKy.chup(BangNhatKy.THE_BAO_HIEM, soThe);
        t.setTrangThai(trangThai);
        theRepo.saveAndFlush(t);
        nhatKy.ghi(BangNhatKy.THE_BAO_HIEM, soThe, trangThai == TrangThaiSuDung.NGUNG ? "NGUNG" : "KICH_HOAT", cu);
        return TheBaoHiemResponse.tu(t, LocalDate.now());
    }

    /**
     * BR-INS-02: mỗi bệnh nhân chỉ có 1 thẻ đang dùng cho mỗi loại bảo hiểm.
     * Thẻ cũ đã hết hạn thì tự chuyển sang NGUNG, còn hạn thì bắt người dùng tự ngừng trước.
     */
    private void nhuongCho(String maBn, String maLoaiBh, String soTheMoi) {
        TheBaoHiem cu = theRepo.findByMaBnAndMaLoaiBhAndTrangThai(maBn, maLoaiBh, TrangThaiSuDung.DANG_DUNG).orElse(null);
        if (cu == null || cu.getSoThe().equals(soTheMoi)) {
            return;
        }
        if (cu.tinhTrang(LocalDate.now()) != TinhTrangThe.HET_HAN) {
            throw NghiepVuException.xungDot("Bệnh nhân đang dùng thẻ " + cu.getSoThe() + " cùng loại, hãy ngừng thẻ cũ trước");
        }
        String truoc = nhatKy.chup(BangNhatKy.THE_BAO_HIEM, cu.getSoThe());
        cu.setTrangThai(TrangThaiSuDung.NGUNG);
        theRepo.saveAndFlush(cu);
        nhatKy.ghi(BangNhatKy.THE_BAO_HIEM, cu.getSoThe(), "NGUNG", truoc, Map.of("ly_do", "Thẻ hết hạn, thay bằng thẻ " + soTheMoi));
    }

    private int tinhMucHuong(LoaiBaoHiem loai, String soThe, Integer mucHuongNhap) {
        if (loai.isLaBhyt()) {
            if (!soThe.matches(TheBaoHiem.MAU_SO_THE_BHYT)) {
                throw NghiepVuException.khongHopLe("Số thẻ BHYT phải đủ 15 ký tự: 2 chữ cái, 1 số từ 1 đến 5, rồi 12 chữ số");
            }
            return TheBaoHiem.mucHuongTheoSoThe(soThe);
        }
        if (mucHuongNhap == null) {
            throw NghiepVuException.khongHopLe("Bảo hiểm thương mại phải nhập mức hưởng");
        }
        return mucHuongNhap;
    }

    private void kiemTraThoiHan(LocalDate batDau, LocalDate hetHan) {
        if (!hetHan.isAfter(batDau)) {
            throw NghiepVuException.khongHopLe("Ngày hết hạn phải sau ngày bắt đầu");
        }
    }

    private LoaiBaoHiem layLoai(String maLoaiBh) {
        return loaiRepo.findById(maLoaiBh)
                .orElseThrow(() -> NghiepVuException.khongTimThay("Không tìm thấy loại bảo hiểm " + maLoaiBh));
    }

    private TheBaoHiem layThe(String soThe) {
        return theRepo.findById(soThe)
                .orElseThrow(() -> NghiepVuException.khongTimThay("Không tìm thấy thẻ bảo hiểm " + soThe));
    }

    private void ganLoai(LoaiBaoHiem l, LoaiBaoHiemRequest yeuCau) {
        l.setTenLoaiBh(yeuCau.tenLoaiBh().trim());
        l.setMucTran(yeuCau.mucTran());
        l.setMoTa(gon(yeuCau.moTa()));
    }
}
