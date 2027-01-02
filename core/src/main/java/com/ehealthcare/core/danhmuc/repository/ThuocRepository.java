package com.ehealthcare.core.danhmuc.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ehealthcare.core.danhmuc.entity.Thuoc;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

import jakarta.persistence.LockModeType;

public interface ThuocRepository extends JpaRepository<Thuoc, String> {

    @Query("""
            select t from Thuoc t
            where t.trangThai in :trangThais
              and (lower(t.maThuoc) like :mau or lower(t.tenThuoc) like :mau or lower(t.hoatChat) like :mau)
              and (:chiBhyt = false or t.thuocBhyt = true)
              and (:chiDuoiNguong = false or t.soLuongTon < t.nguongToiThieu)
            """)
    Page<Thuoc> timKiem(@Param("mau") String mau,
                        @Param("trangThais") Collection<TrangThaiSuDung> trangThais,
                        @Param("chiBhyt") boolean chiBhyt,
                        @Param("chiDuoiNguong") boolean chiDuoiNguong,
                        Pageable pageable);

    /** Khóa dòng thuốc đến hết giao dịch để 2 người cùng sửa tồn kho không ghi đè nhau. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Thuoc t where t.maThuoc = :maThuoc")
    Optional<Thuoc> timVaKhoa(@Param("maThuoc") String maThuoc);
}
