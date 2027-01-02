package com.ehealthcare.core.danhmuc.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "loai_bao_hiem")
@Getter
@Setter
public class LoaiBaoHiem {

    @Id
    @Column(name = "ma_loai_bh")
    private String maLoaiBh;

    @Column(name = "ten_loai_bh")
    private String tenLoaiBh;

    /** false: bảo hiểm thương mại. */
    @Column(name = "la_bhyt")
    private boolean laBhyt;

    /** Trần chi trả mỗi lần khám, null là không áp trần. */
    @Column(name = "muc_tran")
    private BigDecimal mucTran;

    @Column(name = "mo_ta")
    private String moTa;
}
