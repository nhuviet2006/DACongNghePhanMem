package com.ehealthcare.core.danhmuc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ehealthcare.core.danhmuc.entity.ChiSoSucKhoe;

public interface ChiSoSucKhoeRepository extends JpaRepository<ChiSoSucKhoe, Long> {

    /** Lần đo mới nhất đứng đầu. */
    List<ChiSoSucKhoe> findByMaBnOrderByNgayDoDescMaChiSoDesc(String maBn);
}
