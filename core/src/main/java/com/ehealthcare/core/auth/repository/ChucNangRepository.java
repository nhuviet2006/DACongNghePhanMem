// ChucNangRepository.java
package com.ehealthcare.core.auth.repository;
import com.ehealthcare.core.auth.entity.ChucNang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ChucNangRepository extends JpaRepository<ChucNang, String> {
    List<ChucNang> findAllByOrderByModuleAscMaChucNangAsc();
}