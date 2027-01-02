// NhatKyRepository.java
package com.ehealthcare.core.auth.repository;
import com.ehealthcare.core.auth.entity.NhatKy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface NhatKyRepository extends JpaRepository<NhatKy, Long>, JpaSpecificationExecutor<NhatKy> {}