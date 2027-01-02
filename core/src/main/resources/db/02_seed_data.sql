/* =====================================================================
   eHealthCare - HỆ THỐNG KHÁM BỆNH & PHÁT THUỐC
   File 02_seed_data.sql : dữ liệu mẫu, chạy SAU 01_schema.sql
   Nhóm 02 - Lớp 69CS1 - Form 7, mục 24 (Tuấn, Quân)
   ---------------------------------------------------------------------

   TÀI KHOẢN TEST (mật khẩu chung, chỉ dùng khi phát triển): Ehealth@123
        admin     ADMIN   Quản trị viên
        ql.hoa    QLKHOA  Quản lý khoa
        bs.tuan   BACSI   Bác sĩ phòng P102
        ds.lan    DUOCSI  Dược sĩ, gồm cả thu ngân
     Kiểu băm: BCrypt, tiền tố $2a$, cost 10. Đọc được trực tiếp bằng
     BCryptPasswordEncoder của Spring Security.

   SỐ TIỀN ĐÚNG ĐỂ ĐỐI CHIẾU KHI TEST THANH TOÁN (4 phiếu của hôm nay)
        Phiếu   Bệnh nhân   Mức hưởng        Tổng       BHYT trả   BN trả
        ..00001 Bình        95%              351.000    319.200    31.800
        ..00002 Mai         80%              120.000     72.000    48.000
        ..00003 Cường       thẻ hết hạn, 0%   96.000          0    96.000
        ..00004 Huy         100%              55.000     55.000         0
     Phiếu ..00001 kê 28 viên Esomeprazol nhưng kho còn 20. Số ở trên tính đủ 28 viên.
     Nếu nhóm chỉ thu tiền số thực cấp (BR-PHA-04): 275.000 / 247.000 / 28.000.
   ===================================================================== */

BEGIN;
SET LOCAL TIME ZONE 'Asia/Ho_Chi_Minh';

TRUNCATE TABLE
    chi_tiet_hoa_don, hoa_don, chi_so_suc_khoe, chi_tiet_don_thuoc, phieu_kham,
    so_thu_tu, ca_truc, the_bao_hiem, loai_bao_hiem, ho_so_suc_khoe, benh_nhan,
    thuoc, nhat_ky, tai_khoan, loai_ca, nhan_vien, phong_kham, chuyen_khoa,
    phan_quyen, chuc_nang, vai_tro
RESTART IDENTITY;

/* =====================================================================
   1. VAI TRÒ, CHỨC NĂNG, PHÂN QUYỀN
   ===================================================================== */
INSERT INTO vai_tro (ma_vai_tro, ten_vai_tro, mo_ta) VALUES
    ('ADMIN',  'Quản trị viên', 'Toàn quyền cấu hình hệ thống, nhân sự, danh mục, hủy hóa đơn'),
    ('QLKHOA', 'Quản lý khoa',  'Xếp lịch trực, chuyển phòng, xem thống kê'),
    ('BACSI',  'Bác sĩ',        'Gọi số, khám bệnh, kê đơn, xem lịch cá nhân'),
    ('DUOCSI', 'Dược sĩ',       'Thu viện phí, lập hóa đơn, cấp phát thuốc, quản lý kho thuốc');

INSERT INTO chuc_nang (ma_chuc_nang, ten_chuc_nang, module) VALUES
    -- 7 chức năng có trên ma trận phân quyền MH-QT-02
    ('CN_CAP_STT',     'Cấp số và xác nhận cấp cứu',       'KS'),
    ('CN_GOI_SO',      'Điều phối hàng đợi và gọi số',     'PK'),
    ('CN_KHAM_BENH',   'Khám bệnh và kê đơn thuốc',        'PK'),
    ('CN_THANH_TOAN',  'Thu viện phí và lập hóa đơn',      'TN'),
    ('CN_CAP_THUOC',   'Cấp phát thuốc theo đơn',          'TN'),
    ('CN_XEP_CA',      'Phân công lịch trực bác sĩ',       'QT'),
    ('CN_PHAN_QUYEN',  'Quản trị tài khoản và quyền',      'QT'),
    -- 8 chức năng bổ sung để đủ quyền cho các màn hình còn lại
    ('CN_BAO_CAO',     'Báo cáo doanh thu',                'TN'),
    ('CN_DANH_MUC',    'Quản lý chuyên khoa, phòng, nhân sự, loại ca', 'QT'),
    ('CN_THONG_KE',    'Thống kê hoạt động khám bệnh',     'QT'),
    ('CN_NHAT_KY',     'Xem nhật ký hệ thống',             'QT'),
    ('CN_BENH_NHAN',   'Quản lý hồ sơ bệnh nhân',          'BN'),
    ('CN_SUC_KHOE',    'Quản lý hồ sơ sức khỏe',           'BN'),
    ('CN_BAO_HIEM',    'Quản lý thẻ và loại bảo hiểm',     'BN'),
    ('CN_THUOC',       'Quản lý danh mục và tồn kho thuốc', 'BN');

-- Mỗi vai trò có đủ 15 dòng, không có quyền thì ghi FALSE
INSERT INTO phan_quyen (ma_vai_tro, ma_chuc_nang, quyen_xem, quyen_sua)
SELECT v.ma_vai_tro, c.ma_chuc_nang, COALESCE(q.xem, FALSE), COALESCE(q.sua, FALSE)
FROM vai_tro v
CROSS JOIN chuc_nang c
LEFT JOIN (VALUES
    ('ADMIN',  'CN_CAP_STT',    TRUE, TRUE),
    ('ADMIN',  'CN_GOI_SO',     TRUE, TRUE),
    ('ADMIN',  'CN_KHAM_BENH',  TRUE, TRUE),
    ('ADMIN',  'CN_THANH_TOAN', TRUE, TRUE),
    ('ADMIN',  'CN_CAP_THUOC',  TRUE, TRUE),
    ('ADMIN',  'CN_XEP_CA',     TRUE, TRUE),
    ('ADMIN',  'CN_PHAN_QUYEN', TRUE, TRUE),
    ('ADMIN',  'CN_BAO_CAO',    TRUE, FALSE),
    ('ADMIN',  'CN_DANH_MUC',   TRUE, TRUE),
    ('ADMIN',  'CN_THONG_KE',   TRUE, FALSE),
    ('ADMIN',  'CN_NHAT_KY',    TRUE, FALSE),            -- nhật ký không ai được sửa
    ('ADMIN',  'CN_BENH_NHAN',  TRUE, TRUE),
    ('ADMIN',  'CN_SUC_KHOE',   TRUE, TRUE),
    ('ADMIN',  'CN_BAO_HIEM',   TRUE, TRUE),
    ('ADMIN',  'CN_THUOC',      TRUE, TRUE),
    ('QLKHOA', 'CN_GOI_SO',     TRUE, FALSE),
    ('QLKHOA', 'CN_KHAM_BENH',  TRUE, FALSE),
    ('QLKHOA', 'CN_XEP_CA',     TRUE, TRUE),
    ('QLKHOA', 'CN_THONG_KE',   TRUE, FALSE),
    ('BACSI',  'CN_CAP_STT',    TRUE, TRUE),
    ('BACSI',  'CN_GOI_SO',     TRUE, TRUE),
    ('BACSI',  'CN_KHAM_BENH',  TRUE, TRUE),
    ('BACSI',  'CN_XEP_CA',     TRUE, FALSE),
    ('BACSI',  'CN_BENH_NHAN',  TRUE, FALSE),
    ('BACSI',  'CN_SUC_KHOE',   TRUE, TRUE),
    ('DUOCSI', 'CN_THANH_TOAN', TRUE, TRUE),
    ('DUOCSI', 'CN_CAP_THUOC',  TRUE, TRUE),
    ('DUOCSI', 'CN_BAO_CAO',    TRUE, FALSE),
    ('DUOCSI', 'CN_BAO_HIEM',   TRUE, FALSE),
    ('DUOCSI', 'CN_THUOC',      TRUE, TRUE)
) AS q (vai_tro, chuc_nang, xem, sua)
  ON q.vai_tro = v.ma_vai_tro AND q.chuc_nang = c.ma_chuc_nang;

/* =====================================================================
   2. CHUYÊN KHOA, PHÒNG KHÁM, NHÂN SỰ, TÀI KHOẢN, LOẠI CA
   ===================================================================== */
INSERT INTO chuyen_khoa (ma_ck, ten_ck, mo_ta, phi_kham, ngay_tao) VALUES
    ('NOI', 'Nội tổng quát', 'Khám và điều trị các bệnh nội khoa thường gặp',         50000, '2026-01-02 08:00'),
    ('NHI', 'Nhi khoa',      'Khám bệnh cho trẻ em dưới 16 tuổi',                     50000, '2026-01-02 08:00'),
    ('TMH', 'Tai mũi họng',  'Khám và nội soi chẩn đoán các bệnh lý tai mũi họng',    60000, '2026-01-02 08:00'),
    ('RHM', 'Răng hàm mặt',  'Khám và điều trị các bệnh răng miệng, hàm mặt',         60000, '2026-01-02 08:00'),
    ('MAT', 'Mắt',           'Khám thị lực và các bệnh lý về mắt',                    50000, '2026-01-02 08:00'),
    ('DAL', 'Da liễu',       'Khám và điều trị các bệnh về da',                       50000, '2026-01-02 08:00'),
    ('TIM', 'Tim mạch',      'Khám và theo dõi các bệnh tim mạch',                    70000, '2026-01-02 08:00');

-- Số phòng của từng khoa khớp MH-QT-03: NOI 4, NHI 2, TMH 2, các khoa còn lại 1
INSERT INTO phong_kham (ma_phong, ten_phong, tang, toa_nha, ma_ck, suc_chua_ca, thoi_gian_kham_tb) VALUES
    ('P101', 'Nội tổng quát 1',       1, 'Khu A', 'NOI', 100, 4),
    ('P102', 'Nội tổng quát 2',       1, 'Khu A', 'NOI', 100, 4),
    ('P103', 'Nội tổng quát 3',       1, 'Khu A', 'NOI',  80, 5),
    ('P104', 'Nội tổng quát 4 (VIP)', 1, 'Khu B', 'NOI',  60, 6),
    ('P201', 'Nhi khoa 1',            2, 'Khu A', 'NHI',  80, 5),
    ('P202', 'Nhi khoa 2',            2, 'Khu A', 'NHI',  80, 5),
    ('P203', 'Tai mũi họng 1',        2, 'Khu A', 'TMH',  80, 5),
    ('P204', 'Tai mũi họng 2',        2, 'Khu A', 'TMH',  80, 5),
    ('P205', 'Răng hàm mặt 1',        2, 'Khu B', 'RHM',  50, 8),
    ('P301', 'Mắt 1',                 3, 'Khu A', 'MAT',  80, 5),
    ('P302', 'Da liễu 1',             3, 'Khu A', 'DAL',  80, 5),
    ('P303', 'Tim mạch 1',            3, 'Khu B', 'TIM',  50, 8);

INSERT INTO nhan_vien (ma_nv, ho_ten, loai_nv, hoc_vi, ma_ck, so_chung_chi, sdt, email, trang_thai) VALUES
    -- 7 nhân sự nhóm đã chốt để test xếp lịch
    ('BS19004', 'Trần Thị Hoa',    'BS', 'BSCKII', 'NOI', 'CCHN-004512',  '0900000001', 'hoa.tran@ehealthcare.test',   'DANG_LAM'),
    ('BS21012', 'Lê Minh Tuấn',    'BS', 'ThS.BS', 'NOI', 'CCHN-007833',  '0900000002', 'tuan.le@ehealthcare.test',    'DANG_LAM'),
    ('BS22008', 'Hoàng Văn Minh',  'BS', 'BS',     'NOI', 'CCHN-009120',  '0900000003', 'minh.hoang@ehealthcare.test', 'NGHI_PHEP'),
    ('BS24018', 'Lê Thị Lan',      'BS', 'BS',     'NOI', 'CCHN-011402',  '0900000004', 'lan.le@ehealthcare.test',     'DANG_LAM'),
    ('BS25003', 'Trần Đăng Khoa',  'BS', 'BS',     'NOI', 'CCHN-011890',  '0900000005', 'khoa.tran@ehealthcare.test',  'DANG_LAM'),
    ('BS26001', 'Nguyễn Văn An',   'BS', 'BS',     'NOI', 'CCHN-012104',  '0900000006', 'an.nguyen@ehealthcare.test',  'DANG_LAM'),
    ('DS26001', 'Nguyễn Thị Lan',  'DS', 'DS.ĐH',  NULL,  'CCHN-D0211',   '0900000007', 'lan.nguyen@ehealthcare.test', 'DANG_LAM'),
    -- Người giữ tài khoản quản trị trên giao diện mẫu
    ('QT26001', 'Việt',            'QT', NULL,     NULL,  NULL,           '0900000008', 'admin@ehealthcare.test',      'DANG_LAM'),
    -- Bổ sung: mỗi khoa còn lại 1 bác sĩ để Kiosk chọn được. TIM để trống, khớp MH-KS-02
    ('BS20007', 'Đỗ Thu Hằng',     'BS', 'BSCKI',  'NHI', 'CCHN-006217',  '0900000009', 'hang.do@ehealthcare.test',    'DANG_LAM'),
    ('BS18003', 'Phan Quốc Bảo',   'BS', 'BSCKI',  'TMH', 'CCHN-003908',  '0900000010', 'bao.phan@ehealthcare.test',   'DANG_LAM'),
    ('BS21019', 'Ngô Mỹ Linh',     'BS', 'BS',     'RHM', 'CCHN-008041',  '0900000011', 'linh.ngo@ehealthcare.test',   'DANG_LAM'),
    ('BS22015', 'Đinh Công Thành', 'BS', 'ThS.BS', 'MAT', 'CCHN-009365',  '0900000012', 'thanh.dinh@ehealthcare.test', 'DANG_LAM'),
    ('BS23006', 'Bùi Ngọc Ánh',    'BS', 'BS',     'DAL', 'CCHN-010276',  '0900000013', 'anh.bui@ehealthcare.test',    'DANG_LAM');

INSERT INTO tai_khoan (ma_tai_khoan, ten_dang_nhap, mat_khau_bam, ma_nv, ma_vai_tro, ngay_tao) VALUES
    ('TK00001', 'admin',   '$2a$10$O7xU1yD/HrB777MGYvrgBO3RSz3fRuOUdF2F3cZV0ln0s3c81cD5S', 'QT26001', 'ADMIN',  '2026-01-02 08:00'),
    ('TK00002', 'ql.hoa',  '$2a$10$O7xU1yD/HrB777MGYvrgBO3RSz3fRuOUdF2F3cZV0ln0s3c81cD5S', 'BS19004', 'QLKHOA', '2026-01-02 08:00'),
    ('TK00003', 'bs.tuan', '$2a$10$O7xU1yD/HrB777MGYvrgBO3RSz3fRuOUdF2F3cZV0ln0s3c81cD5S', 'BS21012', 'BACSI',  '2026-01-02 08:00'),
    ('TK00004', 'ds.lan',  '$2a$10$O7xU1yD/HrB777MGYvrgBO3RSz3fRuOUdF2F3cZV0ln0s3c81cD5S', 'DS26001', 'DUOCSI', '2026-01-02 08:00');

INSERT INTO loai_ca (ma_loai_ca, ten_loai_ca, gio_bat_dau, gio_ket_thuc, qua_ngay, ghi_chu) VALUES
    ('SA', 'Ca sáng',  '07:00', '11:30', FALSE, 'Ca khám ngoại trú buổi sáng'),
    ('CH', 'Ca chiều', '13:00', '16:30', FALSE, 'Ca khám ngoại trú buổi chiều'),
    ('DE', 'Ca đêm',   '16:30', '07:00', TRUE,  'Trực đêm, kết thúc 07:00 hôm sau');

/* =====================================================================
   3. LOẠI BẢO HIỂM, DANH MỤC THUỐC
   ===================================================================== */
-- muc_tran để NULL (không áp trần) cho đến khi nhóm chốt con số
INSERT INTO loai_bao_hiem (ma_loai_bh, ten_loai_bh, la_bhyt, muc_tran, mo_ta) VALUES
    ('BHYT', 'Bảo hiểm y tế',         TRUE,  NULL, 'Mức hưởng suy từ ký tự thứ 3 của số thẻ: 80%, 95%, 100%'),
    ('BHTM', 'Bảo hiểm thương mại',   FALSE, NULL, 'Bảo lãnh viện phí, mức hưởng theo hợp đồng');

INSERT INTO thuoc (ma_thuoc, ten_thuoc, hoat_chat, nhom_thuoc, ham_luong, don_vi_tinh, don_gia,
                   thuoc_bhyt, ty_le_bhyt, so_luong_ton, nguong_toi_thieu) VALUES
    ('TH00125', 'Paracetamol 500mg', 'Paracetamol',   'Giảm đau, hạ sốt',     '500mg', 'Viên', 1000, TRUE,  100, 1240, 200),
    ('TH00210', 'Amoxicillin 500mg', 'Amoxicillin',   'Penicillin',           '500mg', 'Viên', 2500, TRUE,  100,  860, 100),
    ('TH00388', 'Esomeprazol 40mg',  'Esomeprazol',   'Ức chế bơm proton',    '40mg',  'Viên', 9500, TRUE,  100,   20,  50),   -- dưới ngưỡng
    ('TH00402', 'Vitamin C 500mg',   'Acid ascorbic', 'Vitamin',              '500mg', 'Viên', 1500, FALSE,   0,  540, 100),   -- ngoài danh mục BHYT
    ('TH00415', 'Cefuroxim 250mg',   'Cefuroxim',     'Cephalosporin',        '250mg', 'Viên', 6000, TRUE,   50,  300, 100);

/* =====================================================================
   4. BỆNH NHÂN, HỒ SƠ SỨC KHỎE, THẺ BẢO HIỂM
   ===================================================================== */
INSERT INTO benh_nhan (ma_bn, ho_ten, ngay_sinh, gioi_tinh, so_cccd, sdt, dia_chi, doi_tuong_uu_tien, ngay_tao) VALUES
    ('BN26000123', 'Nguyễn Văn Bình', '1948-04-12', 'NAM', '001048012345', '0900000101', 'Hai Bà Trưng, Hà Nội', 'KHONG',    '2026-03-12 07:30'),
    ('BN26000098', 'Trần Thị Mai',    '1999-09-03', 'NU',  '079199004512', '0900000102', 'Thanh Xuân, Hà Nội',   'KHONG',    '2026-02-20 08:10'),
    ('BN25004410', 'Lê Văn Cường',    '1981-01-21', 'NAM', '038081008812', '0900000103', 'Hoàng Mai, Hà Nội',    'KHONG',    '2025-08-05 09:00'),
    ('BN26000131', 'Phạm Gia Huy',    '2022-06-15', 'NAM', NULL,           '0900000104', 'Đống Đa, Hà Nội',      'KHONG',    '2026-04-01 08:00'),   -- trẻ em chưa có CCCD
    ('BN26000125', 'Phan Văn Em',     '1990-02-17', 'NAM', '001090000125', '0900000105', 'Long Biên, Hà Nội',    'KHONG',    '2026-03-15 08:00'),
    ('BN26000128', 'Vũ Thị Phương',   '1996-11-08', 'NU',  '001196000128', '0900000106', 'Cầu Giấy, Hà Nội',     'THAI_PHU', '2026-03-20 08:00'),
    ('BN26000140', 'Ngô Văn Giang',   '1975-07-30', 'NAM', '001075000140', '0900000107', 'Gia Lâm, Hà Nội',      'KHONG',    '2026-05-11 08:00'),
    ('BN26000141', 'Đặng Thị Hương',  '1988-12-25', 'NU',  '001188000141', '0900000108', 'Hà Đông, Hà Nội',      'KHONG',    '2026-05-12 08:00'),
    ('BN26000145', 'Phạm Thu Hà',     '2001-03-19', 'NU',  '001301000145', '0900000109', 'Ba Đình, Hà Nội',      'KHONG',    '2026-06-02 08:00');

INSERT INTO ho_so_suc_khoe (ma_bn, nhom_mau, rh, tien_su_di_ung, tien_su_benh, ngay_lap, ngay_cap_nhat) VALUES
    ('BN26000123', 'O',  '+', 'Dị ứng kháng sinh nhóm Penicillin', 'Tăng huyết áp độ 1 (theo dõi từ 2024)', '2024-11-15', '2026-11-11 08:10'),
    ('BN26000098', 'A',  '+', NULL, NULL,                     '2026-02-20', '2026-02-20 08:30'),
    ('BN25004410', 'B',  '+', NULL, 'Viêm dạ dày mạn tính',   '2025-08-05', '2025-08-05 09:20'),
    ('BN26000131', 'AB', '+', NULL, NULL,                     '2026-04-01', '2026-04-01 08:20');
-- 5 bệnh nhân còn lại chưa có hồ sơ sức khỏe: test thông báo "Chưa có hồ sơ sức khỏe" (BR-CLI-04)

INSERT INTO the_bao_hiem (so_the, ma_bn, ma_loai_bh, muc_huong, ngay_bat_dau, ngay_het_han, noi_dkkcb, dk_tai_benh_vien) VALUES
    -- 3 mức hưởng BHYT, đúng tuyến. Hạn đến hết 2027 để còn hiệu lực khi test và bảo vệ
    ('HT3790123456789', 'BN26000123', 'BHYT',  95, '2026-01-01', '2027-12-31', 'Bệnh viện Đa khoa eHealthCare', TRUE),
    ('DN4790000000112', 'BN26000098', 'BHYT',  80, '2026-01-01', '2027-12-31', 'Bệnh viện Đa khoa eHealthCare', TRUE),
    ('TE1790000000556', 'BN26000131', 'BHYT', 100, '2026-01-01', '2027-12-31', 'Bệnh viện Đa khoa eHealthCare', TRUE),
    -- Thẻ đã hết hạn: vẫn DANG_DUNG, hệ thống phải xét ngay_het_han và áp 0%
    ('GD4790000000331', 'BN25004410', 'BHYT',  80, '2025-01-01', '2025-12-31', 'Bệnh viện Đa khoa eHealthCare', TRUE),
    -- Thẻ bảo hiểm thương mại, cùng bệnh nhân Bình
    ('PVI-2026-008812', 'BN26000123', 'BHTM',  70, '2026-03-15', '2027-03-14', NULL, FALSE);

/* =====================================================================
   5. LỊCH TRỰC
   ===================================================================== */
-- 5A. Tuần 09/11 - 15/11/2026, khớp MH-QT-06: Hoa 10/10 ca, Tuấn 6, Lan 5, Khoa 4
INSERT INTO ca_truc (ma_ca_truc, ngay_truc, ma_loai_ca, ma_phong, ma_bs, trang_thai, ghi_chu, nguoi_xep, ngay_xep)
SELECT 'CT' || TO_CHAR(l.ngay, 'YYYYMMDD') || l.ca || '-' || l.phong,
       l.ngay, l.ca, l.phong, l.bs, 'DA_XEP', NULL, 'TK00002', TIMESTAMP '2026-11-06 15:00'
FROM (
    SELECT d::DATE AS ngay, x.ca, x.phong, x.bs
    FROM GENERATE_SERIES(DATE '2026-11-09', DATE '2026-11-15', INTERVAL '1 day') AS d
    JOIN (VALUES                                          -- thu: 1 = thứ Hai ... 7 = Chủ nhật
        ('SA', 'P101', 'BS19004', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P101', 'BS19004', ARRAY[1,2,5]),
        ('SA', 'P102', 'BS21012', ARRAY[1,2,3,4,5]),
        ('CH', 'P101', 'BS21012', ARRAY[3]),
        ('SA', 'P103', 'BS26001', ARRAY[1,2,3,4,5]),
        ('CH', 'P103', 'BS24018', ARRAY[1,2,3,4,5]),
        ('DE', 'P101', 'BS25003', ARRAY[1,3,5,7])
    ) AS x (ca, phong, bs, thu) ON EXTRACT(ISODOW FROM d)::INT = ANY (x.thu)
) AS l;

-- Bác sĩ Minh nghỉ phép: ca cần thay người. Phòng P104 và các ô còn lại để trống
INSERT INTO ca_truc (ma_ca_truc, ngay_truc, ma_loai_ca, ma_phong, ma_bs, trang_thai, ghi_chu, nguoi_xep, ngay_xep) VALUES
    ('CT20261111CH-P102', '2026-11-11', 'CH', 'P102', 'BS22008', 'CAN_THAY_NGUOI', 'Bác sĩ nghỉ phép', 'TK00002', '2026-11-06 15:00');

-- 5B. 30 ngày tính từ hôm nay: Kiosk luôn có bác sĩ trực để test
INSERT INTO ca_truc (ma_ca_truc, ngay_truc, ma_loai_ca, ma_phong, ma_bs, nguoi_xep)
SELECT 'CT' || TO_CHAR(l.ngay, 'YYYYMMDD') || l.ca || '-' || l.phong, l.ngay, l.ca, l.phong, l.bs, 'TK00002'
FROM (
    SELECT d::DATE AS ngay, x.ca, x.phong, x.bs
    FROM GENERATE_SERIES(CURRENT_DATE, CURRENT_DATE + 29, INTERVAL '1 day') AS d
    JOIN (VALUES
        ('SA', 'P101', 'BS19004', ARRAY[1,2,3,4,5,6,7]),
        ('SA', 'P102', 'BS21012', ARRAY[1,2,3,4,5,6,7]),
        ('SA', 'P103', 'BS26001', ARRAY[1,2,3,4,5,6,7]),
        ('SA', 'P201', 'BS20007', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P201', 'BS20007', ARRAY[1,3,5]),
        ('SA', 'P203', 'BS18003', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P203', 'BS18003', ARRAY[1,3,5]),
        ('SA', 'P205', 'BS21019', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P205', 'BS21019', ARRAY[2,4,6]),
        ('SA', 'P301', 'BS22015', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P301', 'BS22015', ARRAY[2,4,6]),
        ('SA', 'P302', 'BS23006', ARRAY[1,2,3,4,5,6,7]),
        ('CH', 'P302', 'BS23006', ARRAY[1,3,5])
    ) AS x (ca, phong, bs, thu) ON EXTRACT(ISODOW FROM d)::INT = ANY (x.thu)
    UNION ALL                                             -- Lan và Khoa đổi nhau ca chiều, ca đêm theo ngày chẵn lẻ
    SELECT d::DATE, x.ca, 'P101', x.bs
    FROM GENERATE_SERIES(CURRENT_DATE, CURRENT_DATE + 29, INTERVAL '1 day') AS d
    JOIN (VALUES ('CH', 'BS24018', 0), ('DE', 'BS25003', 0),
                 ('CH', 'BS25003', 1), ('DE', 'BS24018', 1)
    ) AS x (ca, bs, le) ON x.le = (d::DATE - DATE '2026-01-01') % 2
) AS l;

-- Hôm nay có 1 ca cần thay người để test chức năng đổi bác sĩ
INSERT INTO ca_truc (ma_ca_truc, ngay_truc, ma_loai_ca, ma_phong, ma_bs, trang_thai, ghi_chu, nguoi_xep)
VALUES ('CT' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD') || 'CH-P102', CURRENT_DATE, 'CH', 'P102', 'BS22008',
        'CAN_THAY_NGUOI', 'Bác sĩ nghỉ phép', 'TK00002');

/* =====================================================================
   6. SỐ THỨ TỰ
   Bảng tạm gom dữ liệu gọn, sau đó sinh mã theo đúng quy tắc ở Form 6 mục 4
   ===================================================================== */
CREATE TEMP TABLE tmp_stt (
    ngay DATE, ma_ck TEXT, so INT, gio TIME, ma_phong TEXT, ma_bs TEXT, ma_bn TEXT,
    uu_tien TEXT, trang_thai TEXT, so_lan_goi INT
) ON COMMIT DROP;

INSERT INTO tmp_stt VALUES
    -- 6A. Ngày 11/11/2026
    ('2026-11-11', 'NOI',  9, '07:31', 'P102', 'BS21012', 'BN26000098', 'THUONG',  'DA_THANH_TOAN', 1),
    ('2026-11-11', 'NOI', 13, '07:39', 'P102', 'BS21012', 'BN26000125', 'THUONG',  'BO_LUOT',       3),
    ('2026-11-11', 'NOI', 15, '07:44', 'P102', 'BS21012', 'BN26000123', 'UU_TIEN', 'DA_KHAM',       2),   -- 78 tuổi
    ('2026-11-11', 'NOI', 21, '07:52', 'P103', 'BS26001', 'BN25004410', 'THUONG',  'DA_KHAM',       1),
    -- 6B. Hôm nay: 4 lượt đã khám để Phát test thanh toán
    (CURRENT_DATE, 'NOI',  1, '07:02', 'P102', 'BS21012', 'BN26000123', 'UU_TIEN', 'DA_KHAM',       1),
    (CURRENT_DATE, 'NOI',  2, '07:05', 'P102', 'BS21012', 'BN26000098', 'THUONG',  'DA_KHAM',       1),
    (CURRENT_DATE, 'NOI',  3, '07:08', 'P102', 'BS21012', 'BN25004410', 'THUONG',  'DA_KHAM',       1),
    (CURRENT_DATE, 'NHI',  1, '07:10', 'P201', 'BS20007', 'BN26000131', 'UU_TIEN', 'DA_KHAM',       1),   -- dưới 6 tuổi
    -- Hàng đợi phòng P102 để Trang test: NOI-006 là thai phụ nên phải được gọi trước NOI-005
    (CURRENT_DATE, 'NOI',  4, '07:12', 'P102', 'BS21012', 'BN26000125', 'THUONG',  'BO_LUOT',       3),
    (CURRENT_DATE, 'NOI',  5, '07:15', 'P102', 'BS21012', 'BN26000140', 'THUONG',  'CHO_KHAM',      0),
    (CURRENT_DATE, 'NOI',  6, '07:18', 'P102', 'BS21012', 'BN26000128', 'UU_TIEN', 'CHO_KHAM',      0),
    -- Hàng đợi phòng P101 để test chuyển phòng (MH-QT-07)
    (CURRENT_DATE, 'NOI',  7, '07:20', 'P101', 'BS19004', 'BN26000141', 'THUONG',  'CHO_KHAM',      0),
    (CURRENT_DATE, 'NOI',  8, '07:24', 'P101', 'BS19004', 'BN26000145', 'THUONG',  'CHO_KHAM',      0);

INSERT INTO so_thu_tu (ma_stt, so_hien_thi, so_nguyen, ngay_cap, gio_cap, trang_thai, muc_uu_tien, so_lan_goi,
                       ma_qr, ma_bn, ma_ca_truc, ma_bac_si, ma_ck, ma_phong)
SELECT 'STT' || TO_CHAR(ngay, 'YYYYMMDD') || ma_ck || LPAD(so::TEXT, 3, '0'),
       ma_ck || '-' || LPAD(so::TEXT, 3, '0'),
       so, ngay, ngay + gio, trang_thai, uu_tien, so_lan_goi,
       'ehealthcare.vn/q/STT' || TO_CHAR(ngay, 'YYYYMMDD') || ma_ck || LPAD(so::TEXT, 3, '0'),
       ma_bn, 'CT' || TO_CHAR(ngay, 'YYYYMMDD') || 'SA-' || ma_phong, ma_bs, ma_ck, ma_phong
FROM tmp_stt;

/* =====================================================================
   7. PHIẾU KHÁM VÀ ĐƠN THUỐC
   ===================================================================== */
CREATE TEMP TABLE tmp_pk (
    ngay DATE, so INT, gio TIME, ma_ck TEXT, stt INT,
    trieu_chung TEXT, chan_doan TEXT, loi_dan TEXT, hen_sau INT, trang_thai TEXT
) ON COMMIT DROP;

INSERT INTO tmp_pk VALUES
    -- 7A. Ngày 11/11/2026. PK26111100015 chưa thanh toán và đã qua ngày: test "Phiếu hết hiệu lực"
    ('2026-11-11',  9, '07:55', 'NOI',  9, 'Nghẹt mũi, đau vùng xoang trán, ợ nóng', 'J01.9 - Viêm xoang cấp; K29.7 - Viêm dạ dày', 'Uống thuốc đủ ngày, tránh đồ cay nóng', 7, 'DA_THANH_TOAN'),
    ('2026-11-11', 15, '08:06', 'NOI', 15, 'Sốt 38,5°C, ho khan, đau rát họng 3 ngày, ợ chua', 'J06.9 - Nhiễm trùng hô hấp trên cấp tính; K21.9 - Trào ngược dạ dày thực quản', 'Uống nhiều nước ấm, tái khám ngay nếu sốt cao trên 3 ngày', 7, 'DA_HOAN_TAT'),
    ('2026-11-11', 21, '08:02', 'NOI', 21, 'Ho có đờm, sốt nhẹ', 'J20.9 - Viêm phế quản cấp', 'Nghỉ ngơi, uống nhiều nước', NULL, 'DA_HOAN_TAT'),
    -- 7B. Hôm nay: 4 phiếu chờ thanh toán, đủ mức hưởng 95%, 80%, 0%, 100%
    (CURRENT_DATE,  1, '07:10', 'NOI',  1, 'Ho khan, đau họng, ợ chua sau ăn', 'J06.9 - Nhiễm trùng hô hấp trên cấp tính; K21.9 - Trào ngược dạ dày thực quản', 'Uống Esomeprazol trước ăn sáng 30 phút', 28, 'DA_HOAN_TAT'),
    (CURRENT_DATE,  2, '07:20', 'NOI',  2, 'Ho có đờm, sốt 38°C', 'J20.9 - Viêm phế quản cấp', 'Uống thuốc đủ ngày', 7, 'DA_HOAN_TAT'),
    (CURRENT_DATE,  3, '07:30', 'NOI',  3, 'Đau họng, sốt nhẹ', 'J02.9 - Viêm họng cấp', 'Nghỉ ngơi, uống nhiều nước', NULL, 'DA_HOAN_TAT'),
    (CURRENT_DATE,  4, '07:25', 'NHI',  1, 'Sốt 38,7°C, sổ mũi', 'J00 - Viêm mũi họng cấp', 'Theo dõi nhiệt độ, tái khám ngay nếu sốt trên 39°C', 3, 'DA_HOAN_TAT');

INSERT INTO phieu_kham (ma_phieu_kham, ngay_gio_kham, trieu_chung, benh_chan_doan, loi_dan, ngay_tai_kham,
                        trang_thai, ma_stt, ma_bn, ma_ca_truc, ma_bac_si, ma_ck)
SELECT 'PK' || TO_CHAR(p.ngay, 'YYMMDD') || LPAD(p.so::TEXT, 5, '0'),
       p.ngay + p.gio, p.trieu_chung, p.chan_doan, p.loi_dan, p.ngay + p.hen_sau, p.trang_thai,
       s.ma_stt, s.ma_bn, s.ma_ca_truc, s.ma_bac_si, s.ma_ck
FROM tmp_pk p
JOIN so_thu_tu s ON s.ngay_cap = p.ngay AND s.ma_ck = p.ma_ck AND s.so_nguyen = p.stt;

CREATE TEMP TABLE tmp_don (
    ngay DATE, pk INT, dong INT, ma_thuoc TEXT,
    sang NUMERIC, trua NUMERIC, chieu NUMERIC, toi NUMERIC, cach TEXT, so_ngay INT
) ON COMMIT DROP;

INSERT INTO tmp_don VALUES
    ('2026-11-11',  9, 1, 'TH00210', 1,   1,   0,   1,   'SAU_AN',   7),
    ('2026-11-11',  9, 2, 'TH00388', 1,   0,   0,   0,   'TRUOC_AN', 7),
    ('2026-11-11',  9, 3, 'TH00125', 1,   0,   1,   0,   'SAU_AN',   8),
    ('2026-11-11', 15, 1, 'TH00125', 1,   0,   1,   0,   'SAU_AN',  10),
    ('2026-11-11', 15, 2, 'TH00388', 1,   0,   0,   0,   'TRUOC_AN',28),
    ('2026-11-11', 15, 3, 'TH00402', 1,   0,   0,   0,   'SAU_AN',  10),
    ('2026-11-11', 21, 1, 'TH00415', 1,   0,   0,   1,   'SAU_AN',   3),
    ('2026-11-11', 21, 2, 'TH00125', 1,   0,   1,   0,   'SAU_AN',   5),
    -- Bình dị ứng Penicillin nên đơn mẫu không có Amoxicillin.
    -- Test cảnh báo dị ứng bằng cách thử kê TH00210 cho bệnh nhân này.
    (CURRENT_DATE,  1, 1, 'TH00125', 1,   0,   1,   0,   'SAU_AN',  10),
    (CURRENT_DATE,  1, 2, 'TH00388', 1,   0,   0,   0,   'TRUOC_AN',28),     -- kê 28, tồn 20: test cấp một phần
    (CURRENT_DATE,  1, 3, 'TH00402', 1,   0,   0,   0,   'SAU_AN',  10),     -- ngoài danh mục BHYT
    (CURRENT_DATE,  2, 1, 'TH00415', 1,   0,   0,   1,   'SAU_AN',   5),     -- BHYT trả 50% của mức hưởng
    (CURRENT_DATE,  2, 2, 'TH00125', 1,   0,   1,   0,   'SAU_AN',   5),
    (CURRENT_DATE,  3, 1, 'TH00415', 1,   0,   0,   1,   'SAU_AN',   3),
    (CURRENT_DATE,  3, 2, 'TH00125', 1,   0,   1,   0,   'SAU_AN',   5),
    (CURRENT_DATE,  4, 1, 'TH00125', 0.5, 0.5, 0,   0.5, 'SAU_AN',   3);     -- 4,5 viên làm tròn lên 5

INSERT INTO chi_tiet_don_thuoc (ma_chi_tiet, lieu_sang, lieu_trua, lieu_chieu, lieu_toi, cach_uong, so_ngay_dung,
                                so_luong_ke, so_luong_thuc_cap, ma_phieu_kham, ma_thuoc)
SELECT p.ma_phieu_kham || '-' || LPAD(d.dong::TEXT, 2, '0'),
       d.sang, d.trua, d.chieu, d.toi, d.cach, d.so_ngay,
       CEIL((d.sang + d.trua + d.chieu + d.toi) * d.so_ngay),
       CASE WHEN p.trang_thai = 'DA_THANH_TOAN' THEN CEIL((d.sang + d.trua + d.chieu + d.toi) * d.so_ngay) ELSE 0 END,
       p.ma_phieu_kham, d.ma_thuoc
FROM tmp_don d
JOIN phieu_kham p ON p.ma_phieu_kham = 'PK' || TO_CHAR(d.ngay, 'YYMMDD') || LPAD(d.pk::TEXT, 5, '0');

/* =====================================================================
   8. LỊCH SỬ ĐO SỨC KHỎE (bmi do CSDL tự tính)
   ===================================================================== */
INSERT INTO chi_so_suc_khoe (ma_bn, ngay_do, can_nang, chieu_cao, nhip_tim, ma_phieu_kham, ma_nv, ghi_chu) VALUES
    ('BN26000123', '2024-11-15', 65.5, 166, 76, NULL,            'BS21012', 'Khám định kỳ'),
    ('BN26000123', '2025-11-20', 64.0, 165, 80, NULL,            'BS21012', 'Khám định kỳ'),
    ('BN26000123', '2026-03-12', 63.5, 165, 82, NULL,            'BS21012', 'Khám Nội tổng quát'),
    ('BN26000123', '2026-11-11', 62.0, 165, 78, 'PK26111100015', 'BS21012', 'Đo trong lượt khám'),
    ('BN26000098', '2026-02-20', 51.0, 158, 74, NULL,            'BS21012', 'Khám lần đầu'),
    ('BN25004410', '2025-08-05', 70.0, 170, 72, NULL,            'BS26001', 'Khám lần đầu, quá 1 năm chưa đo lại'),
    ('BN26000131', '2026-04-01', 16.5, 103, 98, NULL,            'BS20007', 'Khám lần đầu');

/* =====================================================================
   9. HÓA ĐƠN NGÀY 11/11/2026 (khớp MH-TN-03)
   Làm đúng luồng thật: lập hóa đơn -> thêm chi tiết -> thanh toán -> hủy
   ===================================================================== */
INSERT INTO hoa_don (ma_hd, ma_phieu_kham, ma_bn, so_the, ngay_lap, tong_tien, bh_chi_tra, bn_chi_tra) VALUES
    ('HD26111100041', 'PK26111100009', 'BN26000098', 'DN4790000000112', '2026-11-11 08:20', 185000, 148000, 37000),
    ('HD26111100039', 'PK26111100021', 'BN25004410', NULL,              '2026-11-11 08:12',  96000,      0, 96000);   -- thẻ hết hạn: tự trả

INSERT INTO chi_tiet_hoa_don (ma_hd, stt_dong, loai_muc, ma_thuoc, noi_dung, so_luong, don_gia, thanh_tien, ty_le_bh, bh_chi_tra) VALUES
    ('HD26111100041', 1, 'KHAM',  NULL,      'Phí khám Nội tổng quát', 1, 50000, 50000, 80, 40000),
    ('HD26111100041', 2, 'THUOC', 'TH00210', 'Amoxicillin 500mg',     21,  2500, 52500, 80, 42000),
    ('HD26111100041', 3, 'THUOC', 'TH00388', 'Esomeprazol 40mg',       7,  9500, 66500, 80, 53200),
    ('HD26111100041', 4, 'THUOC', 'TH00125', 'Paracetamol 500mg',     16,  1000, 16000, 80, 12800),
    ('HD26111100039', 1, 'KHAM',  NULL,      'Phí khám Nội tổng quát', 1, 50000, 50000,  0,     0),
    ('HD26111100039', 2, 'THUOC', 'TH00415', 'Cefuroxim 250mg',        6,  6000, 36000,  0,     0),
    ('HD26111100039', 3, 'THUOC', 'TH00125', 'Paracetamol 500mg',     10,  1000, 10000,  0,     0);

UPDATE hoa_don SET trang_thai = 'DA_THANH_TOAN', hinh_thuc_tt = 'CHUYEN_KHOAN_QR', ma_nv_thu = 'DS26001', gio_thanh_toan = '2026-11-11 08:22'
WHERE ma_hd = 'HD26111100041';
UPDATE hoa_don SET trang_thai = 'DA_THANH_TOAN', hinh_thuc_tt = 'THE', ma_nv_thu = 'DS26001', gio_thanh_toan = '2026-11-11 08:14'
WHERE ma_hd = 'HD26111100039';
UPDATE hoa_don SET trang_thai = 'DA_HUY', ly_do_huy = 'Chọn sai hình thức thanh toán'
WHERE ma_hd = 'HD26111100039';

/* =====================================================================
   10. NHẬT KÝ MẪU
   ===================================================================== */
INSERT INTO nhat_ky (ma_tai_khoan, thoi_gian, dia_chi_ip, bang_doi_tuong, ma_doi_tuong, hanh_dong, gia_tri_cu, gia_tri_moi) VALUES
    ('TK00002', '2026-11-06 15:00', '192.168.1.20', 'ca_truc',   'CT20261111SA-P102', 'THEM', NULL, '{"ma_bs": "BS21012", "trang_thai": "DA_XEP"}'),
    (NULL,      '2026-11-11 07:44', '192.168.1.50', 'so_thu_tu', 'STT20261111NOI015', 'CAP_SO', NULL, '{"so_hien_thi": "NOI-015"}'),
    ('TK00003', '2026-11-11 07:00', '192.168.1.31', 'tai_khoan', 'TK00003', 'DANG_NHAP', NULL, NULL),
    ('TK00004', '2026-11-11 08:22', '192.168.1.41', 'hoa_don',   'HD26111100041', 'THANH_TOAN', '{"trang_thai": "CHUA_THANH_TOAN"}', '{"trang_thai": "DA_THANH_TOAN"}'),
    ('TK00001', '2026-11-11 08:30', '192.168.1.10', 'hoa_don',   'HD26111100039', 'HUY_HOA_DON', '{"trang_thai": "DA_THANH_TOAN"}', '{"trang_thai": "DA_HUY", "ly_do_huy": "Chọn sai hình thức thanh toán"}');

/* =====================================================================
   11. TỰ KIỂM TRA: sai bất kỳ điểm nào thì hủy toàn bộ, không nạp dữ liệu dở dang
   ===================================================================== */
DO $$
DECLARE
    v_sai INTEGER;
BEGIN
    -- Tổng trên hóa đơn phải bằng tổng các dòng chi tiết
    SELECT COUNT(*) INTO v_sai
    FROM hoa_don h
    JOIN (SELECT ma_hd, SUM(thanh_tien) AS tong, SUM(bh_chi_tra) AS bh FROM chi_tiet_hoa_don GROUP BY ma_hd) c USING (ma_hd)
    WHERE h.tong_tien <> c.tong OR h.bh_chi_tra <> c.bh;
    IF v_sai > 0 THEN RAISE EXCEPTION 'Có % hóa đơn lệch tổng tiền', v_sai; END IF;

    -- Phòng, bác sĩ, khoa trên số thứ tự phải khớp ca trực
    SELECT COUNT(*) INTO v_sai
    FROM so_thu_tu s JOIN ca_truc c USING (ma_ca_truc) JOIN phong_kham p ON p.ma_phong = c.ma_phong
    WHERE s.ma_bac_si <> c.ma_bs OR s.ma_phong <> c.ma_phong OR s.ma_ck <> p.ma_ck OR s.ngay_cap <> c.ngay_truc;
    IF v_sai > 0 THEN RAISE EXCEPTION 'Có % số thứ tự lệch ca trực', v_sai; END IF;

    IF (SELECT COUNT(*) FROM phieu_kham) <> 7 OR (SELECT COUNT(*) FROM chi_tiet_don_thuoc) <> 16 THEN
        RAISE EXCEPTION 'Thiếu phiếu khám hoặc chi tiết đơn thuốc';
    END IF;
END $$;

COMMIT;

-- Số dòng đã nạp của từng bảng
SELECT 'vai_tro' AS bang, COUNT(*) AS so_dong FROM vai_tro
UNION ALL SELECT 'chuc_nang',          COUNT(*) FROM chuc_nang
UNION ALL SELECT 'phan_quyen',         COUNT(*) FROM phan_quyen
UNION ALL SELECT 'tai_khoan',          COUNT(*) FROM tai_khoan
UNION ALL SELECT 'nhat_ky',            COUNT(*) FROM nhat_ky
UNION ALL SELECT 'chuyen_khoa',        COUNT(*) FROM chuyen_khoa
UNION ALL SELECT 'phong_kham',         COUNT(*) FROM phong_kham
UNION ALL SELECT 'nhan_vien',          COUNT(*) FROM nhan_vien
UNION ALL SELECT 'loai_ca',            COUNT(*) FROM loai_ca
UNION ALL SELECT 'ca_truc',            COUNT(*) FROM ca_truc
UNION ALL SELECT 'so_thu_tu',          COUNT(*) FROM so_thu_tu
UNION ALL SELECT 'phieu_kham',         COUNT(*) FROM phieu_kham
UNION ALL SELECT 'chi_tiet_don_thuoc', COUNT(*) FROM chi_tiet_don_thuoc
UNION ALL SELECT 'benh_nhan',          COUNT(*) FROM benh_nhan
UNION ALL SELECT 'ho_so_suc_khoe',     COUNT(*) FROM ho_so_suc_khoe
UNION ALL SELECT 'chi_so_suc_khoe',    COUNT(*) FROM chi_so_suc_khoe
UNION ALL SELECT 'loai_bao_hiem',      COUNT(*) FROM loai_bao_hiem
UNION ALL SELECT 'the_bao_hiem',       COUNT(*) FROM the_bao_hiem
UNION ALL SELECT 'thuoc',              COUNT(*) FROM thuoc
UNION ALL SELECT 'hoa_don',            COUNT(*) FROM hoa_don
UNION ALL SELECT 'chi_tiet_hoa_don',   COUNT(*) FROM chi_tiet_hoa_don;
