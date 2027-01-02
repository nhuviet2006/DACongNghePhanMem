// PhanQuyenRepository.java
package com.ehealthcare.core.auth.repository;
import com.ehealthcare.core.auth.entity.PhanQuyen;
import com.ehealthcare.core.auth.entity.PhanQuyenId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PhanQuyenRepository extends JpaRepository<PhanQuyen, PhanQuyenId> {
    List<PhanQuyen> findByIdMaVaiTroOrderByIdMaChucNangAsc(String maVaiTro);
}