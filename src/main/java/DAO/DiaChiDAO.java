package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import ConnectDB.DatabaseConnection;
import Entity.DiaChi;

public class DiaChiDAO {

    private String generateNewMaDiaChi() throws SQLException {
        String prefix = "DC";
        int nextNumber = 1;
        String sql = "SELECT MAX(CAST(SUBSTRING(MaDiaChi, 3, LEN(MaDiaChi) - 2) AS INT)) FROM DiaChi WHERE MaDiaChi LIKE 'DC%'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) { 
                int maxNumber = rs.getInt(1); 
                if (!rs.wasNull()) nextNumber = maxNumber + 1;
            }
        }
        return String.format("%s%03d", prefix, nextNumber);
    }

    public String addDiaChi(DiaChi dc) throws SQLException {
        if (dc == null || (isEmpty(dc.getSoNha()) && isEmpty(dc.getDuong()) && isEmpty(dc.getQuanHuyen()) && isEmpty(dc.getTinhThanh()))) {
            return null;
        }

        String newMaDC = generateNewMaDiaChi();
        dc.setMaDiaChi(newMaDC);
        
        String sql = "INSERT INTO DiaChi (MaDiaChi, SoNha, Duong, QuanHuyen, TinhThanh) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
            ps.setString(1, newMaDC);
            ps.setString(2, dc.getSoNha());
            ps.setString(3, dc.getDuong());
            ps.setString(4, dc.getQuanHuyen());
            ps.setString(5, dc.getTinhThanh());
            
            if (ps.executeUpdate() > 0) return newMaDC;
        }
        return null;
    }
    
    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public DiaChi getDiaChiById(String maDiaChi) throws SQLException {
        if (maDiaChi == null) return null;
        String sql = "SELECT * FROM DiaChi WHERE MaDiaChi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDiaChi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DiaChi dc = new DiaChi();
                    dc.setMaDiaChi(rs.getString("MaDiaChi"));
                    dc.setSoNha(rs.getString("SoNha"));
                    dc.setDuong(rs.getString("Duong"));
                    dc.setQuanHuyen(rs.getString("QuanHuyen"));
                    dc.setTinhThanh(rs.getString("TinhThanh"));
                    return dc;
                }
            }
        }
        return null;
    }
}