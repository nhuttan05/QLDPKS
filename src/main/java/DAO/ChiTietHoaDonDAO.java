package DAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ConnectDB.DatabaseConnection;
import Entity.ChiTietHoaDon;
import enums.TrangThaiHoaDon;

public class ChiTietHoaDonDAO {

    public boolean addChiTiet(ChiTietHoaDon cthd) {
        String sql = "INSERT INTO ChiTietHoaDon (MaHD, MaPhong, NgayNhanPhong, NgayTraPhong, DonGiaPhong, ThanhTien) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cthd.getMaHD());
            ps.setString(2, cthd.getMaPhong());
            ps.setTimestamp(3, Timestamp.valueOf(cthd.getNgayNhanPhong()));
            ps.setTimestamp(4, null);
            ps.setBigDecimal(5, cthd.getDonGiaPhong());
            ps.setBigDecimal(6, cthd.getThanhTien());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String findActiveMaHDByMaPhong(String maPhong) {
        String sql = "SELECT cthd.MaHD FROM ChiTietHoaDon cthd JOIN HoaDon hd ON cthd.MaHD = hd.MaHD WHERE cthd.MaPhong = ? AND hd.TrangThai = ? AND cthd.NgayTraPhong IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setString(2, TrangThaiHoaDon.CHUA_THANH_TOAN.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("MaHD");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<ChiTietHoaDon> getChiTietByMaHD(String maHD) {
        List<ChiTietHoaDon> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietHoaDon WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon cthd = new ChiTietHoaDon();
                    cthd.setMaHD(maHD);
                    cthd.setMaPhong(rs.getString("MaPhong"));
                    if(rs.getTimestamp("NgayNhanPhong") != null) cthd.setNgayNhanPhong(rs.getTimestamp("NgayNhanPhong").toLocalDateTime());
                    if(rs.getTimestamp("NgayTraPhong") != null) cthd.setNgayTraPhong(rs.getTimestamp("NgayTraPhong").toLocalDateTime());
                    cthd.setDonGiaPhong(rs.getBigDecimal("DonGiaPhong"));
                    cthd.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    danhSach.add(cthd);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return danhSach;
    }

    public boolean updateChiTietOnCheckout(String maHD, String maPhong, BigDecimal thanhTienMoi, LocalDateTime ngayTraMoi) {
        String sql = "UPDATE ChiTietHoaDon SET ThanhTien = ?, NgayTraPhong = ? WHERE MaHD = ? AND MaPhong = ? AND NgayTraPhong IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, thanhTienMoi);
            ps.setTimestamp(2, Timestamp.valueOf(ngayTraMoi));
            ps.setString(3, maHD);
            ps.setString(4, maPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
    
    public List<ChiTietHoaDon> getChiTietHoaDonGanDay(int topN) {
        List<ChiTietHoaDon> dsHoaDon = new ArrayList<>();
        String sql = "SELECT TOP (?) MaHD, MaPhong, ThanhTien, NgayNhanPhong, NgayTraPhong, DonGiaPhong FROM ChiTietHoaDon WHERE ThanhTien > 0 ORDER BY NgayNhanPhong DESC";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, topN);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon cthd = new ChiTietHoaDon();
                    cthd.setMaHD(rs.getString("MaHD"));
                    cthd.setMaPhong(rs.getString("MaPhong"));
                    cthd.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    if(rs.getTimestamp("NgayNhanPhong") != null) cthd.setNgayNhanPhong(rs.getTimestamp("NgayNhanPhong").toLocalDateTime());
                    if(rs.getTimestamp("NgayTraPhong") != null) cthd.setNgayTraPhong(rs.getTimestamp("NgayTraPhong").toLocalDateTime());
                    cthd.setDonGiaPhong(rs.getBigDecimal("DonGiaPhong"));
                    dsHoaDon.add(cthd);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return dsHoaDon;
    }

    public ChiTietHoaDon getChiTietByMaHDAndMaPhong(String maHD, String maPhong) {
        if (maHD == null || maPhong == null) return null;
        String sql = "SELECT * FROM ChiTietHoaDon WHERE MaHD = ? AND MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maHD);
            pstmt.setString(2, maPhong);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ChiTietHoaDon cthd = new ChiTietHoaDon();
                    cthd.setMaHD(rs.getString("MaHD"));
                    cthd.setMaPhong(rs.getString("MaPhong"));
                    if(rs.getTimestamp("NgayNhanPhong") != null) cthd.setNgayNhanPhong(rs.getTimestamp("NgayNhanPhong").toLocalDateTime());
                    if(rs.getTimestamp("NgayTraPhong") != null) cthd.setNgayTraPhong(rs.getTimestamp("NgayTraPhong").toLocalDateTime());
                    cthd.setDonGiaPhong(rs.getBigDecimal("DonGiaPhong"));
                    cthd.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    return cthd;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean updateMaPhong(String maHD, String maPhongCu, String maPhongMoi, BigDecimal donGiaMoi) {
        String sql = "UPDATE ChiTietHoaDon SET MaPhong = ?, DonGiaPhong = ? WHERE MaHD = ? AND MaPhong = ? AND NgayTraPhong IS NULL";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhongMoi);
            ps.setBigDecimal(2, donGiaMoi);
            ps.setString(3, maHD);
            ps.setString(4, maPhongCu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    // ==========================================================================
    // PHẦN THỐNG KÊ DOANH THU & TIỀN GIẢM GIÁ (ĐẦY ĐỦ)
    // ==========================================================================

    private double getTongDoanhThu(String sql, int... params) {
        double tongDoanhThu = 0;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setInt(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) tongDoanhThu = rs.getDouble(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return tongDoanhThu;
    }

    private static final String NGAY_FILTER = " YEAR(hd.ngayLap) = ? AND MONTH(hd.ngayLap) = ? AND DAY(hd.ngayLap) = ? ";
    private static final String THANG_FILTER = " YEAR(hd.ngayLap) = ? AND MONTH(hd.ngayLap) = ? ";
    private static final String NAM_FILTER = " YEAR(hd.ngayLap) = ? ";

    // 1. Tổng doanh thu (Gộp)
    public double getTongDoanhThuTheoNgay(int year, int month, int day) { return getTongDoanhThu("SELECT SUM(hd.TienPhong + hd.TienDichVu) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + NGAY_FILTER, year, month, day); }
    public double getTongDoanhThuTheoThang(int year, int month) { return getTongDoanhThu("SELECT SUM(hd.TienPhong + hd.TienDichVu) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + THANG_FILTER, year, month); }
    public double getTongDoanhThuTheoNam(int year) { return getTongDoanhThu("SELECT SUM(hd.TienPhong + hd.TienDichVu) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + NAM_FILTER, year); }

    // 2. Tổng tiền phòng
    public double getTongTienPhongTheoNgay(int year, int month, int day) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienPhong, 0)) FROM HoaDon hd WHERE " + NGAY_FILTER, year, month, day); }
    public double getTongTienPhongTheoThang(int year, int month) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienPhong, 0)) FROM HoaDon hd WHERE " + THANG_FILTER, year, month); }
    public double getTongTienPhongTheoNam(int year) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienPhong, 0)) FROM HoaDon hd WHERE " + NAM_FILTER, year); }

    // 3. Tổng tiền dịch vụ
    public double getTongTienDichVuTheoNgay(int year, int month, int day) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienDichVu, 0)) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + NGAY_FILTER, year, month, day); }
    public double getTongTienDichVuTheoThang(int year, int month) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienDichVu, 0)) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + THANG_FILTER, year, month); }
    public double getTongTienDichVuTheoNam(int year) { return getTongDoanhThu("SELECT SUM(ISNULL(hd.TienDichVu, 0)) FROM HoaDon hd WHERE hd.TienPhong > 0 AND " + NAM_FILTER, year); }

    // 4. TIỀN GIẢM GIÁ (ĐÃ KHÔI PHỤC)
    private String getGiamGiaBaseQuery() {
        return "SELECT SUM(" +
               "    CASE " +
               "        WHEN km.LoaiKhuyenMai = 'PHONG' THEN ISNULL(hd.TienPhong, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 " +
               "        WHEN km.LoaiKhuyenMai = 'DICHVU' THEN ISNULL(hd.TienDichVu, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 " +
               "        WHEN km.LoaiKhuyenMai = 'ALL' THEN (ISNULL(hd.TienPhong, 0) + ISNULL(hd.TienDichVu, 0)) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 " +
               "        ELSE 0 " +
               "    END " +
               ") " +
               "FROM HoaDon hd " +
               "JOIN KhuyenMai km ON hd.MaKhuyenMai = km.MaKhuyenMai " +
               "WHERE hd.MaKhuyenMai IS NOT NULL AND hd.TienPhong > 0 AND ";
    }

    public double getTienGiamGiaTheoNgay(int year, int month, int day) {
        return getTongDoanhThu(getGiamGiaBaseQuery() + NGAY_FILTER, year, month, day);
    }

    public double getTienGiamGiaTheoThang(int year, int month) {
        return getTongDoanhThu(getGiamGiaBaseQuery() + THANG_FILTER, year, month);
    }

    public double getTienGiamGiaTheoNam(int year) {
        return getTongDoanhThu(getGiamGiaBaseQuery() + NAM_FILTER, year);
    }

    // 5. Doanh thu thuần
    private String getDoanhThuThuanBaseQuery() {
        return "SELECT SUM((ISNULL(hd.TienPhong, 0) + ISNULL(hd.TienDichVu, 0)) - ISNULL(CASE WHEN km.LoaiKhuyenMai = 'PHONG' THEN ISNULL(hd.TienPhong, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 WHEN km.LoaiKhuyenMai = 'DICHVU' THEN ISNULL(hd.TienDichVu, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 WHEN km.LoaiKhuyenMai = 'ALL' THEN (ISNULL(hd.TienPhong, 0) + ISNULL(hd.TienDichVu, 0)) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 ELSE 0 END, 0)) FROM HoaDon hd LEFT JOIN KhuyenMai km ON hd.MaKhuyenMai = km.MaKhuyenMai WHERE hd.TienPhong > 0 AND ";
    }

    public double getDoanhThuThuanTheoNgay(int year, int month, int day) { return getTongDoanhThu(getDoanhThuThuanBaseQuery() + NGAY_FILTER, year, month, day); }
    public double getDoanhThuThuanTheoThang(int year, int month) { return getTongDoanhThu(getDoanhThuThuanBaseQuery() + THANG_FILTER, year, month); }
    public double getDoanhThuThuanTheoNam(int year) { return getTongDoanhThu(getDoanhThuThuanBaseQuery() + NAM_FILTER, year); }

    public double[] getDoanhThuThuanTungThang(int year) {
        double[] doanhThuThang = new double[12];
        String sql = "SELECT MONTH(hd.ngayLap) AS Thang, SUM((ISNULL(hd.TienPhong, 0) + ISNULL(hd.TienDichVu, 0)) - ISNULL(CASE WHEN km.LoaiKhuyenMai = 'PHONG' THEN ISNULL(hd.TienPhong, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 WHEN km.LoaiKhuyenMai = 'DICHVU' THEN ISNULL(hd.TienDichVu, 0) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 WHEN km.LoaiKhuyenMai = 'ALL' THEN (ISNULL(hd.TienPhong, 0) + ISNULL(hd.TienDichVu, 0)) * CAST(REPLACE(km.ChietKhau, '%', '') AS decimal(5, 2)) / 100.0 ELSE 0 END, 0)) AS DoanhThu FROM HoaDon hd LEFT JOIN KhuyenMai km ON hd.MaKhuyenMai = km.MaKhuyenMai WHERE YEAR(hd.ngayLap) = ? AND hd.TienPhong > 0 GROUP BY MONTH(hd.ngayLap)";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, year);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int thang = rs.getInt("Thang");
                    if (thang >= 1 && thang <= 12) doanhThuThang[thang - 1] = rs.getDouble("DoanhThu");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return doanhThuThang;
    }

    // 6. Thống kê tỷ lệ loại phòng
    private Map<String, Integer> getTyLeLoaiPhong(String dateCondition, int... params) {
        Map<String, Integer> result = new HashMap<>();
        String sql = "SELECT lp.TenLoai, COUNT(cthd.MaPhong) FROM ChiTietHoaDon cthd JOIN HoaDon hd ON cthd.MaHD = hd.MaHD JOIN Phong p ON cthd.MaPhong = p.MaPhong JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong WHERE hd.TrangThai IS NOT NULL AND " + dateCondition + " GROUP BY lp.TenLoai";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement stmt = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) stmt.setInt(i + 1, params[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) result.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }

    public Map<String, Integer> getTyLeLoaiPhongTheoNgay(int year, int month, int day) { return getTyLeLoaiPhong(NGAY_FILTER, year, month, day); }
    public Map<String, Integer> getTyLeLoaiPhongTheoThang(int year, int month) { return getTyLeLoaiPhong(THANG_FILTER, year, month); }
    public Map<String, Integer> getTyLeLoaiPhongTheoNam(int year) { return getTyLeLoaiPhong(NAM_FILTER, year); }
}