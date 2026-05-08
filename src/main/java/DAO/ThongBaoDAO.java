package DAO;

import ConnectDB.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ThongBaoDAO {
    private static final String REGEX_MA_NV = "^NV[a-zA-Z0-9]{3,18}$";
    private static final String REGEX_MUC_DO = "^(THAP|TRUNG_BINH|CAO|KHAN_CAP)$"; 

    public boolean logAction(String maNV, String noiDung, String mucDo) {
        if (maNV == null || !maNV.matches(REGEX_MA_NV)) return false;
        if (mucDo == null || !mucDo.matches(REGEX_MUC_DO)) return false;

        String sql = "INSERT INTO ThongBao (MaNV, NoiDung, ThoiGian, MucDoUuTien) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, maNV);
            stmt.setString(2, noiDung);
            stmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            stmt.setString(4, mucDo); 
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getDanhSachThongBao() {
        List<String[]> thongBao = new ArrayList<>();
        String sql = "SELECT TOP 5 MaNV, NoiDung, FORMAT(ThoiGian, 'HH:mm:ss dd/MM/yyyy') AS ThoiGianFormatted, MucDoUuTien FROM ThongBao ORDER BY ThoiGian DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                thongBao.add(new String[]{
                    rs.getString("NoiDung"), 
                    rs.getString("MucDoUuTien"), 
                    rs.getString("MaNV"), 
                    rs.getString("ThoiGianFormatted")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return thongBao;
    }
}