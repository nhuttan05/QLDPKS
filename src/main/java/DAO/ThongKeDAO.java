package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ConnectDB.DatabaseConnection;
import Entity.ChiTietHoaDon;

public class ThongKeDAO {

    public ThongKeDAO() {}

    public int getSoPhongDangSuDung() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM Phong WHERE MaTrangThai = 'DSD'");
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTongSoPhong() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM Phong");
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getDoanhThuHomNay() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT SUM(TongTien) FROM HoaDon WHERE DATE(NgayLap) = CURDATE() AND TrangThai = 'DA_THANH_TOAN'");
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getSoLuongCheckIn() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM PhieuDatPhong WHERE NgayNhan = CURDATE()");
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getSoLuongCheckOut() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(DISTINCT MaKH) FROM HoaDon WHERE DATE(NgayLap) = CURDATE()");
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private double getSumByTime(String column, String timeCondition, int... params) {
        String sql = "SELECT SUM(" + column + ") FROM HoaDon WHERE TrangThai = N'DA_THANH_TOAN' AND " + timeCondition;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private int getCountByTime(String table, String timeCondition, int... params) {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE TrangThai = N'DA_THANH_TOAN' AND " + timeCondition;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private int getRoomCountByTime(String timeCondition, int... params) {
        String sql = "SELECT COUNT(cthd.MaPhong) FROM ChiTietHoaDon cthd JOIN HoaDon hd ON cthd.MaHD = hd.MaHD WHERE hd.TrangThai = N'DA_THANH_TOAN' AND " + timeCondition;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTongDoanhThuTheoNgay(int y, int m, int d) {
        return getSumByTime("TienPhong + TienDichVu", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public double getTongTienPhongTheoNgay(int y, int m, int d) {
        return getSumByTime("TienPhong", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public double getTongTienDichVuTheoNgay(int y, int m, int d) {
        return getSumByTime("TienDichVu", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public double getTienGiamGiaTheoNgay(int y, int m, int d) {
        return getSumByTime("TienGiam", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public double getDoanhThuThuanTheoNgay(int y, int m, int d) {
//        return getSumByTime("TongTien", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
        return getSumByTime("TongTien * 0.9", "YEAR(NgayLap) = ? AND MONTH(NgayLap)= ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public int getSoLuongHoaDonTheoNgay(int y, int m, int d) {
        return getCountByTime("HoaDon", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ? AND DAY(NgayLap) = ?", y, m, d);
    }
    public int getSoLuotThuePhongTheoNgay(int y, int m, int d) {
        return getRoomCountByTime("YEAR(hd.NgayLap) = ? AND MONTH(hd.NgayLap) = ? AND DAY(hd.NgayLap) = ?", y, m, d);
    }

    public double getTongDoanhThuTheoThang(int y, int m) {
        return getSumByTime("TienPhong + TienDichVu", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public double getTongTienPhongTheoThang(int y, int m) {
        return getSumByTime("TienPhong", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public double getTongTienDichVuTheoThang(int y, int m) {
        return getSumByTime("TienDichVu", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public double getTienGiamGiaTheoThang(int y, int m) {
        return getSumByTime("TienGiam", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public double getDoanhThuThuanTheoThang(int y, int m) {
    	return getSumByTime("TongTien * 0.9", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public int getSoLuongHoaDonTheoThang(int y, int m) {
        return getCountByTime("HoaDon", "YEAR(NgayLap) = ? AND MONTH(NgayLap) = ?", y, m);
    }
    public int getSoLuotThuePhongTheoThang(int y, int m) {
        return getRoomCountByTime("YEAR(hd.NgayLap) = ? AND MONTH(hd.NgayLap) = ?", y, m);
    }

    public double getTongDoanhThuTheoNam(int y) {
        return getSumByTime("TienPhong + TienDichVu", "YEAR(NgayLap) = ?", y);
    }
    public double getTongTienPhongTheoNam(int y) {
        return getSumByTime("TienPhong", "YEAR(NgayLap) = ?", y);
    }
    public double getTongTienDichVuTheoNam(int y) {
        return getSumByTime("TienDichVu", "YEAR(NgayLap) = ?", y);
    }
    public double getTienGiamGiaTheoNam(int y) {
        return getSumByTime("TienGiam", "YEAR(NgayLap) = ?", y);
    }
    public double getDoanhThuThuanTheoNam(int y) {
//        return getSumByTime("TongTien", "YEAR(NgayLap) = ?", y);
        return getSumByTime("TongTien * 0.9", "YEAR(NgayLap) = ? ", y);
    }
    public int getSoLuongHoaDonTheoNam(int y) {
        return getCountByTime("HoaDon", "YEAR(NgayLap) = ?", y);
    }
    public int getSoLuotThuePhongTheoNam(int y) {
        return getRoomCountByTime("YEAR(hd.NgayLap) = ?", y);
    }

    public double[] getDoanhThuThuanTungThang(int year) {
        double[] data = new double[12];
        String sql = "SELECT MONTH(NgayLap) as Thang, SUM(TongTien) as DoanhThu " +
                     "FROM HoaDon " +
                     "WHERE YEAR(NgayLap) = ? AND TrangThai = N'DA_THANH_TOAN' " +
                     "GROUP BY MONTH(NgayLap)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, year);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int thang = rs.getInt("Thang");
                    if (thang >= 1 && thang <= 12) {
                        data[thang - 1] = rs.getDouble("DoanhThu");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    public Map<String, Integer> getTyLeLoaiPhongTheoTime(String timeCondition, int... params) {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT lp.TenLoai, COUNT(*) as SoLuong " +
                     "FROM ChiTietHoaDon cthd " +
                     "JOIN HoaDon hd ON cthd.MaHD = hd.MaHD " +
                     "JOIN Phong p ON cthd.MaPhong = p.MaPhong " +
                     "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "WHERE hd.TrangThai = N'DA_THANH_TOAN' AND " + timeCondition + " " +
                     "GROUP BY lp.TenLoai";
                     
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("TenLoai"), rs.getInt("SoLuong"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Map<String, Integer> getTyLeLoaiPhongTheoNgay(int y, int m, int d) {
        return getTyLeLoaiPhongTheoTime("YEAR(hd.NgayLap) = ? AND MONTH(hd.NgayLap) = ? AND DAY(hd.NgayLap) = ?", y, m, d);
    }
    public Map<String, Integer> getTyLeLoaiPhongTheoThang(int y, int m) {
        return getTyLeLoaiPhongTheoTime("YEAR(hd.NgayLap) = ? AND MONTH(hd.NgayLap) = ?", y, m);
    }
    public Map<String, Integer> getTyLeLoaiPhongTheoNam(int y) {
        return getTyLeLoaiPhongTheoTime("YEAR(hd.NgayLap) = ?", y);
    }

    public List<ChiTietHoaDon> getChiTietHoaDonGanDay(int limit) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT hd.MaHD, cthd.MaPhong, hd.TongTien " +
                     "FROM HoaDon hd " +
                     "JOIN ChiTietHoaDon cthd ON hd.MaHD = cthd.MaHD " +
                     "WHERE hd.TrangThai = 'DA_THANH_TOAN' " +
                     "ORDER BY hd.NgayLap DESC LIMIT ?";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon();
                    ct.setMaHD(rs.getString("MaHD"));
                    ct.setMaPhong(rs.getString("MaPhong"));
                    ct.setThanhTien(rs.getBigDecimal("TongTien"));
                    list.add(ct);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, Integer> getTopPhongDuocThue(int limit) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT MaPhong, COUNT(*) as SoLan " +
                     "FROM ChiTietHoaDon cthd " +
                     "JOIN HoaDon hd ON cthd.MaHD = hd.MaHD " +
                     "WHERE hd.TrangThai = 'DA_THANH_TOAN' " +
                     "GROUP BY MaPhong ORDER BY SoLan DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("MaPhong"), rs.getInt("SoLan"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Map<String, Double> getDoanhThu7NgayGanNhat() {
        Map<String, Double> data = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            data.put(date.format(formatter), 0.0);
        }

        String sql = "SELECT DATE(NgayLap) as Ngay, SUM(TongTien) as Tong " +
                     "FROM HoaDon " +
                     "WHERE TrangThai = 'DA_THANH_TOAN' " +
                     "AND NgayLap >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                     "GROUP BY DATE(NgayLap)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                java.sql.Date sqlDate = rs.getDate("Ngay");
                if (sqlDate != null) {
                    String key = sqlDate.toLocalDate().format(formatter);
                    if (data.containsKey(key)) {
                        data.put(key, rs.getDouble("Tong"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }
}