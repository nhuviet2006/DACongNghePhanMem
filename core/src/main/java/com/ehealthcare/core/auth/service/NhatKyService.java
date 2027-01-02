package com.ehealthcare.core.auth.service;

import com.ehealthcare.core.auth.dto.NhatKyResponse;
import com.ehealthcare.core.auth.entity.NhatKy;
import com.ehealthcare.core.auth.repository.NhatKyRepository;
import com.ehealthcare.core.common.PageResponse;
import com.ehealthcare.core.common.RequestUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NhatKyService {
    private final NhatKyRepository nhatKyRepository;

    @Transactional
    public void ghiLog(String maTaiKhoan, String diaChiIp, String bangDoiTuong,
                       String maDoiTuong, String hanhDong,
                       Map<String, Object> giaTriCu, Map<String, Object> giaTriMoi) {
        NhatKy log = new NhatKy();
        log.setMaTaiKhoan(maTaiKhoan);
        log.setThoiGian(RequestUtils.nowVn());
        log.setDiaChiIp(diaChiIp);
        log.setBangDoiTuong(bangDoiTuong);
        log.setMaDoiTuong(maDoiTuong);
        log.setHanhDong(hanhDong);
        log.setGiaTriCu(giaTriCu);
        log.setGiaTriMoi(giaTriMoi);
        nhatKyRepository.save(log);
    }

    @Transactional(readOnly = true)
    public PageResponse<NhatKyResponse> search(String maTaiKhoan, String bangDoiTuong,
                                               String hanhDong, LocalDate tuNgay, LocalDate denNgay,
                                               int page, int size) {
        // Dùng Specification để tránh lỗi kiểu NULL parameter trong PostgreSQL
        Specification<NhatKy> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (maTaiKhoan != null && !maTaiKhoan.isBlank()) {
                ps.add(cb.equal(root.get("maTaiKhoan"), maTaiKhoan.trim()));
            }
            if (bangDoiTuong != null && !bangDoiTuong.isBlank()) {
                ps.add(cb.equal(root.get("bangDoiTuong"), bangDoiTuong.trim()));
            }
            if (hanhDong != null && !hanhDong.isBlank()) {
                ps.add(cb.equal(root.get("hanhDong"), hanhDong.trim()));
            }
            if (tuNgay != null) {
                ps.add(cb.greaterThanOrEqualTo(root.get("thoiGian"), tuNgay.atStartOfDay()));
            }
            if (denNgay != null) {
                ps.add(cb.lessThan(root.get("thoiGian"), denNgay.plusDays(1).atStartOfDay()));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        Page<NhatKyResponse> result = nhatKyRepository
                .findAll(spec, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "thoiGian", "maLog")))
                .map(NhatKyResponse::from);
        return PageResponse.from(result);
    }
}