package com.ehealthcare.core.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chuc_nang")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ChucNang {
    @Id
    @Column(name = "ma_chuc_nang", length = 30, nullable = false)
    private String maChucNang;

    @Column(name = "ten_chuc_nang", length = 100, nullable = false)
    private String tenChucNang;

    @Column(name = "module", length = 10, nullable = false)
    private String module;
}