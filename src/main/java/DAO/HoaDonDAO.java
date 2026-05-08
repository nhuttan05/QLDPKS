package DAO;

import ConnectDB.DatabaseConnection;
import Entity.HoaDon;
import enums.TrangThaiHoaDon;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    public String generateNextMaHD() {
        LocalDateTime now = LocalDateTime.now();
        return "HD" + now.format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
    }

    public boolean addHoaDon(HoaDon hd) {
        String sql = "INSERT INTO HoaDon (MaHD, MaKH, MaNV, MaKhuyenMai, MaPhieuDat, NgayLap, " +
                     "TienPhong, TienDichVu, TienGiam, ThueVAT, TongTien, TrangThai, KhachDiCung) " + 
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hd.getMaHD());
            ps.setString(2, hd.getMaKH());
            ps.setString(3, hd.getMaNV()); 
            
            if (hd.getMaKM() == null || hd.getMaKM().trim().isEmpty()) ps.setNull(4, java.sql.Types.VARCHAR);
            else ps.setString(4, hd.getMaKM());

            if (hd.getMaPhieuDat() == null || hd.getMaPhieuDat().trim().isEmpty()) ps.setNull(5, java.sql.Types.VARCHAR);
            else ps.setString(5, hd.getMaPhieuDat());

            ps.setTimestamp(6, Timestamp.valueOf(hd.getNgayLap())); 
            ps.setBigDecimal(7, hd.getTienPhong());
            ps.setBigDecimal(8, hd.getTienDichVu());
            ps.setBigDecimal(9, hd.getTienGiam());
            ps.setBigDecimal(10, hd.getThueVAT());
            ps.setBigDecimal(11, hd.getTongTien());
            ps.setString(12, hd.getTrangThai().name());
            ps.setString(13, hd.getKhachDiCung()); 

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public HoaDon getHoaDonById(String maHD) {
        String sql = "SELECT * FROM HoaDon WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToHoaDon(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

 // Hàm lấy mã hóa đơn hiện tại của một phòng (đang thuê)
    public String getMaHoaDonHienTaiByPhong(String maPhong) throws SQLException {
        String maHD = null;
        String sql = "SELECT hd.MaHoaDon " +
                     "FROM HoaDon hd " +
                     "JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon " +
                     "WHERE cthd.MaPhong = ? AND hd.TrangThai = N'Chưa thanh toán' " + // Hoặc check trạng thái phòng
                     "ORDER BY hd.NgayLap DESC"; // Lấy cái mới nhất

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maHD = rs.getString("MaHoaDon");
                }
            }
        }
        return maHD;
    }
    
    public boolean updateTrangThaiHoaDon(String maHD, TrangThaiHoaDon trangThai) {
        String sql = "UPDATE HoaDon SET TrangThai = ? WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai.name());
            ps.setString(2, maHD);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean updateTienHoaDon(String maHD, BigDecimal tongTien, BigDecimal tienPhong, BigDecimal tienDichVu, BigDecimal tienGiam, BigDecimal thueVAT) {
        String sql = "UPDATE HoaDon SET TongTien = ?, TienPhong = ?, TienDichVu = ?, TienGiam = ?, ThueVAT = ? WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, tongTien);
            ps.setBigDecimal(2, tienPhong);
            ps.setBigDecimal(3, tienDichVu);
            ps.setBigDecimal(4, tienGiam);
            ps.setBigDecimal(5, thueVAT);
            ps.setString(6, maHD);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
    
    public boolean updateKhuyenMai(String maHD, String maKM, BigDecimal tienGiam) {
        String sql = "UPDATE HoaDon SET MaKhuyenMai = ?, TienGiam = ? WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (maKM == null) ps.setNull(1, java.sql.Types.VARCHAR);
            else ps.setString(1, maKM);
            ps.setBigDecimal(2, tienGiam);
            ps.setString(3, maHD);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public List<HoaDon> getListHoaDonByMaKH(String maKH) {
        List<HoaDon> dsHoaDon = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon WHERE MaKH = ? ORDER BY NgayLap DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) dsHoaDon.add(mapRowToHoaDon(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return dsHoaDon;
    }

    // --- PHƯƠNG THỨC ĐÃ ĐƯỢC SỬA LỖI VERIFY ERROR ---
    private HoaDon mapRowToHoaDon(ResultSet rs) throws SQLException {
        HoaDon hd = new HoaDon();
        hd.setMaHD(rs.getString("MaHD"));
        hd.setMaKH(rs.getString("MaKH"));
        
        try {
            hd.setMaNV(rs.getString("MaNV"));
        } catch (SQLException e) {
            try { hd.setMaNV(rs.getString("MaNV")); } catch(Exception ex) {}
        }

        hd.setMaKM(rs.getString("MaKhuyenMai"));
        hd.setMaPhieuDat(rs.getString("MaPhieuDat"));
        
        Timestamp ts = rs.getTimestamp("NgayLap");
        if (ts != null) hd.setNgayLap(ts.toLocalDateTime());

        hd.setTienPhong(rs.getBigDecimal("TienPhong"));
        hd.setTienDichVu(rs.getBigDecimal("TienDichVu"));
        hd.setTienGiam(rs.getBigDecimal("TienGiam"));
        hd.setThueVAT(rs.getBigDecimal("ThueVAT"));
        hd.setTongTien(rs.getBigDecimal("TongTien"));
        try { hd.setKhachDiCung(rs.getString("KhachDiCung")); } catch (SQLException e) {}

        // --- SỬA LỖI TẠI ĐÂY: Dùng if-else thay vì toán tử 3 ngôi ---
        try {
            String tt = rs.getString("TrangThai");
            if (tt != null) {
                hd.setTrangThai(TrangThaiHoaDon.valueOf(tt));
            } else {
                hd.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
            }
        } catch (Exception e) {
            hd.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
        }
        // -------------------------------------------------------------
        
        return hd;
    }
    
    public List<Object[]> timKiemHoaDon(String keyword, String status, java.time.LocalDate fromDate, java.time.LocalDate toDate) {
        List<Object[]> resultList = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT hd.MaHD, kh.HoTen, hd.MaPhieuDat, hd.TongTien, hd.TrangThai " +
            "FROM HoaDon hd LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH WHERE 1=1 "
        );

        if (keyword != null && !keyword.trim().isEmpty()) sql.append("AND (hd.MaHD LIKE ? OR kh.HoTen LIKE ?) ");
        if (status != null && !status.equals("Tất cả")) sql.append("AND hd.TrangThai = ? ");
        if (fromDate != null) sql.append("AND hd.NgayLap >= ? ");
        if (toDate != null) sql.append("AND hd.NgayLap <= ? ");
        sql.append("ORDER BY hd.NgayLap DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(index++, "%" + keyword + "%");
                ps.setString(index++, "%" + keyword + "%");
            }
            if (status != null && !status.equals("Tất cả")) {
                ps.setString(index++, status);
            }
            if (fromDate != null) ps.setTimestamp(index++, Timestamp.valueOf(LocalDateTime.of(fromDate, LocalTime.MIN)));
            if (toDate != null) ps.setTimestamp(index++, Timestamp.valueOf(LocalDateTime.of(toDate, LocalTime.MAX)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultList.add(new Object[]{ rs.getString("MaHD"), rs.getString("HoTen"), null, null, rs.getBigDecimal("TongTien"), rs.getString("TrangThai") });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return resultList;
    }
    
    public List<HoaDon> getHoaDonByDate(LocalDate date) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon WHERE CAST(NgayLap AS DATE) = ?"; 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToHoaDon(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean thanhToanHoaDon(String maHD) {
        String sql = "UPDATE HoaDon SET TrangThai = N'DA_THANH_TOAN' WHERE MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}