package com.ehealthcare.core.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "phan_quyen")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PhanQuyen {
    @EmbeddedId
    private PhanQuyenId id;

    @Column(name = "quyen_xem", nullable = false)
    private Boolean quyenXem = false;

    @Column(name = "quyen_sua", nullable = false)
    private Boolean quyenSua = false;
}