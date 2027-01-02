package com.ehealthcare.core.lichtruc.repository;

import com.ehealthcare.core.lichtruc.entity.LoaiCa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoaiCaRepository extends JpaRepository<LoaiCa, String> {
    List<LoaiCa> findAllByOrderByGioBatDauAsc();
}