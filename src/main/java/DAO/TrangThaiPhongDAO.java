package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ConnectDB.DatabaseConnection;
import Entity.TrangThaiPhong;

public class TrangThaiPhongDAO {

    private static final String REGEX_MA_TRANG_THAI = "^[A-Z_]{1,10}$"; 

    public List<TrangThaiPhong> getAllTrangThaiPhong() {
        List<TrangThaiPhong> list = new ArrayList<>();
        String sql = "SELECT MaTrangThai, TenTrangThai FROM TrangThaiPhong";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TrangThaiPhong(rs.getString("MaTrangThai"), rs.getString("TenTrangThai")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean resetAllPhongTrangThai() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE Phong SET MaTrangThai = 'TRONG'")) {
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    
    public TrangThaiPhong getTrangThaiPhongById(String maTrangThai) {
        if (maTrangThai == null || !maTrangThai.matches(REGEX_MA_TRANG_THAI)) return null;
        String sql = "SELECT MaTrangThai, TenTrangThai FROM TrangThaiPhong WHERE MaTrangThai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTrangThai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new TrangThaiPhong(maTrangThai, rs.getString("TenTrangThai"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addTrangThaiPhong(TrangThaiPhong ttp) throws SQLException {
        if (ttp == null || !ttp.getMaTrangThai().matches(REGEX_MA_TRANG_THAI)) throw new IllegalArgumentException("Mã trạng thái không hợp lệ.");
        String sql = "INSERT INTO TrangThaiPhong (MaTrangThai, TenTrangThai) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ttp.getMaTrangThai());
            ps.setString(2, ttp.getTenTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTrangThaiPhong(TrangThaiPhong ttp) throws SQLException {
         if (ttp == null || !ttp.getMaTrangThai().matches(REGEX_MA_TRANG_THAI)) throw new IllegalArgumentException("Mã trạng thái không hợp lệ.");
         String sql = "UPDATE TrangThaiPhong SET TenTrangThai = ? WHERE MaTrangThai = ?";
         try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ttp.getTenTrangThai());
            ps.setString(2, ttp.getMaTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTrangThaiPhong(String maTrangThai) throws SQLException {
        if (maTrangThai == null || !maTrangThai.matches(REGEX_MA_TRANG_THAI)) throw new IllegalArgumentException("Mã trạng thái không hợp lệ.");
        String sql = "DELETE FROM TrangThaiPhong WHERE MaTrangThai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTrangThai);
            return ps.executeUpdate() > 0;
        }
    }
}