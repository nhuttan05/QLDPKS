package DAO;

import ConnectDB.DatabaseConnection;
import Entity.KhachHang;
import Entity.PhieuDatPhong;
import enums.TrangThaiPhieuDat;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhieuDatPhongDAO {

    public boolean addPhieuDatPhong(PhieuDatPhong pdp, String strKhachDiCung) {
        String sql = "INSERT INTO PhieuDatPhong(MaPhieu, MaPhong, MaKhachHang, MaNhanVien, NgayDangKi, NgayNhan, NgayTraDuKien, TienCoc, SoNguoi, TinhTrang, KhachDiCung) VALUES(?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pdp.getMaPhieu());
            ps.setString(2, pdp.getMaPhong());
            ps.setString(3, pdp.getMaKhachHang()); 
            ps.setString(4, pdp.getMaNhanVien());
            ps.setDate(5, Date.valueOf(pdp.getNgayDangKi()));
            ps.setDate(6, Date.valueOf(pdp.getNgayNhan()));
            ps.setDate(7, Date.valueOf(pdp.getNgayTraDuKien()));
            ps.setBigDecimal(8, pdp.getTienCoc());
            ps.setInt(9, pdp.getSoNguoi());
            ps.setString(10, pdp.getTinhTrang().name());
            ps.setString(11, strKhachDiCung);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getDanhSachKhachDiCung(String maPhieu) {
        List<String> listMa = new ArrayList<>();
        String sql = "SELECT KhachDiCung FROM PhieuDatPhong WHERE MaPhieu = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String raw = rs.getString("KhachDiCung");
                    if (raw != null && !raw.trim().isEmpty()) {
                        String[] parts = raw.split(",");
                        listMa.addAll(Arrays.asList(parts));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return listMa;
    }

    public PhieuDatPhong getActivePhieuDatPhongByMaPhong(String maPhong) {
        if (maPhong == null) return null;
        
        // --- SỬA LỖI TẠI ĐÂY ---
        // Đổi 'CHO_NHAN' thành 'CHUA_NHAN' để khớp với Enum trong code GUI
        String sql = "SELECT * FROM PhieuDatPhong " +
                     "WHERE MaPhong = ? AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN') " +
                     "ORDER BY NgayNhan DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maPhong);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PhieuDatPhong pdp = new PhieuDatPhong();
                    pdp.setMaPhieu(rs.getString("MaPhieu"));
                    pdp.setMaPhong(rs.getString("MaPhong"));
                    pdp.setMaKhachHang(rs.getString("MaKhachHang"));
                    pdp.setMaNhanVien(rs.getString("MaNhanVien"));
                    pdp.setNgayDangKi(rs.getDate("NgayDangKi").toLocalDate());
                    pdp.setNgayNhan(rs.getDate("NgayNhan").toLocalDate());
                    pdp.setNgayTraDuKien(rs.getDate("NgayTraDuKien").toLocalDate());
                    pdp.setTienCoc(rs.getBigDecimal("TienCoc"));
                    pdp.setSoNguoi(rs.getInt("SoNguoi"));
                    try {
                        pdp.setTinhTrang(TrangThaiPhieuDat.valueOf(rs.getString("TinhTrang")));
                    } catch (Exception e) { 
                        pdp.setTinhTrang(TrangThaiPhieuDat.CHO_NHAN); 
                    }
                    return pdp;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateTinhTrang(String maPhieu, String tinhTrangMoi) {
        String sql = "UPDATE PhieuDatPhong SET TinhTrang = ? WHERE MaPhieu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, tinhTrangMoi);
            ps.setString(2, maPhieu);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateNgayTraDuKien(String maPhieu, LocalDate ngayTraMoi) {
        String sql = "UPDATE PhieuDatPhong SET NgayTraDuKien = ? WHERE MaPhieu = ? AND TinhTrang = 'DA_NHAN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngayTraMoi));
            ps.setString(2, maPhieu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMaPhongForPhieu(String maPhieu, String maPhongMoi) {
        String sql = "UPDATE PhieuDatPhong SET MaPhong = ? WHERE MaPhieu = ? AND TinhTrang = 'DA_NHAN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhongMoi);
            ps.setString(2, maPhieu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<PhieuDatPhong, KhachHang> getUpcomingBookingsByCustomer(String cmndOrSdt) {
        Map<PhieuDatPhong, KhachHang> results = new HashMap<>();
        String sql = "SELECT pdp.*, kh.* FROM PhieuDatPhong pdp JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH WHERE (kh.SoCMND = ? OR kh.SoDienThoai = ?) AND pdp.TinhTrang = 'CHO_NHAN' AND pdp.NgayNhan >= CURDATE() ORDER BY pdp.NgayNhan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cmndOrSdt);
            ps.setString(2, cmndOrSdt);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhieuDatPhong pdp = new PhieuDatPhong();
                    pdp.setMaPhieu(rs.getString("MaPhieu"));
                    pdp.setMaPhong(rs.getString("MaPhong"));
                    pdp.setMaKhachHang(rs.getString("MaKhachHang"));
                    pdp.setMaNhanVien(rs.getString("MaNhanVien"));
                    pdp.setNgayDangKi(rs.getDate("NgayDangKi").toLocalDate());
                    pdp.setNgayNhan(rs.getDate("NgayNhan").toLocalDate());
                    pdp.setNgayTraDuKien(rs.getDate("NgayTraDuKien").toLocalDate());
                    pdp.setTienCoc(rs.getBigDecimal("TienCoc"));
                    pdp.setSoNguoi(rs.getInt("SoNguoi"));
                    try {
                        pdp.setTinhTrang(TrangThaiPhieuDat.valueOf(rs.getString("TinhTrang")));
                    } catch (Exception e) { pdp.setTinhTrang(TrangThaiPhieuDat.CHO_NHAN); }

                    KhachHang kh = new KhachHang();
                    kh.setMaKH(rs.getString("MaKhachHang"));
                    kh.setHoTen(rs.getString("HoTen"));
                    kh.setSoDienThoai(rs.getString("SoDienThoai"));
                    kh.setSoCCCD(rs.getString("SoCMND"));
                    kh.setNgaySinh(rs.getDate("NgaySinh") != null ? rs.getDate("NgaySinh").toLocalDate() : null);
                    kh.setGioiTinh(rs.getString("GioiTinh"));
                    kh.setEmail(rs.getString("Email"));

                    results.put(pdp, kh);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
}