package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import ConnectDB.DatabaseConnection;

public class BangGiaDacBietDAO {

    public boolean themGiaDacBiet(String maLoai, LocalDate ngay, double heSo, String ghiChu) throws SQLException {
        String sql = "MERGE INTO BangGiaDacBiet AS Target " +
                     "USING (VALUES (?, ?, ?, ?)) AS Source (MaLoaiPhong, NgayApDung, HeSoGia, GhiChu) " +
                     "ON Target.MaLoaiPhong = Source.MaLoaiPhong AND Target.NgayApDung = Source.NgayApDung " +
                     "WHEN MATCHED THEN UPDATE SET HeSoGia = Source.HeSoGia, GhiChu = Source.GhiChu " +
                     "WHEN NOT MATCHED THEN INSERT (MaLoaiPhong, NgayApDung, HeSoGia, GhiChu) VALUES (Source.MaLoaiPhong, Source.NgayApDung, Source.HeSoGia, Source.GhiChu);";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoai);
            ps.setDate(2, Date.valueOf(ngay));
            ps.setDouble(3, heSo);
            ps.setString(4, ghiChu);
            return ps.executeUpdate() > 0;
        }
    }

    public BigDecimal getGiaDacBiet(String maLoai, LocalDate ngay) {
        String sql = "SELECT p.GiaTienMotDem * ISNULL(bg.HeSoGia, 1.0) AS GiaThuc " +
                     "FROM Phong p LEFT JOIN BangGiaDacBiet bg ON p.MaLoaiPhong = bg.MaLoaiPhong AND bg.NgayApDung = ? WHERE p.MaLoaiPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngay));
            ps.setString(2, maLoai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("GiaThuc");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    
    public List<Object[]> getDanhSachGiaDacBiet() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT b.MaLoaiPhong, l.TenLoai, b.NgayApDung, b.HeSoGia, b.GhiChu " +
                     "FROM BangGiaDacBiet b JOIN LoaiPhong l ON b.MaLoaiPhong = l.MaLoaiPhong ORDER BY b.NgayApDung DESC";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaLoaiPhong"), rs.getString("TenLoai"), rs.getDate("NgayApDung"), rs.getDouble("HeSoGia"), rs.getString("GhiChu")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean xoaGiaDacBiet(String maLoai, LocalDate ngay) throws SQLException {
        String sql = "DELETE FROM BangGiaDacBiet WHERE MaLoaiPhong = ? AND NgayApDung = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoai);
            ps.setDate(2, Date.valueOf(ngay));
            return ps.executeUpdate() > 0;
        }
    }
}