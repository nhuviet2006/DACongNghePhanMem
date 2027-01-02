// TaiKhoanRepository.java
package com.ehealthcare.core.auth.repository;
import com.ehealthcare.core.auth.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, String>, JpaSpecificationExecutor<TaiKhoan> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);
    boolean existsByTenDangNhap(String tenDangNhap);
    boolean existsByMaNv(String maNv);

    @Query(value = "SELECT COALESCE(MAX(CAST(SUBSTRING(ma_tai_khoan FROM 3) AS INTEGER)), 0) " +
                   "FROM tai_khoan WHERE ma_tai_khoan ~ '^TK[0-9]+$'", nativeQuery = true)
    int findMaxAccountSequence();
}