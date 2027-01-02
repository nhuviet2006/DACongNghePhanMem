package com.ehealthcare.core.danhmuc.repository;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ehealthcare.core.danhmuc.entity.BenhNhan;
import com.ehealthcare.core.danhmuc.entity.TrangThaiHoSo;

public interface BenhNhanRepository extends JpaRepository<BenhNhan, String> {

    boolean existsBySoCccd(String soCccd);

    boolean existsBySoCccdAndMaBnNot(String soCccd, String maBn);

    /** BR-BEN-02: tìm theo mã BN, họ tên, CCCD, SĐT hoặc số thẻ. mau có dạng %từ khóa viết thường%. */
    @Query("""
            select b from BenhNhan b
            where b.trangThai in :trangThais
              and (lower(b.hoTen) like :mau
                   or lower(b.maBn) like :mau
                   or b.soCccd like :mau
                   or b.sdt like :mau
                   or exists (select t.soThe from TheBaoHiem t where t.maBn = b.maBn and lower(t.soThe) like :mau))
            """)
    Page<BenhNhan> timKiem(@Param("mau") String mau,
                           @Param("trangThais") Collection<TrangThaiHoSo> trangThais,
                           Pageable pageable);
}
