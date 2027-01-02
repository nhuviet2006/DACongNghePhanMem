package com.ehealthcare.core.danhmuc.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ehealthcare.core.danhmuc.entity.TheBaoHiem;
import com.ehealthcare.core.danhmuc.entity.TrangThaiSuDung;

public interface TheBaoHiemRepository extends JpaRepository<TheBaoHiem, String> {

    List<TheBaoHiem> findByMaBnOrderByNgayHetHanDesc(String maBn);

    List<TheBaoHiem> findByMaBnInAndMaLoaiBhAndTrangThai(Collection<String> maBns, String maLoaiBh, TrangThaiSuDung trangThai);

    Optional<TheBaoHiem> findByMaBnAndMaLoaiBhAndTrangThai(String maBn, String maLoaiBh, TrangThaiSuDung trangThai);
}
