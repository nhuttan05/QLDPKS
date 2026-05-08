CREATE DATABASE IF NOT EXISTS QLDPKS CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE QLDPKS;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS ChiTietDichVu, ChiTietHoaDon, HoaDon, PhieuDatPhong, LichSuThaoTac;
DROP TABLE IF EXISTS Phong, DichVu, KhuyenMai, LichLamViec, HopDong, KhachHang, NhanVien;
DROP TABLE IF EXISTS DiaChi, LoaiNhanVien, TrangThaiPhong, LoaiPhong, LoaiDichVu;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 1. TẠO BẢNG (giữ nguyên schema gốc)
-- ============================================================
CREATE TABLE DiaChi (
    MaDiaChi varchar(10) NOT NULL PRIMARY KEY,
    SoNha varchar(50),
    Duong varchar(255),
    QuanHuyen varchar(255),
    TinhThanh varchar(255)
);

CREATE TABLE LoaiNhanVien (
    MaLoaiNhanVien varchar(10) NOT NULL PRIMARY KEY,
    TenLoaiNhanVien varchar(255)
);

CREATE TABLE TrangThaiPhong (
    MaTrangThai varchar(10) NOT NULL PRIMARY KEY,
    TenTrangThai varchar(50)
);

CREATE TABLE LoaiPhong (
    MaLoaiPhong varchar(10) NOT NULL PRIMARY KEY,
    TenLoai varchar(50),
    DonGia decimal(18,2) NOT NULL DEFAULT 0,
    SucChua int NOT NULL DEFAULT 1,
    MoTa varchar(255)
);

CREATE TABLE LoaiDichVu (
    MaLoaiDV varchar(10) NOT NULL PRIMARY KEY,
    TenLoaiDV varchar(50)
);

CREATE TABLE NhanVien (
    MaNV varchar(20) NOT NULL PRIMARY KEY,
    MaLoaiNhanVien varchar(10) NOT NULL,
    QuanLy varchar(20) NULL,
    HoTen varchar(255) NOT NULL,
    NgaySinh date NULL,
    GioiTinh varchar(10) NOT NULL,
    SoCMND varchar(20) NOT NULL,
    SoDienThoai varchar(15) NOT NULL,
    Email varchar(255) NOT NULL,
    MaDiaChi varchar(10) NOT NULL,
    MatKhau varchar(255) NOT NULL,
    TrangThai varchar(20) NOT NULL DEFAULT 'DANG_LAM_VIEC',
    NgayDiLamLai date NULL,
    AnhDaiDien varchar(255) NULL,
    ResetOTP varchar(10) NULL,
    ResetOTPExpiry datetime NULL,
    FOREIGN KEY (MaLoaiNhanVien) REFERENCES LoaiNhanVien(MaLoaiNhanVien),
    FOREIGN KEY (QuanLy) REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaDiaChi) REFERENCES DiaChi(MaDiaChi)
);

CREATE TABLE KhachHang (
    MaKH varchar(20) NOT NULL PRIMARY KEY,
    HoTen varchar(255) NOT NULL,
    NgaySinh date NULL,
    GioiTinh varchar(10) NULL,
    SoCMND varchar(20) NULL,
    SoDienThoai varchar(15) NULL,
    Email varchar(255) NULL,
    MaDiaChi varchar(10) NULL,
    GhiChu text NULL,
    DiemTichLuy int NOT NULL DEFAULT 0,
    HangThanhVien varchar(50) NULL,
    FOREIGN KEY (MaDiaChi) REFERENCES DiaChi(MaDiaChi)
);

CREATE TABLE LichSuThaoTac (
    MaThaoTac bigint AUTO_INCREMENT PRIMARY KEY,
    MaNV varchar(20) NULL,
    ThoiGian datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    HanhDong varchar(255) NULL,
    MoTaChiTiet text NULL
);

CREATE TABLE HopDong (
    MaHD bigint AUTO_INCREMENT NOT NULL PRIMARY KEY,
    MaNV varchar(20) NOT NULL,
    LoaiHD varchar(50) NOT NULL DEFAULT 'Có thời hạn',
    NgayKy date NOT NULL,
    NgayHetHan date NULL,
    LuongCoBan decimal(18,2) NOT NULL DEFAULT 0,
    TrangThai varchar(20) NOT NULL DEFAULT 'HIEU_LUC',
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON UPDATE CASCADE
);

CREATE TABLE LichLamViec (
    MaLich bigint AUTO_INCREMENT NOT NULL PRIMARY KEY,
    MaNV varchar(20) NOT NULL,
    NgayLam date NOT NULL,
    CaLam int NOT NULL,
    GhiChu varchar(255) NULL,
    UNIQUE KEY UQ_LichLamViec (MaNV, NgayLam),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON UPDATE CASCADE,
    CONSTRAINT chk_CaLam CHECK (CaLam IN (1, 2, 3))
);

CREATE TABLE Phong (
    MaPhong varchar(10) NOT NULL PRIMARY KEY,
    MaTrangThai varchar(10) NOT NULL,
    MaLoaiPhong varchar(10) NOT NULL,
    MoTa varchar(255) NULL,
    FOREIGN KEY (MaTrangThai) REFERENCES TrangThaiPhong(MaTrangThai),
    FOREIGN KEY (MaLoaiPhong) REFERENCES LoaiPhong(MaLoaiPhong)
);

CREATE TABLE DichVu (
    MaDV varchar(10) NOT NULL PRIMARY KEY,
    TenDV varchar(255) NOT NULL,
    DonGia decimal(18,2) NOT NULL,
    MaLoaiDV varchar(10) NOT NULL,
    TrangThai varchar(20) NOT NULL DEFAULT 'Hoạt động',
    MoTa varchar(500) NULL,
    FOREIGN KEY (MaLoaiDV) REFERENCES LoaiDichVu(MaLoaiDV)
);

CREATE TABLE KhuyenMai (
    MaKhuyenMai varchar(20) NOT NULL PRIMARY KEY,
    TenKM varchar(255) NOT NULL,
    ChietKhau varchar(50) NOT NULL,
    NgayBatDau date NOT NULL,
    NgayKetThuc date NOT NULL,
    LoaiKhuyenMai varchar(50) NOT NULL,
    TrangThai varchar(20) NOT NULL DEFAULT 'Sắp diễn ra',
    MoTa varchar(500) NULL
);

CREATE TABLE PhieuDatPhong (
    MaPhieu varchar(20) NOT NULL PRIMARY KEY,
    MaPhong varchar(10) NOT NULL,
    MaKhachHang varchar(20) NOT NULL,
    MaNhanVien varchar(20) NOT NULL,
    NgayDangKi date NOT NULL,
    NgayNhan date NOT NULL,
    NgayTraDuKien date NOT NULL,
    TienCoc decimal(18,2) NULL DEFAULT 0,
    SoNguoi int NULL,
    TinhTrang varchar(20) NOT NULL DEFAULT 'CHO_NHAN',
    KhachDiCung varchar(500) NULL,
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong),
    FOREIGN KEY (MaKhachHang) REFERENCES KhachHang(MaKH),
    FOREIGN KEY (MaNhanVien) REFERENCES NhanVien(MaNV) ON UPDATE CASCADE
);

CREATE TABLE HoaDon (
    MaHD varchar(20) NOT NULL PRIMARY KEY,
    MaKH varchar(20) NOT NULL,
    MaNV varchar(20) NOT NULL,
    MaKhuyenMai varchar(20) NULL,
    MaPhieuDat varchar(20) NULL,
    NgayLap datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    TienPhong decimal(18,2) NOT NULL DEFAULT 0,
    TienDichVu decimal(18,2) NOT NULL DEFAULT 0,
    TienGiam decimal(18,2) NOT NULL DEFAULT 0,
    ThueVAT decimal(18,2) NOT NULL DEFAULT 0,
    TongTien decimal(18,2) NOT NULL DEFAULT 0,
    TrangThai varchar(20) NOT NULL DEFAULT 'CHUA_THANH_TOAN',
    KhachDiCung text NULL,
    FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON UPDATE CASCADE,
    FOREIGN KEY (MaKhuyenMai) REFERENCES KhuyenMai(MaKhuyenMai),
    FOREIGN KEY (MaPhieuDat) REFERENCES PhieuDatPhong(MaPhieu)
);

CREATE TABLE ChiTietHoaDon (
    MaHD varchar(20) NOT NULL,
    MaPhong varchar(10) NOT NULL,
    NgayNhanPhong datetime NOT NULL,
    NgayTraPhong datetime NULL,
    DonGiaPhong decimal(18,2) NOT NULL,
    ThanhTien decimal(18,2) NULL,
    PRIMARY KEY (MaHD, MaPhong, NgayNhanPhong),
    FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD),
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong)
);

CREATE TABLE ChiTietDichVu (
    MaHD varchar(20) NOT NULL,
    MaDV varchar(10) NOT NULL,
    SoLuong int NOT NULL DEFAULT 1,
    DonGia decimal(18,2) NOT NULL DEFAULT 0,
    ThoiGianSuDung datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (MaHD, MaDV, ThoiGianSuDung),
    FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD),
    FOREIGN KEY (MaDV) REFERENCES DichVu(MaDV)
);


-- ============================================================
-- 2. DANH MỤC GỐC
-- ============================================================
INSERT INTO LoaiNhanVien VALUES ('QTV','Quản trị viên'), ('QL','Quản lý'), ('LT','Lễ tân');

INSERT INTO TrangThaiPhong VALUES
('TRONG','Trống'), ('DSD','Đang sử dụng'), ('DDP','Đã đặt'),
('BTRI','Bảo trì'), ('DD','Đang dọn'), ('DA_AN','Đã ẩn');

INSERT INTO LoaiPhong VALUES
('STD','Standard',  500000, 2, 'Tiêu chuẩn'),
('SUP','Superior',  800000, 2, 'Cao cấp'),
('DLX','Deluxe',   1500000, 2, 'Sang trọng'),
('SUI','Suite',    3000000, 4, 'Thượng hạng');

INSERT INTO LoaiDichVu VALUES
('AU','Ẩm thực'), ('SPA','Spa'), ('GT','Giặt ủi'), ('VC','Vận chuyển'), ('K','Giải trí');


-- ============================================================
-- 3. ĐỊA CHỈ
-- Đa dạng: HCM, Hà Nội, Đà Nẵng, nước ngoài (để test khách quốc tế)
-- ============================================================
INSERT INTO DiaChi VALUES
-- Nhân viên (DC0001–DC0010)
('DC0001','12','Nguyễn Huệ','Quận 1','TP. Hồ Chí Minh'),
('DC0002','45','Lê Lợi','Quận 1','TP. Hồ Chí Minh'),
('DC0003','7','Trần Hưng Đạo','Quận 5','TP. Hồ Chí Minh'),
('DC0004','23','Đinh Tiên Hoàng','Quận Bình Thạnh','TP. Hồ Chí Minh'),
('DC0005','88','Cách Mạng Tháng 8','Quận 3','TP. Hồ Chí Minh'),
('DC0006','5','Phan Đình Phùng','Quận Phú Nhuận','TP. Hồ Chí Minh'),
('DC0007','101','Hoàng Văn Thụ','Quận Tân Bình','TP. Hồ Chí Minh'),
('DC0008','67','Bùi Thị Xuân','Quận 1','TP. Hồ Chí Minh'),
('DC0009','34','Nguyễn Thị Minh Khai','Quận 3','TP. Hồ Chí Minh'),
('DC0010','9','Võ Thị Sáu','Quận 3','TP. Hồ Chí Minh'),
-- Khách hàng nội địa (DC0011–DC0030)
('DC0011','100','Pasteur','Quận 1','TP. Hồ Chí Minh'),
('DC0012','22','Hai Bà Trưng','Quận 1','TP. Hồ Chí Minh'),
('DC0013','55','Lý Thường Kiệt','Quận 10','TP. Hồ Chí Minh'),
('DC0014','3','Nguyễn Trãi','Quận 5','TP. Hồ Chí Minh'),
('DC0015','18','Trần Phú','Quận 5','TP. Hồ Chí Minh'),
('DC0016','77','Điện Biên Phủ','Quận Bình Thạnh','TP. Hồ Chí Minh'),
('DC0017','14','Phan Xích Long','Quận Phú Nhuận','TP. Hồ Chí Minh'),
('DC0018','29','Nguyễn Đình Chiểu','Quận 3','TP. Hồ Chí Minh'),
('DC0019','61','Lý Nam Đế','Hoàn Kiếm','Hà Nội'),
('DC0020','8','Hàng Bông','Hoàn Kiếm','Hà Nội'),
('DC0021','4','Bạch Đằng','Hải Châu','Đà Nẵng'),
('DC0022','15','Nguyễn Văn Linh','Hải Châu','Đà Nẵng'),
('DC0023','50','Trần Phú','Nha Trang','Khánh Hòa'),
('DC0024','2','Bến Nghé','Quận 1','TP. Hồ Chí Minh'),
('DC0025','33','Sư Vạn Hạnh','Quận 10','TP. Hồ Chí Minh'),
-- Khách quốc tế (không có địa chỉ VN → MaDiaChi NULL trong KhachHang)
-- Vẫn cần dummy để foreign key hợp lệ nếu dùng
('DC0026','5th Ave','Fifth Avenue','Manhattan','New York, USA'),
('DC0027','10','Orchard Road','Central','Singapore'),
('DC0028','22','Sukhumvit','Watthana','Bangkok, Thailand'),
('DC0029','88','Nanjing Road','Huangpu','Shanghai, China'),
('DC0030','15','Shinjuku','Shinjuku-ku','Tokyo, Japan');


-- ============================================================
-- 4. NHÂN VIÊN
-- Bao phủ: Admin, Quản lý, 5 Lễ tân hoạt động, NV nghỉ phép,
--           NV bị khóa, NV có reset OTP, NV không có ảnh đại diện
-- ============================================================
INSERT INTO NhanVien (MaNV, MaLoaiNhanVien, QuanLy, HoTen, NgaySinh, GioiTinh, SoCMND, SoDienThoai, Email, MaDiaChi, MatKhau, TrangThai, NgayDiLamLai, AnhDaiDien, ResetOTP, ResetOTPExpiry) VALUES
-- Admin (không có quản lý)
('NVAM25001','QTV', NULL,        'Nguyễn Quang Admin',  '1985-03-15','Nam','001085000001','0909100001','admin@hotel.com',   'DC0001','$2b$10$adminHashXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, 'avatar/admin.jpg', NULL, NULL),
-- Quản lý (báo cáo admin)
('NVQL25001','QL',  'NVAM25001', 'Trần Thị Hồng Quản',  '1990-07-20','Nữ', '079190000002','0918100002','manager@hotel.com', 'DC0002','$2b$10$managerHashXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, 'avatar/ql01.jpg',  NULL, NULL),
-- Lễ tân hoạt động bình thường
('NVLT25001','LT',  'NVQL25001', 'Lê Văn An',           '1998-01-10','Nam','079198000003','0901100003','letan1@hotel.com',  'DC0003','$2b$10$lt1HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, 'avatar/lt01.jpg',  NULL, NULL),
('NVLT25002','LT',  'NVQL25001', 'Phạm Thị Bình',       '1999-04-25','Nữ', '079199000004','0902100004','letan2@hotel.com',  'DC0004','$2b$10$lt2HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, 'avatar/lt02.jpg',  NULL, NULL),
('NVLT25003','LT',  'NVQL25001', 'Ngô Thị Cẩm',         '1997-09-30','Nữ', '079197000005','0903100005','letan3@hotel.com',  'DC0005','$2b$10$lt3HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, NULL,              NULL, NULL),
('NVLT25004','LT',  'NVQL25001', 'Hoàng Minh Đức',      '2000-11-05','Nam','079200000006','0904100006','letan4@hotel.com',  'DC0006','$2b$10$lt4HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, NULL,              NULL, NULL),
('NVLT25005','LT',  'NVQL25001', 'Vũ Thị Emilia',       '1996-06-15','Nữ', '079196000007','0905100007','letan5@hotel.com',  'DC0007','$2b$10$lt5HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, 'avatar/lt05.jpg',  NULL, NULL),
-- Lễ tân đang nghỉ phép có ngày đi làm lại
('NVLT25006','LT',  'NVQL25001', 'Đặng Quốc Phong',     '1995-02-28','Nam','079195000008','0906100008','letan6@hotel.com',  'DC0008','$2b$10$lt6HashXXXXXXXXXXXXXXXX','NGHI_PHEP',    '2026-05-20', NULL, NULL, NULL),
-- Lễ tân bị tạm ngưng (nghỉ dài / vi phạm)
('NVLT24001','LT',  'NVQL25001', 'Trịnh Thị Giang',     '1993-08-12','Nữ', '079193000009','0907100009','giang.lt@hotel.com','DC0009','$2b$10$lt7HashXXXXXXXXXXXXXXXX','NGHI_VIEC',    NULL, NULL, NULL, NULL),
-- Lễ tân có OTP reset đang hợp lệ
('NVLT25007','LT',  'NVQL25001', 'Bùi Văn Hùng',        '2001-12-01','Nam','079201000010','0908100010','hung.lt@hotel.com', 'DC0010','$2b$10$lt8HashXXXXXXXXXXXXXXXX','DANG_LAM_VIEC', NULL, NULL, '483921', '2026-05-08 23:59:00');


-- ============================================================
-- 5. KHÁCH HÀNG
-- Bao phủ: Thành viên Vàng/Bạch Kim/Bạc, khách mới (0 điểm),
--           khách quốc tế (địa chỉ NULL), khách VIP, khách tái phạm hủy
-- ============================================================
INSERT INTO KhachHang VALUES
-- Khách VIP - Bạch Kim, nhiều điểm
('KH00001','Nguyễn Thành Long',  '1980-05-10','Nam','001080001001','0911200001','long.vip@gmail.com',   'DC0011','Khách VIP, ưu tiên phòng Suite',  15000,'Bạch Kim'),
-- Khách Vàng
('KH00002','Trần Thị Mai Anh',   '1988-09-22','Nữ', '079188002002','0912200002','maianh@gmail.com',     'DC0012','Dị ứng lông thú',                  8500, 'Vàng'),
('KH00003','Lê Quang Bảo',       '1975-03-17','Nam','001075003003','0913200003','bao.le@gmail.com',      'DC0013', NULL,                               6200, 'Vàng'),
-- Khách Bạc
('KH00004','Phạm Thị Cẩm Tú',   '1992-07-04','Nữ', '079192004004','0914200004','camtu@gmail.com',      'DC0014', NULL,                               2800, 'Bạc'),
('KH00005','Hoàng Văn Dũng',     '1990-12-30','Nam','001090005005','0915200005','dunghoang@gmail.com',  'DC0015','Phòng không hút thuốc',              1500, 'Bạc'),
-- Khách mới, chưa có hạng
('KH00006','Võ Minh Khoa',       '2000-02-14','Nam','079200006006','0916200006','khoa.vo@gmail.com',    'DC0016', NULL,                               0,    NULL),
('KH00007','Ngô Thị Lan',        '1998-08-08','Nữ', '079198007007','0917200007','lan.ngo@gmail.com',   'DC0017', NULL,                               0,    NULL),
('KH00008','Đỗ Quốc Minh',       '1985-06-01','Nam','001085008008','0918200008','minh.do@gmail.com',   'DC0018', NULL,                               350,  NULL),
-- Khách Hà Nội
('KH00009','Đinh Thị Nga',       '1983-11-19','Nữ', '001083009009','0919200009','nga.dinh@gmail.com',  'DC0019', NULL,                               900,  'Bạc'),
-- Khách Đà Nẵng
('KH00010','Bùi Thanh Phúc',     '1979-04-23','Nam','048079010010','0920200010','phuc.bui@gmail.com',  'DC0020','Hay đặt phòng dịp lễ',               5000, 'Vàng'),
-- Khách quốc tế (địa chỉ NULL - không có địa chỉ VN)
('KH00011','James Wilson',       '1977-07-04','Nam', NULL,          '+14155550001','james.w@gmail.com', NULL,    'US Citizen, passport: A12345678',    0,    NULL),
('KH00012','Nattapong Somchai',  '1990-01-15','Nam', NULL,          '+66812345678','natta@gmail.com',   NULL,    'Thai citizen, passport: TH9876543',  0,    NULL),
('KH00013','Yuki Tanaka',        '1985-03-30','Nữ',  NULL,          '+8190-1234-5678','yuki@gmail.com', NULL,    'Japanese citizen',                   1200, 'Bạc'),
('KH00014','Wang Fang',          '1993-09-09','Nữ',  NULL,          '+8613812345678','wfang@gmail.com', NULL,    'Chinese citizen, prefer twin bed',   0,    NULL),
-- Khách hay hủy phòng (để test case hủy đặt phòng)
('KH00015','Lý Thị Oanh',       '1995-05-05','Nữ', '079195015015','0925200015','oanh.ly@gmail.com',   'DC0021','Đã hủy phòng 2 lần trước',           200,  NULL),
-- Khách doanh nghiệp (xuất hóa đơn VAT)
('KH00016','Công ty TNHH ABC',   NULL,        NULL,  '0301234567',  '0286012345', 'billing@abc.com.vn','DC0022','Xuất hóa đơn VAT, MST: 0301234567', 3000, 'Bạc'),
-- Khách sinh nhật trong tháng (để test KM sinh nhật)
('KH00017','Trương Văn Phát',   '1991-05-12','Nam','079191017017','0927200017','phat.truong@gmail.com','DC0023','Sinh nhật tháng 5',                  700,  NULL),
-- Khách đang ở (cần cho HoaDon DSD)
('KH00018','Sakura Lee',         '1988-06-20','Nữ',  NULL,          '+6591234567','sakura@gmail.com',  NULL,    'Singapore citizen',                  0,    NULL),
('KH00019','Phùng Đại Nghĩa',   '1970-10-10','Nam','001070019019','0929200019','nghia.phung@gmail.com','DC0024','Khách cũ, yêu cầu phòng cao tầng',  9800, 'Bạch Kim'),
-- Khách mới không đủ thông tin (test NULL fields)
('KH00020','Khách Vãng Lai',     NULL,        NULL,  NULL,          NULL,         NULL,                NULL,    'Khách không đặt trước, thanh toán tiền mặt', 0, NULL);


-- ============================================================
-- 6. PHÒNG
-- Bao phủ tất cả loại phòng × tất cả trạng thái
-- ============================================================
INSERT INTO Phong VALUES
-- Tầng 1: Standard (8 phòng - đủ 6 trạng thái)
('P101','TRONG', 'STD','Tầng 1, hướng sân, giường đôi'),
('P102','DSD',   'STD','Tầng 1, hướng sân'),
('P103','DD',    'STD','Tầng 1, vừa trả phòng sáng nay'),
('P104','TRONG', 'STD','Tầng 1, hướng đường'),
('P105','DDP',   'STD','Tầng 1, đã đặt trước'),
('P106','DSD',   'STD','Tầng 1, khách đang dùng'),
('P107','BTRI',  'STD','Tầng 1, đang sửa vòi hoa sen'),
('P108','DA_AN', 'STD','Tầng 1, phòng ẩn khỏi hệ thống'),
-- Tầng 2: Superior (8 phòng)
('P201','TRONG', 'SUP','Tầng 2, view thành phố'),
('P202','TRONG', 'SUP','Tầng 2, view thành phố, 2 giường đơn'),
('P203','DSD',   'SUP','Tầng 2, khách VIP đang ở'),
('P204','DSD',   'SUP','Tầng 2, khách đoàn'),
('P205','DD',    'SUP','Tầng 2, nhân viên đang dọn'),
('P206','TRONG', 'SUP','Tầng 2, sẵn sàng nhận khách'),
('P207','DDP',   'SUP','Tầng 2, đặt trước cho khách quốc tế'),
('P208','BTRI',  'SUP','Tầng 2, hỏng điều hòa, chờ kỹ thuật'),
-- Tầng 3: Deluxe (4 phòng)
('P301','TRONG', 'DLX','Tầng 3, Deluxe, view hồ bơi'),
('P302','DSD',   'DLX','Tầng 3, Deluxe, khách dài hạn'),
('P303','DDP',   'DLX','Tầng 3, Deluxe, đặt trước cuối tuần'),
('P304','BTRI',  'DLX','Tầng 3, Deluxe, đang sơn lại'),
-- Tầng 4: Suite (4 phòng)
('P401','TRONG', 'SUI','Tầng 4, Suite Tổng thống, view panorama'),
('P402','DSD',   'SUI','Tầng 4, Suite Thương gia, đang có khách VIP'),
('P403','DDP',   'SUI','Tầng 4, Suite Gia đình, đặt trước hôm nay'),
('P404','BTRI',  'SUI','Tầng 4, Suite, đang nâng cấp nội thất');


-- ============================================================
-- 7. DỊCH VỤ
-- Bao phủ: đủ 5 loại, có dịch vụ ngưng hoạt động, giá cao/thấp
-- ============================================================
INSERT INTO DichVu VALUES
-- Ẩm thực
('DV001','Nước suối Aqua 500ml',     15000, 'AU','Hoạt động','Chai 500ml'),
('DV002','Nước ngọt Pepsi',          20000, 'AU','Hoạt động','Lon 330ml'),
('DV003','Bia Heineken',             35000, 'AU','Hoạt động','Lon 330ml'),
('DV004','Buffet Sáng',             200000, 'AU','Hoạt động','Vé/người, 6h-10h'),
('DV005','Cơm phần Việt Nam',        80000, 'AU','Hoạt động','Giao tận phòng'),
('DV006','Set Ăn Sang Trọng',       450000, 'AU','Hoạt động','Dành cho 2 người'),
('DV007','Rượu vang đỏ Pháp',       850000, 'AU','Hoạt động','Chai 750ml'),
('DV008','Minibar Combo (cũ)',       150000, 'AU','Ngưng hoạt động','Không còn kinh doanh'),
-- Spa
('DV009','Massage body 60 phút',    350000, 'SPA','Hoạt động','Theo lịch, đặt trước 2h'),
('DV010','Massage body 90 phút',    500000, 'SPA','Hoạt động','Theo lịch, đặt trước 2h'),
('DV011','Chăm sóc da mặt',        280000, 'SPA','Hoạt động','45 phút'),
('DV012','Tắm thảo dược',          400000, 'SPA','Hoạt động','Bồn tắm tại phòng'),
-- Giặt ủi
('DV013','Giặt ủi áo sơ mi',        30000, 'GT','Hoạt động','Trả trong 4h'),
('DV014','Giặt ủi quần tây',        35000, 'GT','Hoạt động','Trả trong 4h'),
('DV015','Giặt ủi nhanh (2h)',      80000, 'GT','Hoạt động','Phụ thu nhanh'),
-- Vận chuyển
('DV016','Đưa đón sân bay (nội thành)',250000,'VC','Hoạt động','Xe 4 chỗ, đặt trước 3h'),
('DV017','Thuê xe máy theo ngày',   150000, 'VC','Hoạt động','Có mũ bảo hiểm'),
('DV018','Tour thành phố nửa ngày', 350000, 'VC','Hoạt động','Xuất phát 8h hoặc 14h'),
-- Giải trí
('DV019','Vé bể bơi (ngoài gói)',    50000, 'K','Hoạt động','Ngày/lượt'),
('DV020','Cho thuê xe đạp',          80000, 'K','Hoạt động','Theo ngày'),
('DV021','Phòng karaoke 2h',        300000, 'K','Hoạt động','Tối đa 10 người'),
('DV022','Vé phim chiếu phòng',     100000, 'K','Ngưng hoạt động','Thiết bị hỏng');


-- ============================================================
-- 8. KHUYẾN MÃI
-- Bao phủ: đang diễn ra, sắp tới, đã hết hạn, % và cố định,
--           theo phòng và theo hóa đơn
-- ============================================================
INSERT INTO KhuyenMai VALUES
-- Đang diễn ra (NgayBatDau <= hôm nay <= NgayKetThuc)
('KM2026SUMMER','Hè Vui Vẻ 2026',     '15%',    '2026-05-01','2026-07-31','Theo phòng',   'Đang diễn ra','Giảm 15% tất cả loại phòng mùa hè'),
('KM2026WKEND', 'Cuối Tuần Vui',      '10%',    '2026-05-01','2026-12-31','Theo phòng',   'Đang diễn ra','Giảm 10% đặt phòng cuối tuần'),
('KM2026VIP',   'Ưu Đãi Bạch Kim',   '20%',    '2026-01-01','2026-12-31','Theo hóa đơn', 'Đang diễn ra','Dành cho thành viên Bạch Kim'),
('KM2026BDAY',  'Sinh Nhật Vui',      '100000', '2026-01-01','2026-12-31','Theo hóa đơn', 'Đang diễn ra','Giảm 100,000đ cho khách sinh nhật trong tháng'),
('KM2026SPA',   'Combo Spa Giảm 20%', '20%',    '2026-04-15','2026-06-15','Theo dịch vụ','Đang diễn ra','Giảm 20% dịch vụ Spa khi ở tối thiểu 2 đêm'),
-- Sắp diễn ra
('KM2026XMAS',  'Giáng Sinh An Lành', '25%',    '2026-12-20','2026-12-26','Theo phòng',   'Sắp diễn ra','Giảm 25% dịp lễ Giáng sinh'),
('KM2026NY',    'Chào Năm Mới 2027',  '30%',    '2026-12-31','2027-01-02','Theo phòng',   'Sắp diễn ra','Giảm 30% đêm giao thừa và mùng 1'),
-- Đã hết hạn (để test hóa đơn lịch sử vẫn hiển thị đúng)
('KM2025TET',   'Tết Nguyên Đán 2025','20%',    '2025-01-25','2025-02-05','Theo phòng',   'Đã kết thúc','Khuyến mãi Tết 2025'),
('KM2025LABOR', 'Nghỉ Lễ 30/4-1/5',  '15%',    '2025-04-28','2025-05-02','Theo hóa đơn', 'Đã kết thúc','Lễ 30 tháng 4 năm 2025');


-- ============================================================
-- 9. HỢP ĐỒNG NHÂN VIÊN
-- Bao phủ: đang hiệu lực, hết hạn, không thời hạn, nhiều hợp đồng/NV
-- ============================================================
INSERT INTO HopDong (MaNV, LoaiHD, NgayKy, NgayHetHan, LuongCoBan, TrangThai) VALUES
-- Admin - không thời hạn
('NVAM25001','Không thời hạn','2020-01-01', NULL,         25000000,'HIEU_LUC'),
-- Quản lý - dài hạn
('NVQL25001','Có thời hạn',   '2022-06-01','2025-05-31',  18000000,'HET_HAN'),
('NVQL25001','Có thời hạn',   '2025-06-01','2027-05-31',  20000000,'HIEU_LUC'),
-- Lễ tân đang làm
('NVLT25001','Có thời hạn',   '2025-01-15','2026-01-14',   9000000,'HET_HAN'),
('NVLT25001','Có thời hạn',   '2026-01-15','2027-01-14',  10000000,'HIEU_LUC'),
('NVLT25002','Có thời hạn',   '2025-03-01','2027-02-28',   9500000,'HIEU_LUC'),
('NVLT25003','Có thời hạn',   '2024-09-01','2026-08-31',   9000000,'HIEU_LUC'),
('NVLT25004','Có thời hạn',   '2025-06-01','2027-05-31',   9200000,'HIEU_LUC'),
('NVLT25005','Có thời hạn',   '2024-07-01','2026-06-30',   9000000,'HIEU_LUC'),
-- Lễ tân nghỉ phép
('NVLT25006','Có thời hạn',   '2023-04-01','2026-03-31',   8800000,'HET_HAN'),
('NVLT25006','Có thời hạn',   '2026-04-01','2028-03-31',   9500000,'HIEU_LUC'),
-- Lễ tân nghỉ việc (hợp đồng đã thanh lý)
('NVLT24001','Có thời hạn',   '2022-01-01','2024-12-31',   8500000,'DA_THANH_LY'),
-- Lễ tân có OTP
('NVLT25007','Thử việc',      '2026-03-01','2026-05-31',   7000000,'HIEU_LUC');


-- ============================================================
-- 10. LỊCH LÀM VIỆC (tuần hiện tại + 1 tuần tới)
-- Bao phủ: đủ 3 ca, NV nghỉ phép không có lịch
-- ============================================================
INSERT INTO LichLamViec (MaNV, NgayLam, CaLam, GhiChu) VALUES
-- Tuần 2026-05-04 đến 2026-05-10
('NVLT25001','2026-05-04',1,'Ca sáng thứ 2'),
('NVLT25002','2026-05-04',2,'Ca chiều thứ 2'),
('NVLT25003','2026-05-04',3,'Ca tối thứ 2'),
('NVLT25004','2026-05-05',1,'Ca sáng thứ 3'),
('NVLT25005','2026-05-05',2,'Ca chiều thứ 3'),
('NVLT25007','2026-05-05',3,'Ca tối thứ 3'),
('NVLT25001','2026-05-06',2,'Ca chiều thứ 4'),
('NVLT25002','2026-05-06',3,'Ca tối thứ 4'),
('NVLT25003','2026-05-07',1,'Ca sáng thứ 5'),
('NVLT25004','2026-05-07',3,'Ca tối thứ 5'),
('NVLT25005','2026-05-08',1,'Ca sáng thứ 6 - hôm nay'),
('NVLT25007','2026-05-08',2,'Ca chiều thứ 6 - hôm nay'),
('NVLT25001','2026-05-09',1,'Ca sáng thứ 7'),
('NVLT25002','2026-05-09',2,'Ca chiều thứ 7'),
('NVLT25003','2026-05-09',3,'Ca tối thứ 7'),
('NVLT25004','2026-05-10',1,'Ca sáng Chủ nhật'),
('NVLT25005','2026-05-10',3,'Ca tối Chủ nhật'),
-- Tuần 2026-05-11 đến 2026-05-17
('NVLT25001','2026-05-11',1,NULL),
('NVLT25002','2026-05-11',2,NULL),
('NVLT25003','2026-05-12',1,NULL),
('NVLT25004','2026-05-12',3,NULL),
('NVLT25005','2026-05-13',2,NULL),
('NVLT25007','2026-05-13',1,NULL),
('NVLT25001','2026-05-14',3,NULL),
('NVLT25002','2026-05-15',1,NULL),
('NVLT25003','2026-05-15',2,NULL),
('NVLT25004','2026-05-16',1,'Ca sáng cuối tuần'),
('NVLT25005','2026-05-16',3,'Ca tối cuối tuần'),
('NVLT25001','2026-05-17',2,NULL),
('NVLT25007','2026-05-17',1,NULL);
-- Ghi chú: NVLT25006 đang nghỉ phép nên không có lịch


-- ============================================================
-- 11. PHIẾU ĐẶT PHÒNG
-- Bao phủ: CHO_NHAN, DA_NHAN, DA_HUY, DA_CHECKIN, khách quốc tế,
--           đặt ngắn ngày / dài ngày, có/không cọc, có khách đi cùng
-- ============================================================
INSERT INTO PhieuDatPhong VALUES
-- Đặt phòng đã nhận (đang ở) - liên kết với HoaDon DSD
('PDP2026001','P102','KH00001','NVLT25001','2026-05-01','2026-05-06','2026-05-09', 1500000,2,'DA_NHAN',  'Nguyễn Thị Vợ - CMND 001088002001'),
('PDP2026002','P106','KH00019','NVLT25002','2026-05-02','2026-05-07','2026-05-10', 1000000,1,'DA_NHAN',  NULL),
('PDP2026003','P203','KH00002','NVLT25001','2026-05-03','2026-05-08','2026-05-11', 800000, 2,'DA_NHAN',  'Trần Văn Chồng - CMND 079185003003'),
('PDP2026004','P204','KH00018','NVLT25005','2026-05-04','2026-05-08','2026-05-10', 800000, 1,'DA_NHAN',  NULL),
('PDP2026005','P302','KH00013','NVLT25002','2026-05-05','2026-05-08','2026-05-12', 3000000,2,'DA_NHAN',  'Tanaka Kenji - Passport: JA6543210'),
('PDP2026006','P402','KH00019','NVLT25001','2026-04-15','2026-04-20','2026-04-25', 6000000,4,'DA_NHAN',  'Gia đình 4 người'),
-- Đặt phòng đang chờ nhận (hôm nay hoặc tương lai)
('PDP2026007','P105','KH00004','NVLT25003','2026-05-07','2026-05-08','2026-05-10', 500000, 2,'CHO_NHAN', NULL),
('PDP2026008','P207','KH00011','NVLT25004','2026-05-06','2026-05-09','2026-05-14', 800000, 1,'CHO_NHAN', NULL),
('PDP2026009','P303','KH00010','NVLT25005','2026-05-07','2026-05-10','2026-05-13', 1500000,2,'CHO_NHAN', 'Bùi Thị Thu - CMND 048085009009'),
('PDP2026010','P401','KH00001','NVLT25001','2026-05-07','2026-05-15','2026-05-20', 6000000,2,'CHO_NHAN', NULL),
('PDP2026011','P403','KH00016','NVLT25007','2026-05-08','2026-05-09','2026-05-11', 3000000,3,'CHO_NHAN', 'Nhân viên công ty - xuất VAT'),
-- Đặt phòng đã hủy (các loại lý do)
('PDP2025001','P101','KH00015','NVLT25003','2025-12-01','2025-12-05','2025-12-07', 250000, 1,'DA_HUY',  'Hủy do bận công tác'),
('PDP2025002','P201','KH00015','NVLT25002','2026-02-10','2026-02-14','2026-02-16', 400000, 2,'DA_HUY',  'Hủy trước 24h - hoàn cọc 50%'),
('PDP2025003','P302','KH00007','NVLT25001','2026-03-01','2026-03-05','2026-03-08', 0,      1,'DA_HUY',  'Không cọc, hủy không phạt'),
-- Đặt phòng dài ngày (khách tháng)
('PDP2026012','P104','KH00003','NVLT25004','2026-04-01','2026-04-01','2026-04-30', 5000000,1,'DA_NHAN', 'Thuê dài hạn 1 tháng');


-- ============================================================
-- 12. HÓA ĐƠN
-- Bao phủ: ĐÃ THANH TOÁN, CHƯA THANH TOÁN, ĐÃ HỦY,
--           có/không KM, có/không PhieuDat, nhiều phòng, tiền lẻ
-- ============================================================
INSERT INTO HoaDon VALUES
-- [HD001] Đã thanh toán - KM Tết 2025 - khách VIP dài hạn tháng 4
('HD2026001','KH00003','NVLT25004','KM2025LABOR','PDP2026012',
 '2026-04-30 11:00:00', 15000000,0,2250000,1275000,14025000,'DA_THANH_TOAN',''),

-- [HD002] Đang ở - KM mùa hè - khách VIP Suite
('HD2026002','KH00001','NVLT25001','KM2026VIP','PDP2026001',
 '2026-05-06 14:00:00', 0,0,0,0,0,'CHUA_THANH_TOAN','Nguyễn Thị Vợ'),

-- [HD003] Đang ở - không KM - khách hạng Bạch Kim
('HD2026003','KH00019','NVLT25002', NULL,'PDP2026002',
 '2026-05-07 14:30:00', 0,0,0,0,0,'CHUA_THANH_TOAN', NULL),

-- [HD004] Đang ở - Superior - khách Vàng có KM
('HD2026004','KH00002','NVLT25001','KM2026SUMMER','PDP2026003',
 '2026-05-08 08:00:00', 0,0,0,0,0,'CHUA_THANH_TOAN','Trần Văn Chồng'),

-- [HD005] Đang ở - khách Singapore - không phiếu KM
('HD2026005','KH00018','NVLT25005', NULL,'PDP2026004',
 '2026-05-08 10:00:00', 0,0,0,0,0,'CHUA_THANH_TOAN', NULL),

-- [HD006] Đang ở - Deluxe - khách Nhật
('HD2026006','KH00013','NVLT25002','KM2026SPA','PDP2026005',
 '2026-05-08 12:00:00', 0,0,0,0,0,'CHUA_THANH_TOAN','Tanaka Kenji'),

-- [HD007] Đã thanh toán - Suite VIP dịp 4/2026
('HD2026007','KH00019','NVLT25001','KM2026VIP','PDP2026006',
 '2026-04-25 12:00:00', 15000000,1200000,3240000,1296000,14256000,'DA_THANH_TOAN','Gia đình 4 người'),

-- [HD008] Chưa thanh toán - Đặt trước hôm nay (walk-in)
('HD2026008','KH00017','NVLT25007','KM2026BDAY', NULL,
 '2026-05-08 13:00:00', 800000,35000,100000,73500,808500,'CHUA_THANH_TOAN', NULL),

-- [HD009] Đã thanh toán - không KM - Standard đơn giản - trả tiền mặt
('HD2026009','KH00006','NVLT25003', NULL, NULL,
 '2026-04-10 11:30:00', 1000000,0,0,100000,1100000,'DA_THANH_TOAN', NULL),

-- [HD010] Đã hủy - hoàn trả
('HD2026010','KH00015','NVLT25002', NULL,'PDP2025002',
 '2026-02-14 15:00:00', 1600000,0,0,0,0,'DA_HUY', NULL),

-- [HD011] Đã thanh toán - nhiều dịch vụ - KM cuối tuần
('HD2026011','KH00005','NVLT25005','KM2026WKEND', NULL,
 '2026-04-20 12:00:00', 1500000,730000,225000,200500,2204500,'DA_THANH_TOAN', NULL),

-- [HD012] Đang ở - dài hạn tháng 4 đã trả
('HD2026012','KH00003','NVLT25004', NULL,'PDP2026012',
 '2026-04-01 14:00:00', 15000000,0,0,1500000,16500000,'DA_THANH_TOAN', NULL),

-- [HD013] Chưa thanh toán - Doanh nghiệp, xuất VAT
('HD2026013','KH00016','NVLT25007', NULL,'PDP2026011',
 '2026-05-08 09:00:00', 6000000,0,0,600000,6600000,'CHUA_THANH_TOAN','Nhân viên ABC'),

-- [HD014] Đã thanh toán - khách Mỹ, không phiếu đặt, walk-in
('HD2026014','KH00011','NVLT25001', NULL, NULL,
 '2026-03-15 16:00:00', 2400000,350000,0,275000,3025000,'DA_THANH_TOAN', NULL),

-- [HD015] Đã thanh toán - khách Thái, trả thêm dịch vụ Spa
('HD2026015','KH00012','NVLT25003','KM2026SPA', NULL,
 '2026-04-05 10:00:00', 2500000,700000,640000,256000,2816000,'DA_THANH_TOAN', NULL);


-- ============================================================
-- 13. CHI TIẾT HÓA ĐƠN (PHÒNG)
-- ============================================================
INSERT INTO ChiTietHoaDon VALUES
-- HD001 - P104 tháng 4 (30 đêm × 500,000)
('HD2026001','P104','2026-04-01 14:00:00','2026-04-30 11:00:00',500000,15000000),

-- HD002 - P102 đang ở (chưa trả phòng)
('HD2026002','P102','2026-05-06 14:00:00', NULL, 500000, NULL),

-- HD003 - P106 đang ở
('HD2026003','P106','2026-05-07 14:30:00', NULL, 500000, NULL),

-- HD004 - P203 đang ở
('HD2026004','P203','2026-05-08 08:00:00', NULL, 800000, NULL),

-- HD005 - P204 đang ở
('HD2026005','P204','2026-05-08 10:00:00', NULL, 800000, NULL),

-- HD006 - P302 đang ở
('HD2026006','P302','2026-05-08 12:00:00', NULL, 1500000, NULL),

-- HD007 - P402 Suite VIP 5 đêm (5 × 3,000,000)
('HD2026007','P402','2026-04-20 14:00:00','2026-04-25 12:00:00',3000000,15000000),

-- HD008 - P201 walk-in 1 đêm (hôm nay)
('HD2026008','P201','2026-05-08 13:00:00','2026-05-09 11:00:00',800000,800000),

-- HD009 - P101 Standard 2 đêm
('HD2026009','P101','2026-04-08 14:00:00','2026-04-10 11:00:00',500000,1000000),

-- HD010 - P201 đã hủy
('HD2026010','P201','2026-02-14 15:00:00','2026-02-16 11:00:00',800000,1600000),

-- HD011 - P301 Deluxe 1 đêm cuối tuần
('HD2026011','P301','2026-04-19 14:00:00','2026-04-20 11:00:00',1500000,1500000),

-- HD012 - P104 dài hạn tháng 4 (30 đêm × 500,000)
('HD2026012','P104','2026-04-01 14:00:00','2026-04-30 11:00:00',500000,15000000),

-- HD013 - P403 Suite doanh nghiệp 2 đêm (2 × 3,000,000)
('HD2026013','P403','2026-05-09 14:00:00','2026-05-11 11:00:00',3000000,6000000),

-- HD014 - P202 Superior 3 đêm (3 × 800,000)
('HD2026014','P202','2026-03-12 14:00:00','2026-03-15 12:00:00',800000,2400000),

-- HD015 - P205 Superior 3 đêm - khách Thái (3 × 800,000 → 2,500,000 sau KM phòng)
('HD2026015','P205','2026-04-02 14:00:00','2026-04-05 11:00:00',800000,2400000);


-- ============================================================
-- 14. CHI TIẾT DỊCH VỤ
-- Bao phủ: nhiều loại DV / hóa đơn, số lượng > 1, dịch vụ nhiều lần,
--           dịch vụ giá cao, KM spa áp dụng
-- ============================================================
INSERT INTO ChiTietDichVu VALUES
-- HD002 - Khách VIP đang ở: nước suối, bia, buffet sáng
('HD2026002','DV001',4, 15000,'2026-05-06 16:00:00'),
('HD2026002','DV003',2, 35000,'2026-05-06 20:00:00'),
('HD2026002','DV004',2,200000,'2026-05-07 07:30:00'),
('HD2026002','DV004',2,200000,'2026-05-08 07:30:00'),
-- HD004 - Khách Superior: buffet sáng, giặt ủi
('HD2026004','DV004',2,200000,'2026-05-08 08:00:00'),
('HD2026004','DV013',1, 30000,'2026-05-08 09:00:00'),
-- HD006 - Khách Nhật Deluxe: SPA, buffet, nước
('HD2026006','DV010',1,500000,'2026-05-08 10:00:00'),
('HD2026006','DV011',1,280000,'2026-05-09 10:00:00'),
('HD2026006','DV004',2,200000,'2026-05-09 07:30:00'),
('HD2026006','DV001',2, 15000,'2026-05-08 14:00:00'),
-- HD007 - Suite VIP: rượu vang, massage, buffet (đã thanh toán)
('HD2026007','DV007',1,850000,'2026-04-20 20:00:00'),
('HD2026007','DV009',2,350000,'2026-04-21 10:00:00'),
('HD2026007','DV004',4,200000,'2026-04-21 07:30:00'),
-- HD008 - Walk-in sinh nhật: bia
('HD2026008','DV003',1, 35000,'2026-05-08 21:00:00'),
-- HD011 - Nhiều dịch vụ: massage, giặt ủi, xe đạp, bia
('HD2026011','DV009',1,350000,'2026-04-19 16:00:00'),
('HD2026011','DV013',2, 30000,'2026-04-19 18:00:00'),
('HD2026011','DV020',1, 80000,'2026-04-20 07:00:00'),
('HD2026011','DV003',3, 35000,'2026-04-19 21:00:00'),
('HD2026011','DV004',2,200000,'2026-04-20 07:30:00'),
-- HD014 - Khách Mỹ walk-in: đưa đón sân bay, nước
('HD2026014','DV016',1,250000,'2026-03-12 16:00:00'),
('HD2026014','DV001',4, 15000,'2026-03-13 10:00:00'),
-- HD015 - Khách Thái: Spa combo (áp dụng KM2026SPA), vận chuyển
('HD2026015','DV009',1,350000,'2026-04-03 10:00:00'),
('HD2026015','DV010',1,500000,'2026-04-04 10:00:00'),
('HD2026015','DV018',1,350000,'2026-04-02 14:00:00');


-- ============================================================
-- 15. LỊCH SỬ THAO TÁC
-- Bao phủ: đăng nhập, check-in, check-out, hủy, cập nhật, xuất báo cáo
-- ============================================================
INSERT INTO LichSuThaoTac (MaNV, ThoiGian, HanhDong, MoTaChiTiet) VALUES
-- Đăng nhập
('NVAM25001','2026-05-08 07:00:00','DANG_NHAP','Admin đăng nhập hệ thống'),
('NVQL25001','2026-05-08 07:30:00','DANG_NHAP','Quản lý đăng nhập'),
('NVLT25001','2026-05-08 08:00:00','DANG_NHAP','Lễ tân 1 đăng nhập ca sáng'),
('NVLT25005','2026-05-08 08:01:00','DANG_NHAP','Lễ tân 5 đăng nhập ca sáng'),
-- Check-in
('NVLT25001','2026-05-08 08:15:00','CHECK_IN','Check-in KH00002 - P203 - PDP2026003'),
('NVLT25005','2026-05-08 10:05:00','CHECK_IN','Check-in KH00018 - P204 - PDP2026004'),
('NVLT25005','2026-05-08 12:10:00','CHECK_IN','Check-in KH00013 - P302 - PDP2026005'),
-- Walk-in
('NVLT25007','2026-05-08 13:05:00','WALK_IN','Walk-in KH00017 - P201 - HD2026008 (sinh nhật)'),
-- Cập nhật phòng
('NVQL25001','2026-05-08 09:00:00','CAP_NHAT_PHONG','Cập nhật trạng thái P103 → Đang dọn'),
('NVQL25001','2026-05-08 10:30:00','CAP_NHAT_PHONG','Cập nhật P208 → Bảo trì (hỏng điều hòa)'),
-- Check-out
('NVLT25001','2026-04-25 11:30:00','CHECK_OUT','Check-out KH00019 - P402 - HD2026007 - Thu 14,256,000đ'),
('NVLT25004','2026-04-10 11:45:00','CHECK_OUT','Check-out KH00006 - P101 - HD2026009 - Thu 1,100,000đ'),
('NVLT25005','2026-04-20 11:30:00','CHECK_OUT','Check-out KH00005 - P301 - HD2026011 - Thu 2,204,500đ'),
-- Hủy đặt phòng
('NVLT25002','2026-02-14 15:30:00','HUY_DAT_PHONG','Hủy PDP2025002 theo yêu cầu KH00015 - trừ 50% cọc'),
-- Tạo khuyến mãi
('NVAM25001','2026-04-28 09:00:00','TAO_KHUYEN_MAI','Tạo KM2026SUMMER - Hè Vui Vẻ 2026'),
-- Xuất báo cáo
('NVQL25001','2026-05-01 09:00:00','XUAT_BAO_CAO','Xuất báo cáo doanh thu tháng 4/2026'),
('NVAM25001','2026-05-08 08:30:00','XUAT_BAO_CAO','Xuất báo cáo nhân viên tuần 2026-W19'),
-- Reset OTP
('NVLT25007','2026-05-08 20:00:00','RESET_OTP','Gửi OTP reset mật khẩu cho NVLT25007'),
-- Thao tác hệ thống không có nhân viên (auto)
(NULL,        '2026-05-08 00:00:00','AUTO_BACKUP','Backup tự động hàng ngày lúc 00:00');


-- ============================================================
-- KIỂM TRA NHANH DỮ LIỆU
-- ============================================================
SELECT 'DiaChi'         AS Bang, COUNT(*) AS SoBanGhi FROM DiaChi
UNION ALL SELECT 'NhanVien',    COUNT(*) FROM NhanVien
UNION ALL SELECT 'KhachHang',   COUNT(*) FROM KhachHang
UNION ALL SELECT 'Phong',       COUNT(*) FROM Phong
UNION ALL SELECT 'DichVu',      COUNT(*) FROM DichVu
UNION ALL SELECT 'KhuyenMai',   COUNT(*) FROM KhuyenMai
UNION ALL SELECT 'HopDong',     COUNT(*) FROM HopDong
UNION ALL SELECT 'LichLamViec', COUNT(*) FROM LichLamViec
UNION ALL SELECT 'PhieuDatPhong',COUNT(*) FROM PhieuDatPhong
UNION ALL SELECT 'HoaDon',      COUNT(*) FROM HoaDon
UNION ALL SELECT 'ChiTietHoaDon',COUNT(*) FROM ChiTietHoaDon
UNION ALL SELECT 'ChiTietDichVu',COUNT(*) FROM ChiTietDichVu
UNION ALL SELECT 'LichSuThaoTac',COUNT(*) FROM LichSuThaoTac;