package DAO;

import ConnectDB.DatabaseConnection;
import Entity.ChiTietDichVu;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp; 
import java.time.LocalDateTime; 
import java.util.ArrayList;
import java.util.List;

public class ChiTietDichVuDAO {
    private static final String REGEX_MA_HD = "^HD\\d+$"; 

    public boolean add(ChiTietDichVu ctdv) {
        if (ctdv.getMaHD() == null || !ctdv.getMaHD().matches(REGEX_MA_HD)) 
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ: " + ctdv.getMaHD());
        if (ctdv.getMaDV() == null) 
            throw new IllegalArgumentException("Mã dịch vụ không hợp lệ.");
            
        if (ctdv.getSoLuong() <= 0) 
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        
        String sql = "INSERT INTO ChiTietDichVu (MaHD, MaDV, SoLuong, DonGia, ThoiGianSuDung) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, ctdv.getMaHD());
            ps.setString(2, ctdv.getMaDV());
            ps.setInt(3, ctdv.getSoLuong());
            ps.setBigDecimal(4, ctdv.getDonGia()); 
            ps.setTimestamp(5, ctdv.getThoiGianSuDung() != null ? Timestamp.valueOf(ctdv.getThoiGianSuDung()) : Timestamp.valueOf(LocalDateTime.now()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<ChiTietDichVu> getChiTietByMaHD(String maHD) {
        List<ChiTietDichVu> danhSach = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietDichVu WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietDichVu ctdv = new ChiTietDichVu();
                    ctdv.setMaHD(maHD);
                    ctdv.setMaDV(rs.getString("MaDV"));
                    ctdv.setSoLuong(rs.getInt("SoLuong"));
                    ctdv.setDonGia(rs.getBigDecimal("DonGia")); 
                    Timestamp ts = rs.getTimestamp("ThoiGianSuDung");
                    if (ts != null) ctdv.setThoiGianSuDung(ts.toLocalDateTime());
                    danhSach.add(ctdv);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    public BigDecimal calculateTotal(String maHD) {
        BigDecimal total = BigDecimal.ZERO;
        String sql = "SELECT SUM(SoLuong * DonGia) AS TongTienDV FROM ChiTietDichVu WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal tong = rs.getBigDecimal("TongTienDV");
                    if (tong != null) total = tong;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    public ChiTietDichVu getByMaHDAndMaDV(String maHD, String maDV) {
        String sql = "SELECT TOP 1 * FROM ChiTietDichVu WHERE MaHD = ? AND MaDV = ? ORDER BY SoLuong DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            ps.setString(2, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ChiTietDichVu ctdv = new ChiTietDichVu();
                    ctdv.setMaHD(rs.getString("MaHD"));
                    ctdv.setMaDV(rs.getString("MaDV"));
                    ctdv.setSoLuong(rs.getInt("SoLuong"));
                    ctdv.setDonGia(rs.getBigDecimal("DonGia"));
                    ctdv.setThoiGianSuDung(rs.getTimestamp("ThoiGianSuDung").toLocalDateTime());
                    return ctdv;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateSoLuong(String maHD, String maDV, int newSoLuong, LocalDateTime thoiGian) {
        String sql = "UPDATE ChiTietDichVu SET SoLuong = ?, ThoiGianSuDung = ? WHERE MaHD = ? AND MaDV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newSoLuong);
            ps.setTimestamp(2, Timestamp.valueOf(thoiGian));
            ps.setString(3, maHD);
            ps.setString(4, maDV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean addOrStackService(String maHD, String maDV, int soLuongThem, BigDecimal donGia) {
        ChiTietDichVu existingService = getByMaHDAndMaDV(maHD, maDV);
        if (existingService != null) {
            int soLuongMoi = existingService.getSoLuong() + soLuongThem;
            return updateSoLuong(maHD, maDV, soLuongMoi, LocalDateTime.now());
        } else {
            ChiTietDichVu ctdvMoi = new ChiTietDichVu();
            ctdvMoi.setMaHD(maHD);
            ctdvMoi.setMaDV(maDV);
            ctdvMoi.setSoLuong(soLuongThem);
            ctdvMoi.setDonGia(donGia); 
            ctdvMoi.setThoiGianSuDung(LocalDateTime.now());
            return add(ctdvMoi); 
        }
    }
}