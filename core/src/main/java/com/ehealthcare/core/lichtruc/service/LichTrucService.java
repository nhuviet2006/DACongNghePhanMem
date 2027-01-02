package com.ehealthcare.core.lichtruc.service;

import com.ehealthcare.core.auth.security.CurrentUser;
import com.ehealthcare.core.auth.service.NhatKyService;
import com.ehealthcare.core.common.RequestUtils;
import com.ehealthcare.core.exception.BusinessException;
import com.ehealthcare.core.lichtruc.dto.*;
import com.ehealthcare.core.lichtruc.entity.CaTruc;
import com.ehealthcare.core.lichtruc.entity.LoaiCa;
import com.ehealthcare.core.lichtruc.entity.TrangThaiCaTruc;
import com.ehealthcare.core.lichtruc.repository.CaTrucRepository;
import com.ehealthcare.core.lichtruc.repository.LoaiCaRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LichTrucService {
    private static final DateTimeFormatter ID_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final LoaiCaRepository loaiCaRepository;
    private final CaTrucRepository caTrucRepository;
    private final NhatKyService nhatKyService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<LoaiCaResponse> listLoaiCa() {
        return loaiCaRepository.findAllByOrderByGioBatDauAsc()
                .stream()
                .map(LoaiCaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CaTrucResponse> searchCaTruc(LocalDate tuNgay, LocalDate denNgay,
                                             String maBs, String maPhong,
                                             String maLoaiCa, TrangThaiCaTruc trangThai) {
        Specification<CaTruc> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (tuNgay != null) ps.add(cb.greaterThanOrEqualTo(root.get("ngayTruc"), tuNgay));
            if (denNgay != null) ps.add(cb.lessThanOrEqualTo(root.get("ngayTruc"), denNgay));
            if (maBs != null && !maBs.isBlank()) ps.add(cb.equal(root.get("maBs"), maBs.trim()));
            if (maPhong != null && !maPhong.isBlank()) ps.add(cb.equal(root.get("maPhong"), maPhong.trim()));
            if (maLoaiCa != null && !maLoaiCa.isBlank()) ps.add(cb.equal(root.get("maLoaiCa"), maLoaiCa.trim()));
            if (trangThai != null) ps.add(cb.equal(root.get("trangThai"), trangThai));
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Map<String, String> nvMap = loadNhanVienNames();
        Map<String, String> phongMap = loadPhongNames();
        Map<String, LoaiCa> loaiCaMap = new HashMap<>();
        loaiCaRepository.findAll().forEach(lc -> loaiCaMap.put(lc.getMaLoaiCa(), lc));

        return caTrucRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "ngayTruc", "maLoaiCa", "maPhong"))
                .stream()
                .map(ct -> toResponse(ct, nvMap.get(ct.getMaBs()), phongMap.get(ct.getMaPhong()), loaiCaMap.get(ct.getMaLoaiCa())))
                .toList();
    }

    @Transactional
    public CaTrucResponse createCaTruc(CreateCaTrucRequest req, CurrentUser actor, String ip) {
        String maBs = req.maBs().trim();
        String maPhong = req.maPhong().trim();
        String maLoaiCa = req.maLoaiCa().trim();

        validateExists("SELECT COUNT(*) FROM nhan_vien WHERE ma_nv = ?", maBs, "Không tìm thấy bác sĩ " + maBs);
        validateExists("SELECT COUNT(*) FROM phong_kham WHERE ma_phong = ?", maPhong, "Không tìm thấy phòng khám " + maPhong);
        LoaiCa loaiCa = loaiCaRepository.findById(maLoaiCa)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy loại ca " + maLoaiCa));

        if (caTrucRepository.existsByMaBsAndNgayTrucAndMaLoaiCaAndTrangThai(
                maBs, req.ngayTruc(), maLoaiCa, TrangThaiCaTruc.DA_XEP)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Bác sĩ " + maBs + " đã được xếp ca " + maLoaiCa + " ngày " + req.ngayTruc());
        }
        if (caTrucRepository.existsByNgayTrucAndMaLoaiCaAndMaPhong(
                req.ngayTruc(), maLoaiCa, maPhong)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Phòng " + maPhong + " đã có lịch trực ca " + maLoaiCa + " ngày " + req.ngayTruc());
        }

        // Khớp CHECK ck_ca_truc_ma: ^CT[0-9]{8}[A-Z]+-[A-Z0-9]+$
        String maCaTruc = "CT" + req.ngayTruc().format(ID_DATE_FMT) + maLoaiCa + "-" + maPhong;

        CaTruc ct = new CaTruc();
        ct.setMaCaTruc(maCaTruc);
        ct.setNgayTruc(req.ngayTruc());
        ct.setMaLoaiCa(maLoaiCa);
        ct.setMaPhong(maPhong);
        ct.setMaBs(maBs);
        ct.setTrangThai(TrangThaiCaTruc.DA_XEP);
        ct.setGhiChu(req.ghiChu());
        ct.setNguoiXep(actor.maTaiKhoan());
        ct.setNgayXep(RequestUtils.nowVn());
        caTrucRepository.save(ct);

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "ca_truc", maCaTruc, "THEM", null,
                Map.of("ma_bs", maBs, "ma_phong", maPhong, "ma_loai_ca", maLoaiCa, "ngay_truc", req.ngayTruc().toString()));

        return toResponse(ct, findHoTen(maBs), findTenPhong(maPhong), loaiCa);
    }

    @Transactional
    public CaTrucResponse chuyenPhong(String maCaTruc, ChuyenPhongRequest req, CurrentUser actor, String ip) {
        CaTruc ct = findByIdOrThrow(maCaTruc);
        if (ct.getTrangThai() == TrangThaiCaTruc.DA_HUY) {
            throw new BusinessException("Không thể điều chuyển phòng cho ca trực đã hủy");
        }

        String maPhongMoi = req.maPhongMoi().trim();
        if (ct.getMaPhong().equals(maPhongMoi)) {
            throw new BusinessException("Phòng mới trùng với phòng hiện tại");
        }
        validateExists("SELECT COUNT(*) FROM phong_kham WHERE ma_phong = ?", maPhongMoi, "Không tìm thấy phòng khám " + maPhongMoi);

        if (caTrucRepository.existsByNgayTrucAndMaLoaiCaAndMaPhongAndMaCaTrucNot(
                ct.getNgayTruc(), ct.getMaLoaiCa(), maPhongMoi, maCaTruc)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Phòng " + maPhongMoi + " đã có lịch trực ca " + ct.getMaLoaiCa() + " ngày " + ct.getNgayTruc());
        }

        String maPhongCu = ct.getMaPhong();
        ct.setMaPhong(maPhongMoi);
        if (req.lyDo() != null && !req.lyDo().isBlank()) {
            ct.setGhiChu(req.lyDo().trim());
        }
        caTrucRepository.save(ct);

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "ca_truc", maCaTruc, "CHUYEN_PHONG",
                Map.of("ma_phong", maPhongCu),
                Map.of("ma_phong", maPhongMoi, "ly_do", req.lyDo() == null ? "" : req.lyDo().trim()));

        LoaiCa loaiCa = loaiCaRepository.findById(ct.getMaLoaiCa()).orElse(null);
        return toResponse(ct, findHoTen(ct.getMaBs()), findTenPhong(maPhongMoi), loaiCa);
    }

    @Transactional
    public CaTrucResponse updateTrangThai(String maCaTruc, UpdateCaTrucRequest req, CurrentUser actor, String ip) {
        CaTruc ct = findByIdOrThrow(maCaTruc);
        String oldStatus = ct.getTrangThai().name();
        ct.setTrangThai(req.trangThai());
        if (req.ghiChu() != null) ct.setGhiChu(req.ghiChu().trim());
        caTrucRepository.save(ct);

        nhatKyService.ghiLog(actor.maTaiKhoan(), ip, "ca_truc", maCaTruc, "SUA",
                Map.of("trang_thai", oldStatus),
                Map.of("trang_thai", req.trangThai().name()));

        LoaiCa loaiCa = loaiCaRepository.findById(ct.getMaLoaiCa()).orElse(null);
        return toResponse(ct, findHoTen(ct.getMaBs()), findTenPhong(ct.getMaPhong()), loaiCa);
    }

    private CaTruc findByIdOrThrow(String maCaTruc) {
        return caTrucRepository.findById(maCaTruc)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy ca trực " + maCaTruc));
    }

    private void validateExists(String sql, String id, String errMsg) {
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        if (count == null || count == 0) throw new BusinessException(HttpStatus.NOT_FOUND, errMsg);
    }

    private String findHoTen(String maNv) {
        return jdbcTemplate.query("SELECT ho_ten FROM nhan_vien WHERE ma_nv = ?",
                (rs, rowNum) -> rs.getString("ho_ten"), maNv).stream().findFirst().orElse(null);
    }

    private String findTenPhong(String maPhong) {
        return jdbcTemplate.query("SELECT ten_phong FROM phong_kham WHERE ma_phong = ?",
                (rs, rowNum) -> rs.getString("ten_phong"), maPhong).stream().findFirst().orElse(null);
    }

    private Map<String, String> loadNhanVienNames() {
        Map<String, String> map = new HashMap<>();
        jdbcTemplate.query("SELECT ma_nv, ho_ten FROM nhan_vien",
                (org.springframework.jdbc.core.RowCallbackHandler) rs ->
                        map.put(rs.getString("ma_nv"), rs.getString("ho_ten")));
        return map;
    }

    private Map<String, String> loadPhongNames() {
        Map<String, String> map = new HashMap<>();
        jdbcTemplate.query("SELECT ma_phong, ten_phong FROM phong_kham",
                (org.springframework.jdbc.core.RowCallbackHandler) rs ->
                        map.put(rs.getString("ma_phong"), rs.getString("ten_phong")));
        return map;
    }

    private CaTrucResponse toResponse(CaTruc ct, String hoTenBs, String tenPhong, LoaiCa lc) {
        return new CaTrucResponse(
                ct.getMaCaTruc(), ct.getMaBs(), hoTenBs,
                ct.getMaPhong(), tenPhong, ct.getMaLoaiCa(),
                lc != null ? lc.getTenLoaiCa() : null,
                lc != null ? lc.getGioBatDau() : null,
                lc != null ? lc.getGioKetThuc() : null,
                ct.getNgayTruc(), ct.getTrangThai(),
                ct.getGhiChu(), ct.getNguoiXep(), ct.getNgayXep()
        );
    }
}