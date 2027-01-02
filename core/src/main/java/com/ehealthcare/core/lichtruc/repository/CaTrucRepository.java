package com.ehealthcare.core.lichtruc.repository;

import com.ehealthcare.core.lichtruc.entity.CaTruc;
import com.ehealthcare.core.lichtruc.entity.TrangThaiCaTruc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;

public interface CaTrucRepository extends JpaRepository<CaTruc, String>, JpaSpecificationExecutor<CaTruc> {

    boolean existsByMaBsAndNgayTrucAndMaLoaiCaAndTrangThai(
            String maBs, LocalDate ngayTruc, String maLoaiCa, TrangThaiCaTruc trangThai);

    boolean existsByNgayTrucAndMaLoaiCaAndMaPhong(
            LocalDate ngayTruc, String maLoaiCa, String maPhong);

    boolean existsByNgayTrucAndMaLoaiCaAndMaPhongAndMaCaTrucNot(
            LocalDate ngayTruc, String maLoaiCa, String maPhong, String maCaTruc);
}