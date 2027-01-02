package com.ehealthcare.core.danhmuc.service;

import static com.ehealthcare.core.danhmuc.service.ChuoiUtil.gon;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ehealthcare.core.common.nhatky.BangNhatKy;
import com.ehealthcare.core.common.nhatky.NhatKyService;
import com.ehealthcare.core.danhmuc.dto.ChiSoSucKhoeRequest;
import com.ehealthcare.core.danhmuc.dto.ChiSoSucKhoeResponse;
import com.ehealthcare.core.danhmuc.dto.HoSoSucKhoeRequest;
import com.ehealthcare.core.danhmuc.dto.SucKhoeResponse;
import com.ehealthcare.core.danhmuc.entity.ChiSoSucKhoe;
import com.ehealthcare.core.danhmuc.entity.HoSoSucKhoe;
import com.ehealthcare.core.danhmuc.repository.ChiSoSucKhoeRepository;
import com.ehealthcare.core.danhmuc.repository.HoSoSucKhoeRepository;
import com.ehealthcare.core.exception.NghiepVuException;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

/** UC-BEN-02: thông tin sức khỏe nền và lịch sử đo sinh hiệu. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SucKhoeService {

    private final BenhNhanService benhNhanService;
    private final HoSoSucKhoeRepository hoSoRepo;
    private final ChiSoSucKhoeRepository chiSoRepo;
    private final NhatKyService nhatKy;
    private final EntityManager entityManager;
    private final JdbcClient jdbc;

    public SucKhoeResponse xem(String maBn) {
        benhNhanService.layBenhNhan(maBn);
        HoSoSucKhoe h = hoSoRepo.findById(maBn).orElse(null);
        List<ChiSoSucKhoeResponse> lichSu = chiSoRepo.findByMaBnOrderByNgayDoDescMaChiSoDesc(maBn).stream()
                .map(ChiSoSucKhoeResponse::tu)
                .toList();
        boolean canDoLai = lichSu.isEmpty()
                || lichSu.get(0).ngayDo().isBefore(LocalDate.now().minusYears(1));
        if (h == null) {
            return new SucKhoeResponse(maBn, false, null, null, null, null, null, true, lichSu);
        }
        return new SucKhoeResponse(maBn, true, h.getNhomMau(), h.getRh(), h.getTienSuDiUng(), h.getTienSuBenh(),
                h.getNgayCapNhat(), canDoLai, lichSu);
    }

    /** Lập hồ sơ nếu chưa có, có rồi thì cập nhật. */
    @Transactional
    public SucKhoeResponse luuThongTinNen(String maBn, HoSoSucKhoeRequest yeuCau) {
        benhNhanService.layBenhNhan(maBn);
        String cu = nhatKy.chup(BangNhatKy.HO_SO_SUC_KHOE, maBn);
        HoSoSucKhoe h = hoSoRepo.findById(maBn).orElseGet(() -> hoSoMoi(maBn));
        h.setNhomMau(gon(yeuCau.nhomMau()));
        h.setRh(gon(yeuCau.rh()));
        h.setTienSuDiUng(gon(yeuCau.tienSuDiUng()));
        h.setTienSuBenh(gon(yeuCau.tienSuBenh()));
        h.setNgayCapNhat(LocalDateTime.now());
        hoSoRepo.saveAndFlush(h);
        nhatKy.ghi(BangNhatKy.HO_SO_SUC_KHOE, maBn, cu == null ? "THEM" : "SUA", cu);
        return xem(maBn);
    }

    /** Mỗi lần đo là một dòng mới, không bao giờ ghi đè lần đo cũ (BR-BEN-03). */
    @Transactional
    public ChiSoSucKhoeResponse themLanDo(String maBn, ChiSoSucKhoeRequest yeuCau) {
        benhNhanService.layBenhNhan(maBn);
        String maPhieuKham = gon(yeuCau.maPhieuKham());
        if (maPhieuKham != null && !tonTai("SELECT 1 FROM phieu_kham WHERE ma_phieu_kham = :a AND ma_bn = :b", maPhieuKham, maBn)) {
            throw NghiepVuException.khongHopLe("Phiếu khám " + maPhieuKham + " không phải của bệnh nhân " + maBn);
        }
        String maNv = yeuCau.maNv().trim();
        if (!tonTai("SELECT 1 FROM nhan_vien WHERE ma_nv = :a AND trang_thai <> :b", maNv, "NGHI_VIEC")) {
            throw NghiepVuException.khongHopLe("Không tìm thấy nhân viên " + maNv);
        }
        if (!hoSoRepo.existsById(maBn)) {
            hoSoRepo.saveAndFlush(hoSoMoi(maBn));
            nhatKy.ghi(BangNhatKy.HO_SO_SUC_KHOE, maBn, "THEM", null);
        }

        ChiSoSucKhoe c = new ChiSoSucKhoe();
        c.setMaBn(maBn);
        c.setNgayDo(yeuCau.ngayDo() == null ? LocalDate.now() : yeuCau.ngayDo());
        c.setCanNang(yeuCau.canNang());
        c.setChieuCao(yeuCau.chieuCao());
        c.setNhipTim(yeuCau.nhipTim());
        c.setMaPhieuKham(maPhieuKham);
        c.setMaNv(maNv);
        c.setGhiChu(gon(yeuCau.ghiChu()));
        c = chiSoRepo.saveAndFlush(c);
        entityManager.refresh(c);           // đọc lại BMI do CSDL tính
        nhatKy.ghi(BangNhatKy.CHI_SO_SUC_KHOE, c.getMaChiSo(), "THEM", null);
        return ChiSoSucKhoeResponse.tu(c);
    }

    private HoSoSucKhoe hoSoMoi(String maBn) {
        HoSoSucKhoe h = new HoSoSucKhoe();
        h.setMaBn(maBn);
        return h;
    }

    private boolean tonTai(String sql, String a, String b) {
        return !jdbc.sql(sql).param("a", a).param("b", b).query((rs, i) -> rs.getInt(1)).list().isEmpty();
    }
}
