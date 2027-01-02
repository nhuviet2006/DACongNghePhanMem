package com.ehealthcare.core.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class PhanQuyenId implements Serializable {
    @Column(name = "ma_vai_tro", length = 20, nullable = false)
    private String maVaiTro;

    @Column(name = "ma_chuc_nang", length = 30, nullable = false)
    private String maChucNang;
}