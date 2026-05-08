package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ConnectDB.DatabaseConnection;
import Entity.LoaiPhong;

public class LoaiPhongDAO {

    public List<LoaiPhong> getAllLoaiPhong() {
        List<LoaiPhong> list = new ArrayList<>();
        String sql = "SELECT MaLoaiPhong, TenLoai, DonGia, SucChua FROM LoaiPhong";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LoaiPhong(
                    rs.getString("MaLoaiPhong"), 
                    rs.getString("TenLoai"),
                    rs.getBigDecimal("DonGia"),
                    rs.getInt("SucChua")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}