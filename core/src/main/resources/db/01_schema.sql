/*
   eHealthCare - HỆ THỐNG KHÁM BỆNH & PHÁT THUỐC
   File 01_schema.sql : tạo 21 bảng, ràng buộc, chỉ mục, trigger
   Hệ quản trị CSDL   : PostgreSQL 14 trở lên (đã chạy thử trên PostgreSQL 16)
   Nhóm 02 - Lớp 69CS1 - Form 7, mục 24 (Tuấn, Quân)
   ---------------------------------------------------------------------
 
   QUY ƯỚC ĐẶT TÊN
     Form 5 viết camelCase, PostgreSQL tự đổi tên không có dấu nháy thành chữ
     thường, nên CSDL dùng snake_case, ánh xạ 1-1 với Form 5:
          SoThuTu -> so_thu_tu      maBN -> ma_bn      soLuongTon -> so_luong_ton
     Spring Boot tự nối soLuongTon -> so_luong_ton. Các tên có chữ viết tắt
     (maBN, maNV, maCK, maHD, soCCCD...) cần ghi rõ, ví dụ @Column(name = "ma_bn").
     Tiền tố ràng buộc: pk_ khóa chính, fk_ khóa ngoại, uq_ duy nhất,
                        ck_ kiểm tra miền giá trị, ix_ chỉ mục, trg_ trigger.

   CHUYỂN KIỂU DỮ LIỆU TỪ FORM 5
     NVARCHAR -> VARCHAR (CSDL UTF8)      BIT      -> BOOLEAN
     NVARCHAR(MAX) chứa JSON -> JSONB     DATETIME -> TIMESTAMP
     IDENTITY -> GENERATED ALWAYS AS IDENTITY

   THAY ĐỔI SO VỚI FORM 5 (tìm chữ [BỔ SUNG], [SỬA], [BỎ] trong file)
     [BỎ]      thuoc.han_dung          : nhóm chốt chỉ quản lý tồn tổng
     [BỔ SUNG] thuoc.nhom_thuoc        : để cảnh báo dị ứng ở MH-PK-02
     [BỔ SUNG] tai_khoan.khoa_den      : khóa tạm 15 phút (NFR-SEC-02)
     [BỔ SUNG] nhat_ky.dia_chi_ip      : BR-AUT-09 yêu cầu ghi địa chỉ IP
     [BỔ SUNG] loai_ca.trang_thai, loai_ca.ghi_chu      : có trên MH-QT-05
     [BỔ SUNG] so_thu_tu.muc_uu_tien   : lưu đồ cấp số, gọi số ở Form 6
     [BỔ SUNG] phieu_kham.loi_dan, phieu_kham.ngay_tai_kham : có trên MH-PK-02
     [BỔ SUNG] loai_bao_hiem.muc_tran  : công thức tính BHYT ở Form 2, Form 3
     [SỬA]     chi_tiet_hoa_don.ty_le_bh: INT thành NUMERIC(5,2) vì 95% x 50% = 47,5%
     [SỬA]     benh_nhan.ma_bn         : dạng BN26000123 theo Form 4 và giao diện mới
                                         (Form 5, Form 6 đang ghi BN202600123)
   ===================================================================== */

BEGIN;

DROP TABLE IF EXISTS
    chi_tiet_hoa_don, hoa_don, chi_so_suc_khoe, chi_tiet_don_thuoc, phieu_kham,
    so_thu_tu, ca_truc, the_bao_hiem, loai_bao_hiem, ho_so_suc_khoe, benh_nhan,
    thuoc, nhat_ky, tai_khoan, loai_ca, nhan_vien, phong_kham, chuyen_khoa,
    phan_quyen, chuc_nang, vai_tro
CASCADE;

/* =====================================================================
   NHÓM 1. QUẢN TRỊ HỆ THỐNG VÀ PHÂN QUYỀN
   ===================================================================== */

-- 1. VaiTro ------------------------------------------------------------
CREATE TABLE vai_tro (
    ma_vai_tro    VARCHAR(20)   NOT NULL,                -- ADMIN, QLKHOA, BACSI, DUOCSI
    ten_vai_tro   VARCHAR(100)  NOT NULL,
    mo_ta         VARCHAR(255),
    CONSTRAINT pk_vai_tro     PRIMARY KEY (ma_vai_tro),
    CONSTRAINT uq_vai_tro_ten UNIQUE (ten_vai_tro),
    CONSTRAINT ck_vai_tro_ma  CHECK (ma_vai_tro IN ('ADMIN', 'QLKHOA', 'BACSI', 'DUOCSI'))
);

-- 2. ChucNang ----------------------------------------------------------
CREATE TABLE chuc_nang (
    ma_chuc_nang  VARCHAR(30)   NOT NULL,                -- VD: CN_CAP_STT
    ten_chuc_nang VARCHAR(100)  NOT NULL,
    module        VARCHAR(10)   NOT NULL,                -- phân hệ
    CONSTRAINT pk_chuc_nang        PRIMARY KEY (ma_chuc_nang),
    CONSTRAINT ck_chuc_nang_module CHECK (module IN ('KS', 'PK', 'TN', 'QT', 'BN'))
);

-- 3. PhanQuyen (bảng trung gian N-N giữa VaiTro và ChucNang) -----------
CREATE TABLE phan_quyen (
    ma_vai_tro    VARCHAR(20)   NOT NULL,
    ma_chuc_nang  VARCHAR(30)   NOT NULL,
    quyen_xem     BOOLEAN       NOT NULL DEFAULT FALSE,
    quyen_sua     BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_phan_quyen           PRIMARY KEY (ma_vai_tro, ma_chuc_nang),
    CONSTRAINT fk_phan_quyen_vai_tro   FOREIGN KEY (ma_vai_tro)   REFERENCES vai_tro (ma_vai_tro),
    CONSTRAINT fk_phan_quyen_chuc_nang FOREIGN KEY (ma_chuc_nang) REFERENCES chuc_nang (ma_chuc_nang),
    -- Có quyền sửa thì phải có quyền xem
    CONSTRAINT ck_phan_quyen_sua_xem   CHECK (quyen_xem OR NOT quyen_sua),
    -- MH-QT-02: không được bỏ quyền CN_PHAN_QUYEN của ADMIN
    CONSTRAINT ck_phan_quyen_admin     CHECK (NOT (ma_vai_tro = 'ADMIN' AND ma_chuc_nang = 'CN_PHAN_QUYEN')
                                              OR quyen_sua)
);

/* =====================================================================
   NHÓM 2. DANH MỤC CƠ SỞ, NHÂN SỰ VÀ LỊCH TRỰC
   ===================================================================== */

-- 6. ChuyenKhoa --------------------------------------------------------
CREATE TABLE chuyen_khoa (
    ma_ck         VARCHAR(15)   NOT NULL,                -- NOI, NHI, TMH, RHM, MAT, DAL, TIM
    ten_ck        VARCHAR(100)  NOT NULL,
    mo_ta         VARCHAR(255),
    phi_kham      NUMERIC(12,2) NOT NULL,                -- đơn giá khám niêm yết (VNĐ)
    trang_thai    VARCHAR(20)   NOT NULL DEFAULT 'HOAT_DONG',
    ngay_tao      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_chuyen_khoa            PRIMARY KEY (ma_ck),
    CONSTRAINT uq_chuyen_khoa_ten        UNIQUE (ten_ck),
    CONSTRAINT ck_chuyen_khoa_ma         CHECK (ma_ck ~ '^[A-Z]{2,5}$'),     -- Form 6, mục 4
    CONSTRAINT ck_chuyen_khoa_phi        CHECK (phi_kham >= 0),
    CONSTRAINT ck_chuyen_khoa_trang_thai CHECK (trang_thai IN ('HOAT_DONG', 'NGUNG'))
);

-- 7. PhongKham ---------------------------------------------------------
CREATE TABLE phong_kham (
    ma_phong           VARCHAR(15)  NOT NULL,            -- VD: P101
    ten_phong          VARCHAR(100) NOT NULL,
    tang               INTEGER      NOT NULL,
    toa_nha            VARCHAR(50)  NOT NULL,
    ma_ck              VARCHAR(15)  NOT NULL,
    suc_chua_ca        INTEGER      NOT NULL,            -- số lượt tối đa trong 1 ca
    thoi_gian_kham_tb  INTEGER      NOT NULL,            -- phút/lượt, để tính giờ chờ dự kiến
    trang_thai         VARCHAR(20)  NOT NULL DEFAULT 'HOAT_DONG',
    CONSTRAINT pk_phong_kham             PRIMARY KEY (ma_phong),
    CONSTRAINT fk_phong_kham_chuyen_khoa FOREIGN KEY (ma_ck) REFERENCES chuyen_khoa (ma_ck),
    CONSTRAINT ck_phong_kham_suc_chua    CHECK (suc_chua_ca > 0),
    CONSTRAINT ck_phong_kham_thoi_gian   CHECK (thoi_gian_kham_tb > 0),
    CONSTRAINT ck_phong_kham_trang_thai  CHECK (trang_thai IN ('HOAT_DONG', 'NGUNG'))
);

-- 8. NhanVien ----------------------------------------------------------
CREATE TABLE nhan_vien (
    ma_nv         VARCHAR(20)   NOT NULL,                -- [Loại][YY][3 số], VD: BS21012
    ho_ten        VARCHAR(100)  NOT NULL,
    loai_nv       VARCHAR(10)   NOT NULL,                -- BS bác sĩ, DS dược sĩ, QL quản lý, QT quản trị
    hoc_vi        VARCHAR(50),
    ma_ck         VARCHAR(15),                           -- bắt buộc với bác sĩ
    so_chung_chi  VARCHAR(30),                           -- bắt buộc với bác sĩ, dược sĩ
    sdt           VARCHAR(15)   NOT NULL,
    email         VARCHAR(100),
    trang_thai    VARCHAR(20)   NOT NULL DEFAULT 'DANG_LAM',
    CONSTRAINT pk_nhan_vien             PRIMARY KEY (ma_nv),
    CONSTRAINT fk_nhan_vien_chuyen_khoa FOREIGN KEY (ma_ck) REFERENCES chuyen_khoa (ma_ck),
    CONSTRAINT uq_nhan_vien_chung_chi   UNIQUE (so_chung_chi),
    CONSTRAINT uq_nhan_vien_email       UNIQUE (email),
    CONSTRAINT ck_nhan_vien_loai        CHECK (loai_nv IN ('BS', 'DS', 'QL', 'QT')),
    CONSTRAINT ck_nhan_vien_ma          CHECK (ma_nv ~ '^(BS|DS|QL|QT)[0-9]{5}$' AND LEFT(ma_nv, 2) = loai_nv),
    CONSTRAINT ck_nhan_vien_bs_co_khoa  CHECK (loai_nv <> 'BS' OR ma_ck IS NOT NULL),
    CONSTRAINT ck_nhan_vien_co_cchn     CHECK (loai_nv NOT IN ('BS', 'DS') OR so_chung_chi IS NOT NULL),
    CONSTRAINT ck_nhan_vien_sdt         CHECK (sdt ~ '^0[0-9]{9,10}$'),
    CONSTRAINT ck_nhan_vien_trang_thai  CHECK (trang_thai IN ('DANG_LAM', 'NGHI_PHEP', 'NGHI_VIEC'))
);

-- 4. TaiKhoan (1-1 với NhanVien) ---------------------------------------
CREATE TABLE tai_khoan (
    ma_tai_khoan        VARCHAR(20)  NOT NULL,           -- VD: TK00001
    ten_dang_nhap       VARCHAR(50)  NOT NULL,
    mat_khau_bam        VARCHAR(255) NOT NULL,           -- chuỗi BCrypt, cost >= 10 (NFR-SEC-01)
    ma_nv               VARCHAR(20)  NOT NULL,
    ma_vai_tro          VARCHAR(20)  NOT NULL,
    trang_thai          VARCHAR(20)  NOT NULL DEFAULT 'HOAT_DONG',
    so_lan_sai          INTEGER      NOT NULL DEFAULT 0, -- đủ 5 lần liên tiếp thì khóa
    khoa_den            TIMESTAMP,                       -- [BỔ SUNG] hết khóa tạm 15 phút lúc nào
    lan_dang_nhap_cuoi  TIMESTAMP,
    ngay_tao            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tai_khoan            PRIMARY KEY (ma_tai_khoan),
    CONSTRAINT uq_tai_khoan_ten        UNIQUE (ten_dang_nhap),
    CONSTRAINT uq_tai_khoan_nv         UNIQUE (ma_nv),
    CONSTRAINT fk_tai_khoan_nhan_vien  FOREIGN KEY (ma_nv)      REFERENCES nhan_vien (ma_nv),
    CONSTRAINT fk_tai_khoan_vai_tro    FOREIGN KEY (ma_vai_tro) REFERENCES vai_tro (ma_vai_tro),
    -- Chặn lưu nhầm mật khẩu dạng đọc được
    CONSTRAINT ck_tai_khoan_bcrypt     CHECK (mat_khau_bam ~ '^\$2[aby]\$[0-9]{2}\$.{53}$'),
    CONSTRAINT ck_tai_khoan_so_lan_sai CHECK (so_lan_sai >= 0),
    CONSTRAINT ck_tai_khoan_trang_thai CHECK (trang_thai IN ('HOAT_DONG', 'BI_KHOA'))
);

-- 5. NhatKy (Audit Log, chỉ ghi thêm) ----------------------------------
CREATE TABLE nhat_ky (
    ma_log          BIGINT GENERATED ALWAYS AS IDENTITY,
    ma_tai_khoan    VARCHAR(20),                         -- NULL khi Kiosk hoặc hệ thống tự thực hiện
    thoi_gian       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dia_chi_ip      VARCHAR(45),                         -- [BỔ SUNG] đủ dài cho IPv6
    bang_doi_tuong  VARCHAR(50)  NOT NULL,               -- VD: hoa_don
    ma_doi_tuong    VARCHAR(30)  NOT NULL,               -- khóa chính của bản ghi bị tác động
    hanh_dong       VARCHAR(50)  NOT NULL,               -- VD: THEM, SUA, HUY_HOA_DON, KHOA_TK
    gia_tri_cu      JSONB,
    gia_tri_moi     JSONB,
    CONSTRAINT pk_nhat_ky           PRIMARY KEY (ma_log),
    CONSTRAINT fk_nhat_ky_tai_khoan FOREIGN KEY (ma_tai_khoan) REFERENCES tai_khoan (ma_tai_khoan)
);

-- 9. LoaiCa ------------------------------------------------------------
CREATE TABLE loai_ca (
    ma_loai_ca    VARCHAR(15)  NOT NULL,                 -- SA, CH, DE
    ten_loai_ca   VARCHAR(50)  NOT NULL,
    gio_bat_dau   TIME         NOT NULL,
    gio_ket_thuc  TIME         NOT NULL,
    qua_ngay      BOOLEAN      NOT NULL DEFAULT FALSE,   -- TRUE: kết thúc vào ngày hôm sau
    trang_thai    VARCHAR(20)  NOT NULL DEFAULT 'HOAT_DONG',  -- [BỔ SUNG]
    ghi_chu       VARCHAR(255),                          -- [BỔ SUNG]
    CONSTRAINT pk_loai_ca            PRIMARY KEY (ma_loai_ca),
    CONSTRAINT uq_loai_ca_ten        UNIQUE (ten_loai_ca),
    -- Ca trong ngày: kết thúc sau bắt đầu. Ca qua ngày: kết thúc trước bắt đầu
    CONSTRAINT ck_loai_ca_khung_gio  CHECK ((NOT qua_ngay AND gio_ket_thuc > gio_bat_dau)
                                         OR (qua_ngay     AND gio_ket_thuc < gio_bat_dau)),
    CONSTRAINT ck_loai_ca_trang_thai CHECK (trang_thai IN ('HOAT_DONG', 'NGUNG'))
);

-- 10. CaTruc -----------------------------------------------------------
CREATE TABLE ca_truc (
    ma_ca_truc    VARCHAR(25)  NOT NULL,                 -- CT[YYYYMMDD][Loại ca]-[Phòng]
    ngay_truc     DATE         NOT NULL,
    ma_loai_ca    VARCHAR(15)  NOT NULL,
    ma_phong      VARCHAR(15)  NOT NULL,
    ma_bs         VARCHAR(20)  NOT NULL,
    trang_thai    VARCHAR(20)  NOT NULL DEFAULT 'DA_XEP',
    ghi_chu       VARCHAR(255),
    nguoi_xep     VARCHAR(20)  NOT NULL,                 -- tài khoản lập lịch
    ngay_xep      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_ca_truc            PRIMARY KEY (ma_ca_truc),
    -- Mỗi phòng, mỗi ca trong ngày chỉ có 1 dòng phân công
    CONSTRAINT uq_ca_truc_o_lich     UNIQUE (ngay_truc, ma_loai_ca, ma_phong),
    CONSTRAINT fk_ca_truc_loai_ca    FOREIGN KEY (ma_loai_ca) REFERENCES loai_ca (ma_loai_ca),
    CONSTRAINT fk_ca_truc_phong_kham FOREIGN KEY (ma_phong)   REFERENCES phong_kham (ma_phong),
    CONSTRAINT fk_ca_truc_bac_si     FOREIGN KEY (ma_bs)      REFERENCES nhan_vien (ma_nv),
    CONSTRAINT fk_ca_truc_nguoi_xep  FOREIGN KEY (nguoi_xep)  REFERENCES tai_khoan (ma_tai_khoan),
    CONSTRAINT ck_ca_truc_ma         CHECK (ma_ca_truc ~ '^CT[0-9]{8}[A-Z]+-[A-Z0-9]+$'),
    CONSTRAINT ck_ca_truc_trang_thai CHECK (trang_thai IN ('DA_XEP', 'CAN_THAY_NGUOI', 'DA_HUY'))
);

-- BR-AUT-08: một bác sĩ không được trực 2 phòng trong cùng ngày, cùng ca
CREATE UNIQUE INDEX uq_ca_truc_bac_si_trung_ca
    ON ca_truc (ma_bs, ngay_truc, ma_loai_ca) WHERE trang_thai = 'DA_XEP';

/* =====================================================================
   NHÓM 3. BỆNH NHÂN VÀ HỒ SƠ SỨC KHỎE
   ===================================================================== */

-- 14. BenhNhan ---------------------------------------------------------
CREATE TABLE benh_nhan (
    ma_bn               VARCHAR(20)  NOT NULL,           -- [SỬA] BN[YY][6 số], VD: BN26000123
    ho_ten              VARCHAR(100) NOT NULL,
    ngay_sinh           DATE         NOT NULL,
    gioi_tinh           VARCHAR(10)  NOT NULL,
    so_cccd             VARCHAR(12),                     -- trẻ em có thể chưa có
    sdt                 VARCHAR(15)  NOT NULL,
    dia_chi             VARCHAR(255),
    doi_tuong_uu_tien   VARCHAR(25)  NOT NULL DEFAULT 'KHONG',  -- ưu tiên theo tuổi được tính từ ngay_sinh
    ngay_tao            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    trang_thai          VARCHAR(20)  NOT NULL DEFAULT 'HOAT_DONG',
    CONSTRAINT pk_benh_nhan            PRIMARY KEY (ma_bn),
    CONSTRAINT uq_benh_nhan_cccd       UNIQUE (so_cccd),
    CONSTRAINT ck_benh_nhan_ma         CHECK (ma_bn ~ '^BN[0-9]{8}$'),
    CONSTRAINT ck_benh_nhan_ngay_sinh  CHECK (ngay_sinh BETWEEN DATE '1900-01-01' AND CURRENT_DATE),
    CONSTRAINT ck_benh_nhan_gioi_tinh  CHECK (gioi_tinh IN ('NAM', 'NU')),
    CONSTRAINT ck_benh_nhan_cccd       CHECK (so_cccd ~ '^[0-9]{12}$'),
    CONSTRAINT ck_benh_nhan_sdt        CHECK (sdt ~ '^0[0-9]{9,10}$'),
    CONSTRAINT ck_benh_nhan_uu_tien    CHECK (doi_tuong_uu_tien IN ('KHONG', 'THAI_PHU', 'KHUYET_TAT', 'NGUOI_CO_CONG')),
    CONSTRAINT ck_benh_nhan_trang_thai CHECK (trang_thai IN ('HOAT_DONG', 'NGUNG'))
);

-- 15. HoSoSucKhoe (1-1 với BenhNhan) -----------------------------------
CREATE TABLE ho_so_suc_khoe (
    ma_bn            VARCHAR(20)  NOT NULL,              -- vừa là khóa chính vừa là khóa ngoại
    nhom_mau         VARCHAR(5),
    rh               CHAR(1),
    tien_su_di_ung   VARCHAR(500),
    tien_su_benh     VARCHAR(500),
    ngay_lap         DATE         NOT NULL DEFAULT CURRENT_DATE,
    ngay_cap_nhat    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_ho_so_suc_khoe           PRIMARY KEY (ma_bn),
    CONSTRAINT fk_ho_so_suc_khoe_benh_nhan FOREIGN KEY (ma_bn) REFERENCES benh_nhan (ma_bn),
    CONSTRAINT ck_ho_so_suc_khoe_nhom_mau  CHECK (nhom_mau IN ('A', 'B', 'AB', 'O')),
    CONSTRAINT ck_ho_so_suc_khoe_rh        CHECK (rh IN ('+', '-'))
);

/* =====================================================================
   NHÓM 4. BẢO HIỂM VÀ DANH MỤC THUỐC
   ===================================================================== */

-- 17. LoaiBaoHiem ------------------------------------------------------
CREATE TABLE loai_bao_hiem (
    ma_loai_bh    VARCHAR(15)   NOT NULL,                -- BHYT, BHTM
    ten_loai_bh   VARCHAR(100)  NOT NULL,
    la_bhyt       BOOLEAN       NOT NULL DEFAULT TRUE,   -- FALSE: bảo hiểm thương mại
    muc_tran      NUMERIC(14,2),                         -- [BỔ SUNG] trần chi trả mỗi lần khám, NULL = không áp trần
    mo_ta         VARCHAR(255),
    CONSTRAINT pk_loai_bao_hiem          PRIMARY KEY (ma_loai_bh),
    CONSTRAINT uq_loai_bao_hiem_ten      UNIQUE (ten_loai_bh),
    CONSTRAINT ck_loai_bao_hiem_muc_tran CHECK (muc_tran >= 0)
);

-- 18. TheBaoHiem -------------------------------------------------------
CREATE TABLE the_bao_hiem (
    so_the            VARCHAR(20)  NOT NULL,
    ma_bn             VARCHAR(20)  NOT NULL,
    ma_loai_bh        VARCHAR(15)  NOT NULL,
    muc_huong         INTEGER      NOT NULL,             -- % quỹ bảo hiểm chi trả
    ngay_bat_dau      DATE         NOT NULL,
    ngay_het_han      DATE         NOT NULL,
    noi_dkkcb         VARCHAR(150),                      -- nơi đăng ký khám chữa bệnh ban đầu
    dk_tai_benh_vien  BOOLEAN      NOT NULL DEFAULT FALSE,  -- TRUE: đúng tuyến
    trang_thai        VARCHAR(20)  NOT NULL DEFAULT 'DANG_DUNG',  -- thẻ hết hạn xét theo ngay_het_han
    CONSTRAINT pk_the_bao_hiem            PRIMARY KEY (so_the),
    CONSTRAINT fk_the_bao_hiem_benh_nhan  FOREIGN KEY (ma_bn)      REFERENCES benh_nhan (ma_bn),
    CONSTRAINT fk_the_bao_hiem_loai       FOREIGN KEY (ma_loai_bh) REFERENCES loai_bao_hiem (ma_loai_bh),
    CONSTRAINT ck_the_bao_hiem_muc_huong  CHECK (muc_huong BETWEEN 0 AND 100),
    CONSTRAINT ck_the_bao_hiem_thoi_han   CHECK (ngay_het_han > ngay_bat_dau),
    CONSTRAINT ck_the_bao_hiem_trang_thai CHECK (trang_thai IN ('DANG_DUNG', 'NGUNG')),
    -- Thẻ BHYT đủ 15 ký tự, mức hưởng suy từ ký tự thứ 3 (MH-BN-03, Form 6 mục 4)
    CONSTRAINT ck_the_bao_hiem_bhyt       CHECK (
        ma_loai_bh <> 'BHYT'
        OR (so_the ~ '^[A-Z]{2}[1-5][0-9]{12}$'
            AND muc_huong = CASE SUBSTRING(so_the FROM 3 FOR 1)
                                WHEN '3' THEN 95
                                WHEN '4' THEN 80
                                ELSE 100 END))
);

-- BR-INS-02: mỗi bệnh nhân tối đa 1 thẻ đang dùng cho mỗi loại bảo hiểm
CREATE UNIQUE INDEX uq_the_bao_hiem_dang_dung
    ON the_bao_hiem (ma_bn, ma_loai_bh) WHERE trang_thai = 'DANG_DUNG';

-- 19. Thuoc ------------------------------------------------------------
-- [BỎ] han_dung: nhóm chốt chỉ quản lý tồn tổng, không theo dõi lô và hạn dùng
CREATE TABLE thuoc (
    ma_thuoc          VARCHAR(20)   NOT NULL,            -- TH[5 số], VD: TH00125
    ten_thuoc         VARCHAR(150)  NOT NULL,
    hoat_chat         VARCHAR(150)  NOT NULL,
    nhom_thuoc        VARCHAR(50),                       -- [BỔ SUNG] VD: Penicillin, để dò dị ứng
    ham_luong         VARCHAR(50)   NOT NULL,
    don_vi_tinh       VARCHAR(30)   NOT NULL,
    don_gia           NUMERIC(12,2) NOT NULL,
    thuoc_bhyt        BOOLEAN       NOT NULL DEFAULT FALSE,
    ty_le_bhyt        INTEGER       NOT NULL DEFAULT 0,  -- % BHYT thanh toán riêng cho thuốc
    so_luong_ton      INTEGER       NOT NULL DEFAULT 0,
    nguong_toi_thieu  INTEGER       NOT NULL DEFAULT 10,
    trang_thai        VARCHAR(20)   NOT NULL DEFAULT 'DANG_DUNG',
    CONSTRAINT pk_thuoc            PRIMARY KEY (ma_thuoc),
    CONSTRAINT ck_thuoc_ma         CHECK (ma_thuoc ~ '^TH[0-9]{5}$'),
    CONSTRAINT ck_thuoc_don_gia    CHECK (don_gia >= 0),
    CONSTRAINT ck_thuoc_ty_le      CHECK (ty_le_bhyt BETWEEN 0 AND 100),
    -- Thuốc ngoài danh mục thì tỷ lệ phải bằng 0, thuốc trong danh mục phải lớn hơn 0
    CONSTRAINT ck_thuoc_bhyt       CHECK (thuoc_bhyt = (ty_le_bhyt > 0)),
    CONSTRAINT ck_thuoc_ton        CHECK (so_luong_ton >= 0),          -- tồn kho không được âm
    CONSTRAINT ck_thuoc_nguong     CHECK (nguong_toi_thieu >= 0),
    CONSTRAINT ck_thuoc_trang_thai CHECK (trang_thai IN ('DANG_DUNG', 'NGUNG'))
);

/* =====================================================================
   NHÓM 5. TIẾP ĐÓN KIOSK, KHÁM BỆNH VÀ KÊ ĐƠN
   ===================================================================== */

-- 11. SoThuTu ----------------------------------------------------------
CREATE TABLE so_thu_tu (
    ma_stt          VARCHAR(25)  NOT NULL,               -- STT[YYYYMMDD][Mã CK][3 số]
    so_hien_thi     VARCHAR(15)  NOT NULL,               -- VD: NOI-015
    so_nguyen       INTEGER      NOT NULL,               -- tăng theo chuyên khoa, về 1 mỗi ngày
    ngay_cap        DATE         NOT NULL DEFAULT CURRENT_DATE,
    gio_cap         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    trang_thai      VARCHAR(20)  NOT NULL DEFAULT 'CHO_KHAM',
    muc_uu_tien     VARCHAR(10)  NOT NULL DEFAULT 'THUONG',  -- [BỔ SUNG] chốt lúc cấp số
    so_lan_goi      INTEGER      NOT NULL DEFAULT 0,
    da_dang_ky_lai  BOOLEAN      NOT NULL DEFAULT FALSE,
    ma_qr           VARCHAR(100) NOT NULL,
    ma_bn           VARCHAR(20)  NOT NULL,
    ma_ca_truc      VARCHAR(25)  NOT NULL,
    ma_bac_si       VARCHAR(20)  NOT NULL,
    ma_ck           VARCHAR(15)  NOT NULL,
    ma_phong        VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_so_thu_tu             PRIMARY KEY (ma_stt),
    CONSTRAINT uq_so_thu_tu_qr          UNIQUE (ma_qr),
    -- BR-KIO-04: nhiều Kiosk cấp số cùng lúc cũng không thể trùng số
    CONSTRAINT uq_so_thu_tu_so          UNIQUE (ma_ck, ngay_cap, so_nguyen),
    CONSTRAINT fk_so_thu_tu_benh_nhan   FOREIGN KEY (ma_bn)      REFERENCES benh_nhan (ma_bn),
    CONSTRAINT fk_so_thu_tu_ca_truc     FOREIGN KEY (ma_ca_truc) REFERENCES ca_truc (ma_ca_truc),
    CONSTRAINT fk_so_thu_tu_bac_si      FOREIGN KEY (ma_bac_si)  REFERENCES nhan_vien (ma_nv),
    CONSTRAINT fk_so_thu_tu_chuyen_khoa FOREIGN KEY (ma_ck)      REFERENCES chuyen_khoa (ma_ck),
    CONSTRAINT fk_so_thu_tu_phong_kham  FOREIGN KEY (ma_phong)   REFERENCES phong_kham (ma_phong),
    CONSTRAINT ck_so_thu_tu_so_nguyen   CHECK (so_nguyen > 0),
    CONSTRAINT ck_so_thu_tu_hien_thi    CHECK (so_hien_thi = ma_ck || '-' || LPAD(so_nguyen::TEXT, GREATEST(3, LENGTH(so_nguyen::TEXT)), '0')),
    CONSTRAINT ck_so_thu_tu_so_lan_goi  CHECK (so_lan_goi BETWEEN 0 AND 3),     -- BR-CLI-03
    CONSTRAINT ck_so_thu_tu_uu_tien     CHECK (muc_uu_tien IN ('CAP_CUU', 'UU_TIEN', 'THUONG')),
    CONSTRAINT ck_so_thu_tu_trang_thai  CHECK (trang_thai IN ('CHO_KHAM', 'DANG_KHAM', 'DA_KHAM', 'BO_LUOT', 'DA_THANH_TOAN', 'HET_HIEU_LUC', 'DANG_GOI', 'DA_HUY' )),
    CONSTRAINT ck_so_thu_tu_goi_trang_thai CHECK (
    (trang_thai = 'CHO_KHAM' AND so_lan_goi = 0)
    OR (trang_thai = 'DANG_GOI' AND so_lan_goi BETWEEN 1 AND 3)
    OR (trang_thai = 'BO_LUOT'  AND so_lan_goi = 3)
    OR (trang_thai IN ('DANG_KHAM', 'DA_KHAM', 'DA_THANH_TOAN', 'HET_HIEU_LUC', 'DA_HUY'))
)
);

-- BR-CLI-03: mỗi bác sĩ tại một thời điểm chỉ khám 1 bệnh nhân
DROP INDEX IF EXISTS uq_so_thu_tu_mot_dang_kham;
CREATE UNIQUE INDEX uq_so_thu_tu_mot_dang_kham
    ON so_thu_tu (ma_bac_si, ngay_cap)
    WHERE trang_thai IN ('DANG_GOI', 'DANG_KHAM');

-- Form 6 mục 5.2: bệnh nhân không có 2 lượt chờ cùng chuyên khoa trong ngày
DROP INDEX IF EXISTS uq_so_thu_tu_luot_cho;
CREATE UNIQUE INDEX uq_so_thu_tu_luot_cho
    ON so_thu_tu (ma_bn, ma_ck, ngay_cap)
    WHERE trang_thai IN ('CHO_KHAM', 'DANG_GOI', 'DANG_KHAM');

-- 12. PhieuKham (1-1 với SoThuTu) --------------------------------------
CREATE TABLE phieu_kham (
    ma_phieu_kham   VARCHAR(25)  NOT NULL,               -- PK[YYMMDD][5 số]
    ngay_gio_kham   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    trieu_chung     VARCHAR(500),
    benh_chan_doan  VARCHAR(500),                        -- bắt buộc khi hoàn tất
    loi_dan         VARCHAR(500),                        -- [BỔ SUNG]
    ngay_tai_kham   DATE,                                -- [BỔ SUNG]
    trang_thai      VARCHAR(20)  NOT NULL DEFAULT 'DANG_LAP',
    ma_stt          VARCHAR(25)  NOT NULL,
    ma_bn           VARCHAR(20)  NOT NULL,
    ma_ca_truc      VARCHAR(25)  NOT NULL,
    ma_bac_si       VARCHAR(20)  NOT NULL,
    ma_ck           VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_phieu_kham             PRIMARY KEY (ma_phieu_kham),
    CONSTRAINT uq_phieu_kham_stt         UNIQUE (ma_stt),
    CONSTRAINT fk_phieu_kham_so_thu_tu   FOREIGN KEY (ma_stt)     REFERENCES so_thu_tu (ma_stt),
    CONSTRAINT fk_phieu_kham_benh_nhan   FOREIGN KEY (ma_bn)      REFERENCES benh_nhan (ma_bn),
    CONSTRAINT fk_phieu_kham_ca_truc     FOREIGN KEY (ma_ca_truc) REFERENCES ca_truc (ma_ca_truc),
    CONSTRAINT fk_phieu_kham_bac_si      FOREIGN KEY (ma_bac_si)  REFERENCES nhan_vien (ma_nv),
    CONSTRAINT fk_phieu_kham_chuyen_khoa FOREIGN KEY (ma_ck)      REFERENCES chuyen_khoa (ma_ck),
    CONSTRAINT ck_phieu_kham_ma          CHECK (ma_phieu_kham ~ '^PK[0-9]{11}$'),
    CONSTRAINT ck_phieu_kham_trang_thai  CHECK (trang_thai IN ('DANG_LAP', 'DA_HOAN_TAT', 'DA_THANH_TOAN')),
    -- BR-CLI-05: hoàn tất phiếu thì bắt buộc có chẩn đoán
    CONSTRAINT ck_phieu_kham_chan_doan   CHECK (trang_thai = 'DANG_LAP' OR COALESCE(TRIM(benh_chan_doan), '') <> ''),
    CONSTRAINT ck_phieu_kham_tai_kham    CHECK (ngay_tai_kham > ngay_gio_kham::DATE)
);

-- 13. ChiTietDonThuoc (Composition: thuộc về PhieuKham) ----------------
CREATE TABLE chi_tiet_don_thuoc (
    ma_chi_tiet        VARCHAR(25)  NOT NULL,            -- [Mã phiếu khám]-[2 số]
    lieu_sang          NUMERIC(4,2) NOT NULL DEFAULT 0,
    lieu_trua          NUMERIC(4,2) NOT NULL DEFAULT 0,
    lieu_chieu         NUMERIC(4,2) NOT NULL DEFAULT 0,
    lieu_toi           NUMERIC(4,2) NOT NULL DEFAULT 0,
    cach_uong          VARCHAR(20)  NOT NULL,
    so_ngay_dung       INTEGER      NOT NULL,
    so_luong_ke        INTEGER      NOT NULL,
    so_luong_thuc_cap  INTEGER      NOT NULL DEFAULT 0,  -- dược sĩ ghi khi cấp, có thể nhỏ hơn số kê
    ma_phieu_kham      VARCHAR(25)  NOT NULL,
    ma_thuoc           VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_chi_tiet_don_thuoc       PRIMARY KEY (ma_chi_tiet),
    CONSTRAINT uq_chi_tiet_don_thuoc_thuoc UNIQUE (ma_phieu_kham, ma_thuoc),    -- không kê trùng thuốc
    CONSTRAINT fk_chi_tiet_don_thuoc_phieu FOREIGN KEY (ma_phieu_kham) REFERENCES phieu_kham (ma_phieu_kham) ON DELETE CASCADE,
    CONSTRAINT fk_chi_tiet_don_thuoc_thuoc FOREIGN KEY (ma_thuoc)      REFERENCES thuoc (ma_thuoc),
    CONSTRAINT ck_chi_tiet_don_thuoc_lieu  CHECK (lieu_sang >= 0 AND lieu_trua >= 0 AND lieu_chieu >= 0 AND lieu_toi >= 0
                                                  AND lieu_sang + lieu_trua + lieu_chieu + lieu_toi > 0),
    CONSTRAINT ck_chi_tiet_don_thuoc_cach  CHECK (cach_uong IN ('TRUOC_AN', 'SAU_AN')),
    CONSTRAINT ck_chi_tiet_don_thuoc_ngay  CHECK (so_ngay_dung > 0),
    -- Số lượng = (Sáng + Trưa + Chiều + Tối) x Số ngày, làm tròn lên (Form 2, mục 6)
    CONSTRAINT ck_chi_tiet_don_thuoc_ke    CHECK (so_luong_ke = CEIL((lieu_sang + lieu_trua + lieu_chieu + lieu_toi) * so_ngay_dung)),
    -- BR-PHA-04: không cấp vượt số lượng đã kê
    CONSTRAINT ck_chi_tiet_don_thuoc_cap   CHECK (so_luong_thuc_cap BETWEEN 0 AND so_luong_ke)
);

-- 16. ChiSoSucKhoe (mỗi lần đo là 1 dòng mới) --------------------------
CREATE TABLE chi_so_suc_khoe (
    ma_chi_so      BIGINT GENERATED ALWAYS AS IDENTITY,
    ma_bn          VARCHAR(20)  NOT NULL,
    ngay_do        DATE         NOT NULL DEFAULT CURRENT_DATE,
    can_nang       NUMERIC(5,2) NOT NULL,                -- kg
    chieu_cao      NUMERIC(5,2) NOT NULL,                -- cm
    nhip_tim       INTEGER      NOT NULL,                -- nhịp/phút
    -- CSDL tự tính, ứng dụng không ghi vào cột này (JPA: insertable = false, updatable = false)
    bmi            NUMERIC(6,2) GENERATED ALWAYS AS (ROUND(can_nang * 10000 / (chieu_cao * chieu_cao), 2)) STORED,
    ma_phieu_kham  VARCHAR(25),                          -- NULL nếu đo ngoài lượt khám
    ma_nv          VARCHAR(20)  NOT NULL,                -- người đo
    ghi_chu        VARCHAR(255),
    CONSTRAINT pk_chi_so_suc_khoe            PRIMARY KEY (ma_chi_so),
    CONSTRAINT fk_chi_so_suc_khoe_ho_so      FOREIGN KEY (ma_bn)         REFERENCES ho_so_suc_khoe (ma_bn),
    CONSTRAINT fk_chi_so_suc_khoe_phieu_kham FOREIGN KEY (ma_phieu_kham) REFERENCES phieu_kham (ma_phieu_kham),
    CONSTRAINT fk_chi_so_suc_khoe_nhan_vien  FOREIGN KEY (ma_nv)         REFERENCES nhan_vien (ma_nv),
    -- Miền hợp lệ theo lưu đồ 5.6, Form 6
    CONSTRAINT ck_chi_so_suc_khoe_can_nang   CHECK (can_nang  BETWEEN 2  AND 300),
    CONSTRAINT ck_chi_so_suc_khoe_chieu_cao  CHECK (chieu_cao BETWEEN 30 AND 250),
    CONSTRAINT ck_chi_so_suc_khoe_nhip_tim   CHECK (nhip_tim  BETWEEN 30 AND 250)
);

/* =====================================================================
   NHÓM 6. HÓA ĐƠN VIỆN PHÍ
   ===================================================================== */

-- 20. HoaDon -----------------------------------------------------------
CREATE TABLE hoa_don (
    ma_hd            VARCHAR(25)   NOT NULL,             -- HD[YYMMDD][5 số]
    ma_phieu_kham    VARCHAR(25)   NOT NULL,
    ma_bn            VARCHAR(20)   NOT NULL,
    so_the           VARCHAR(20),                        -- NULL: bệnh nhân tự trả
    ngay_lap         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tong_tien        NUMERIC(14,2) NOT NULL,
    bh_chi_tra       NUMERIC(14,2) NOT NULL DEFAULT 0,
    bn_chi_tra       NUMERIC(14,2) NOT NULL,
    hinh_thuc_tt     VARCHAR(25),
    trang_thai       VARCHAR(20)   NOT NULL DEFAULT 'CHUA_THANH_TOAN',
    ma_nv_thu        VARCHAR(20),
    gio_thanh_toan   TIMESTAMP,
    ly_do_huy        VARCHAR(255),
    ma_hd_goc        VARCHAR(25),                        -- hóa đơn cũ bị hủy mà hóa đơn này thay thế
    CONSTRAINT pk_hoa_don               PRIMARY KEY (ma_hd),
    CONSTRAINT fk_hoa_don_phieu_kham    FOREIGN KEY (ma_phieu_kham) REFERENCES phieu_kham (ma_phieu_kham),
    CONSTRAINT fk_hoa_don_benh_nhan     FOREIGN KEY (ma_bn)         REFERENCES benh_nhan (ma_bn),
    CONSTRAINT fk_hoa_don_the_bao_hiem  FOREIGN KEY (so_the)        REFERENCES the_bao_hiem (so_the),
    CONSTRAINT fk_hoa_don_nhan_vien_thu FOREIGN KEY (ma_nv_thu)     REFERENCES nhan_vien (ma_nv),
    CONSTRAINT fk_hoa_don_goc           FOREIGN KEY (ma_hd_goc)     REFERENCES hoa_don (ma_hd),
    CONSTRAINT ck_hoa_don_ma            CHECK (ma_hd ~ '^HD[0-9]{11}$'),
    CONSTRAINT ck_hoa_don_tong_tien     CHECK (tong_tien >= 0),
    CONSTRAINT ck_hoa_don_bh_chi_tra    CHECK (bh_chi_tra BETWEEN 0 AND tong_tien),
    CONSTRAINT ck_hoa_don_bn_chi_tra    CHECK (bn_chi_tra = tong_tien - bh_chi_tra),
    CONSTRAINT ck_hoa_don_hinh_thuc     CHECK (hinh_thuc_tt IN ('TIEN_MAT', 'CHUYEN_KHOAN_QR', 'THE')),
    CONSTRAINT ck_hoa_don_trang_thai    CHECK (trang_thai IN ('CHUA_THANH_TOAN', 'DA_THANH_TOAN', 'DA_HUY')),
    -- Đã thanh toán thì phải đủ hình thức, người thu, giờ thu
    CONSTRAINT ck_hoa_don_thanh_toan    CHECK (trang_thai <> 'DA_THANH_TOAN'
                                               OR (hinh_thuc_tt IS NOT NULL AND ma_nv_thu IS NOT NULL AND gio_thanh_toan IS NOT NULL)),
    -- Đã hủy thì bắt buộc có lý do
    CONSTRAINT ck_hoa_don_ly_do_huy     CHECK (trang_thai <> 'DA_HUY' OR COALESCE(TRIM(ly_do_huy), '') <> ''),
    CONSTRAINT ck_hoa_don_goc           CHECK (ma_hd_goc <> ma_hd)
);

-- BR-PHA-02: mỗi phiếu khám chỉ có 1 hóa đơn còn hiệu lực, tránh thu tiền 2 lần
CREATE UNIQUE INDEX uq_hoa_don_con_hieu_luc
    ON hoa_don (ma_phieu_kham) WHERE trang_thai <> 'DA_HUY';

-- 21. ChiTietHoaDon (Composition: thuộc về HoaDon) ---------------------
CREATE TABLE chi_tiet_hoa_don (
    ma_hd       VARCHAR(25)   NOT NULL,
    stt_dong    INTEGER       NOT NULL,
    loai_muc    VARCHAR(15)   NOT NULL,                  -- KHAM: công khám, THUOC: tiền thuốc
    ma_thuoc    VARCHAR(20),
    noi_dung    VARCHAR(200)  NOT NULL,
    so_luong    INTEGER       NOT NULL,
    don_gia     NUMERIC(12,2) NOT NULL,                  -- giá chốt tại thời điểm lập hóa đơn
    thanh_tien  NUMERIC(14,2) NOT NULL,
    ty_le_bh    NUMERIC(5,2)  NOT NULL DEFAULT 0,        -- [SỬA] mức hưởng thẻ x tỷ lệ BHYT của thuốc, VD 95% x 50% = 47,5%
    bh_chi_tra  NUMERIC(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_chi_tiet_hoa_don            PRIMARY KEY (ma_hd, stt_dong),
    CONSTRAINT fk_chi_tiet_hoa_don_hoa_don    FOREIGN KEY (ma_hd)    REFERENCES hoa_don (ma_hd) ON DELETE CASCADE,
    CONSTRAINT fk_chi_tiet_hoa_don_thuoc      FOREIGN KEY (ma_thuoc) REFERENCES thuoc (ma_thuoc),
    CONSTRAINT ck_chi_tiet_hoa_don_stt        CHECK (stt_dong > 0),
    -- Dòng thuốc phải có mã thuốc, dòng công khám thì không
    CONSTRAINT ck_chi_tiet_hoa_don_loai       CHECK ((loai_muc = 'KHAM'  AND ma_thuoc IS NULL)
                                                  OR (loai_muc = 'THUOC' AND ma_thuoc IS NOT NULL)),
    CONSTRAINT ck_chi_tiet_hoa_don_so_luong   CHECK (so_luong > 0),
    CONSTRAINT ck_chi_tiet_hoa_don_don_gia    CHECK (don_gia >= 0),
    CONSTRAINT ck_chi_tiet_hoa_don_thanh_tien CHECK (thanh_tien = so_luong * don_gia),
    CONSTRAINT ck_chi_tiet_hoa_don_ty_le      CHECK (ty_le_bh BETWEEN 0 AND 100),
    CONSTRAINT ck_chi_tiet_hoa_don_bh         CHECK (bh_chi_tra BETWEEN 0 AND thanh_tien)
);

/* =====================================================================
   CHỈ MỤC CHO CÁC MÀN HÌNH TRUY VẤN NHIỀU
   (khóa chính và UNIQUE đã tự có chỉ mục)
   ===================================================================== */
CREATE INDEX ix_phong_kham_ck        ON phong_kham (ma_ck);
CREATE INDEX ix_nhan_vien_ck         ON nhan_vien (ma_ck, loai_nv, trang_thai);          -- danh sách bác sĩ để xếp lịch
CREATE INDEX ix_ca_truc_phong        ON ca_truc (ma_phong, ngay_truc);
CREATE INDEX ix_benh_nhan_ho_ten     ON benh_nhan (ho_ten);                               -- MH-BN-01
CREATE INDEX ix_benh_nhan_sdt        ON benh_nhan (sdt);
CREATE INDEX ix_thuoc_ten            ON thuoc (ten_thuoc);                                -- MH-PK-02, MH-BN-04
CREATE INDEX ix_so_thu_tu_hang_doi   ON so_thu_tu (ma_bac_si, ngay_cap, trang_thai, so_nguyen);  -- MH-PK-01
CREATE INDEX ix_so_thu_tu_ca_truc    ON so_thu_tu (ma_ca_truc);                           -- đếm lượt theo ca
CREATE INDEX ix_phieu_kham_bn        ON phieu_kham (ma_bn, ngay_gio_kham DESC);           -- lịch sử khám
CREATE INDEX ix_chi_so_suc_khoe_bn   ON chi_so_suc_khoe (ma_bn, ngay_do DESC);            -- MH-BN-02
CREATE INDEX ix_hoa_don_ngay_lap     ON hoa_don (ngay_lap, trang_thai);                   -- MH-TN-03
CREATE INDEX ix_hoa_don_phieu_kham   ON hoa_don (ma_phieu_kham);
CREATE INDEX ix_nhat_ky_doi_tuong    ON nhat_ky (bang_doi_tuong, ma_doi_tuong);
CREATE INDEX ix_nhat_ky_thoi_gian    ON nhat_ky (thoi_gian DESC);

/* =====================================================================
   TRIGGER: những quy tắc CHECK và UNIQUE không diễn đạt được
   ===================================================================== */

-- T1. Xếp ca: đúng bác sĩ đang làm, đúng chuyên khoa của phòng, tối đa 10 ca/tuần
CREATE OR REPLACE FUNCTION fn_kiem_tra_ca_truc() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
DECLARE
    v_bs     nhan_vien%ROWTYPE;
    v_phong  phong_kham%ROWTYPE;
    v_so_ca  INTEGER;
BEGIN
    IF NEW.trang_thai <> 'DA_XEP' THEN
        RETURN NEW;                              -- ca cần thay người hoặc đã hủy thì bỏ qua
    END IF;

    -- Khóa dòng bác sĩ để 2 người xếp lịch cùng lúc không vượt giới hạn
    SELECT * INTO v_bs    FROM nhan_vien  WHERE ma_nv    = NEW.ma_bs FOR UPDATE;
    SELECT * INTO v_phong FROM phong_kham WHERE ma_phong = NEW.ma_phong;
    IF v_bs.ma_nv IS NULL OR v_phong.ma_phong IS NULL THEN
        RETURN NEW;                              -- để khóa ngoại báo lỗi
    END IF;

    IF v_bs.loai_nv <> 'BS' OR v_bs.trang_thai <> 'DANG_LAM' THEN
        RAISE EXCEPTION 'Nhân viên % không phải bác sĩ đang làm việc, không thể xếp ca', NEW.ma_bs
            USING ERRCODE = 'check_violation';
    END IF;
    IF v_phong.trang_thai <> 'HOAT_DONG' THEN
        RAISE EXCEPTION 'Phòng % đang ngừng hoạt động', NEW.ma_phong
            USING ERRCODE = 'check_violation';
    END IF;
    IF v_bs.ma_ck <> v_phong.ma_ck THEN
        RAISE EXCEPTION 'Bác sĩ % thuộc khoa %, phòng % thuộc khoa %', NEW.ma_bs, v_bs.ma_ck, NEW.ma_phong, v_phong.ma_ck
            USING ERRCODE = 'check_violation';
    END IF;

    SELECT COUNT(*) INTO v_so_ca
    FROM ca_truc
    WHERE ma_bs = NEW.ma_bs
      AND trang_thai = 'DA_XEP'
      AND ma_ca_truc <> NEW.ma_ca_truc
      AND DATE_TRUNC('week', ngay_truc) = DATE_TRUNC('week', NEW.ngay_truc);   -- tuần từ thứ Hai
    IF v_so_ca >= 10 THEN
        RAISE EXCEPTION 'Bác sĩ % đã đủ 10 ca trong tuần', NEW.ma_bs
            USING ERRCODE = 'check_violation';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER trg_ca_truc_kiem_tra
    BEFORE INSERT OR UPDATE OF ngay_truc, ma_loai_ca, ma_phong, ma_bs, trang_thai ON ca_truc
    FOR EACH ROW EXECUTE FUNCTION fn_kiem_tra_ca_truc();

-- T2. Hóa đơn: không được xóa. Đã thanh toán thì chỉ được hủy kèm lý do (BR-PHA-08)
CREATE OR REPLACE FUNCTION fn_bao_ve_hoa_don() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        RAISE EXCEPTION 'Hóa đơn % không được xóa, chỉ được hủy kèm lý do', OLD.ma_hd
            USING ERRCODE = 'restrict_violation';
    END IF;
    IF OLD.trang_thai = 'DA_HUY' THEN
        RAISE EXCEPTION 'Hóa đơn % đã hủy, không được sửa', OLD.ma_hd
            USING ERRCODE = 'restrict_violation';
    END IF;
    IF OLD.trang_thai = 'DA_THANH_TOAN'
       AND (NEW.trang_thai <> 'DA_HUY'
            OR TO_JSONB(NEW) - 'trang_thai' - 'ly_do_huy' <> TO_JSONB(OLD) - 'trang_thai' - 'ly_do_huy') THEN
        RAISE EXCEPTION 'Hóa đơn % đã thanh toán, chỉ được hủy kèm lý do', OLD.ma_hd
            USING ERRCODE = 'restrict_violation';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER trg_hoa_don_bao_ve
    BEFORE UPDATE OR DELETE ON hoa_don
    FOR EACH ROW EXECUTE FUNCTION fn_bao_ve_hoa_don();

-- T3. Chi tiết hóa đơn: chỉ thêm, sửa, xóa khi hóa đơn chưa thanh toán
CREATE OR REPLACE FUNCTION fn_bao_ve_chi_tiet_hoa_don() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
DECLARE
    v_ma_hd VARCHAR(25) := CASE WHEN TG_OP = 'INSERT' THEN NEW.ma_hd ELSE OLD.ma_hd END;
BEGIN
    IF EXISTS (SELECT 1 FROM hoa_don WHERE ma_hd = v_ma_hd AND trang_thai <> 'CHUA_THANH_TOAN')
       OR (TG_OP = 'UPDATE' AND NEW.ma_hd <> OLD.ma_hd) THEN
        RAISE EXCEPTION 'Hóa đơn % đã phát hành, không được thay đổi chi tiết', v_ma_hd
            USING ERRCODE = 'restrict_violation';
    END IF;
    RETURN CASE WHEN TG_OP = 'DELETE' THEN OLD ELSE NEW END;
END $$;

CREATE TRIGGER trg_chi_tiet_hoa_don_bao_ve
    BEFORE INSERT OR UPDATE OR DELETE ON chi_tiet_hoa_don
    FOR EACH ROW EXECUTE FUNCTION fn_bao_ve_chi_tiet_hoa_don();

-- T4. Dữ liệu chỉ được ghi thêm: nhật ký (BR-AUT-09), lịch sử đo sức khỏe (BR-BEN-03)
CREATE OR REPLACE FUNCTION fn_chi_ghi_them() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Bảng % chỉ được ghi thêm, không được sửa hoặc xóa', TG_TABLE_NAME
        USING ERRCODE = 'restrict_violation';
END $$;

CREATE TRIGGER trg_nhat_ky_chi_ghi_them
    BEFORE UPDATE OR DELETE ON nhat_ky
    FOR EACH ROW EXECUTE FUNCTION fn_chi_ghi_them();

CREATE TRIGGER trg_chi_so_suc_khoe_chi_ghi_them
    BEFORE UPDATE OR DELETE ON chi_so_suc_khoe
    FOR EACH ROW EXECUTE FUNCTION fn_chi_ghi_them();

/* =====================================================================
   MÔ TẢ BẢNG (hiện trong pgAdmin, tab Properties)
   ===================================================================== */
COMMENT ON TABLE vai_tro            IS 'Form 5 - Bảng 1 VaiTro: 4 vai trò người dùng';
COMMENT ON TABLE chuc_nang          IS 'Form 5 - Bảng 2 ChucNang: chức năng theo phân hệ';
COMMENT ON TABLE phan_quyen         IS 'Form 5 - Bảng 3 PhanQuyen: ma trận quyền xem/sửa theo vai trò';
COMMENT ON TABLE tai_khoan          IS 'Form 5 - Bảng 4 TaiKhoan: tài khoản đăng nhập, mật khẩu BCrypt';
COMMENT ON TABLE nhat_ky            IS 'Form 5 - Bảng 5 NhatKy: nhật ký thao tác, chỉ ghi thêm';
COMMENT ON TABLE chuyen_khoa        IS 'Form 5 - Bảng 6 ChuyenKhoa: chuyên khoa và phí khám';
COMMENT ON TABLE phong_kham         IS 'Form 5 - Bảng 7 PhongKham: phòng khám, tầng, tòa nhà, sức chứa';
COMMENT ON TABLE nhan_vien          IS 'Form 5 - Bảng 8 NhanVien: bác sĩ, dược sĩ, quản lý, quản trị';
COMMENT ON TABLE loai_ca            IS 'Form 5 - Bảng 9 LoaiCa: khung giờ ca trực';
COMMENT ON TABLE ca_truc            IS 'Form 5 - Bảng 10 CaTruc: lịch phân công bác sĩ theo ngày, ca, phòng';
COMMENT ON TABLE so_thu_tu          IS 'Form 5 - Bảng 11 SoThuTu: số thứ tự khám do Kiosk cấp';
COMMENT ON TABLE phieu_kham         IS 'Form 5 - Bảng 12 PhieuKham: phiếu khám và chẩn đoán';
COMMENT ON TABLE chi_tiet_don_thuoc IS 'Form 5 - Bảng 13 ChiTietDonThuoc: thuốc kê trong phiếu khám';
COMMENT ON TABLE benh_nhan          IS 'Form 5 - Bảng 14 BenhNhan: thông tin hành chính bệnh nhân';
COMMENT ON TABLE ho_so_suc_khoe     IS 'Form 5 - Bảng 15 HoSoSucKhoe: nhóm máu, dị ứng, tiền sử bệnh';
COMMENT ON TABLE chi_so_suc_khoe    IS 'Form 5 - Bảng 16 ChiSoSucKhoe: lịch sử đo sinh hiệu, chỉ ghi thêm';
COMMENT ON TABLE loai_bao_hiem      IS 'Form 5 - Bảng 17 LoaiBaoHiem: BHYT, bảo hiểm thương mại';
COMMENT ON TABLE the_bao_hiem       IS 'Form 5 - Bảng 18 TheBaoHiem: thẻ bảo hiểm của bệnh nhân';
COMMENT ON TABLE thuoc              IS 'Form 5 - Bảng 19 Thuoc: danh mục thuốc và tồn kho tổng';
COMMENT ON TABLE hoa_don            IS 'Form 5 - Bảng 20 HoaDon: hóa đơn viện phí';
COMMENT ON TABLE chi_tiet_hoa_don   IS 'Form 5 - Bảng 21 ChiTietHoaDon: từng khoản thu trên hóa đơn';

COMMIT;

-- Kiểm tra nhanh: kết quả phải là 21
SELECT COUNT(*) AS so_bang_da_tao
FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE';
