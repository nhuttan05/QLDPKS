package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ConnectDB.DatabaseConnection; 

public class TraCuuDAO {

    private static final String REGEX_MA_PHONG = "^P\\d{3,4}$";
    
    public List<Object[]> traCuuPhieuDatPhong(String tuKhoa, String trangThai) {
        List<Object[]> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        
        String baseSql = "SELECT p.MaPhieu, kh.HoTen AS TenKH, p.MaPhong, p.NgayDangKi, p.NgayNhan, p.TienCoc, p.TinhTrang " + 
                         "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH WHERE 1=1";
        
        StringBuilder whereClause = new StringBuilder();

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            whereClause.append(" AND (p.MaPhieu LIKE ? OR p.MaPhong LIKE ? OR kh.HoTen LIKE ? OR kh.SoDienThoai LIKE ?)");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 4; i++) params.add(pattern);
        }

        if (trangThai != null && !trangThai.equals("Tất cả")) {
            whereClause.append(" AND p.TinhTrang = ?"); 
            // Map từ tiếng Việt GUI sang mã ENUM/DB
            if (trangThai.equals("Chờ nhận phòng")) params.add("CHO_NHAN");
            else if (trangThai.equals("Đã nhận phòng")) params.add("DA_NHAN");
            else if (trangThai.equals("Đã trả phòng")) params.add("DA_TRA");
            else if (trangThai.equals("Đã hủy")) params.add("HUY"); 
            else params.add(trangThai); 
        }

        String finalSql = baseSql + whereClause.toString() + " ORDER BY p.NgayDangKi DESC"; 

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(finalSql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaPhieu"), rs.getString("TenKH"), rs.getString("MaPhong"),
                        rs.getDate("NgayDangKi"), rs.getDate("NgayNhan"), rs.getBigDecimal("TienCoc"), rs.getString("TinhTrang")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public List<Object[]> traCuuHoaDon(String tuKhoa, String trangThai) {
        List<Object[]> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        
        String baseSql = "SELECT hd.MaHD, kh.HoTen AS TenKH, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai " + 
                         "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE 1=1";
        
        StringBuilder whereClause = new StringBuilder();

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            whereClause.append(" AND (hd.MaHD LIKE ? OR kh.HoTen LIKE ? OR nv.HoTen LIKE ?)"); 
            String pattern = "%" + tuKhoa.trim() + "%";
            for(int i=0; i<3; i++) params.add(pattern);
        }

        if (trangThai != null && !trangThai.equals("Tất cả")) {
            whereClause.append(" AND hd.TrangThai = ?");
            if (trangThai.equals("Đã thanh toán")) params.add("DA_THANH_TOAN");
            else if (trangThai.equals("Chưa thanh toán")) params.add("CHUA_THANH_TOAN");
            else params.add(trangThai); 
        }

        String finalSql = baseSql + whereClause.toString() + " ORDER BY hd.NgayLap DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(finalSql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaHD"), rs.getString("TenKH"), rs.getString("TenNV"),
                        rs.getTimestamp("NgayLap"), rs.getBigDecimal("TongTien"), rs.getString("TrangThai")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> traCuuPhong(String tuKhoa, String trangThai) {
        List<Object[]> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        
        // SỬA LỖI: Join với LoaiPhong để lấy DonGia và SucChua
        String baseSql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua FROM Phong p " +
                         "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                         "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE 1=1";
        
        StringBuilder whereClause = new StringBuilder();

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            whereClause.append(" AND (p.MaPhong LIKE ? OR lp.TenLoai LIKE ?)");
            String pattern = "%" + tuKhoa.trim() + "%";
            params.add(pattern); params.add(pattern);
        }

        if (trangThai != null && !trangThai.equals("Tất cả")) {
            whereClause.append(" AND ttp.TenTrangThai = ?");
            params.add(trangThai); 
        }

        String finalSql = baseSql + whereClause.toString() + " ORDER BY p.MaPhong";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(finalSql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaPhong"), rs.getString("TenLoai"), rs.getString("TenTrangThai"),
                        rs.getBigDecimal("DonGia"), rs.getInt("SucChua")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public Object[] loadChiTietPhieuDatPhong(String maPhieu) {
        String sql = "SELECT p.*, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, kh.SoCMND AS CCCDKH, nv.HoTen AS TenNV " +
                     "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH LEFT JOIN NhanVien nv ON p.MaNhanVien = nv.MaNV WHERE p.MaPhieu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("MaPhieu"), rs.getString("MaKhachHang"), rs.getString("TenKH"),
                        rs.getString("SdtKH"), rs.getString("CCCDKH"), rs.getString("MaPhong"),
                        rs.getTimestamp("NgayDangKi"), rs.getTimestamp("NgayNhan"), rs.getTimestamp("NgayTraDuKien"),
                        rs.getBigDecimal("TienCoc"), rs.getString("TinhTrang"), rs.getString("MaNhanVien"), rs.getString("TenNV")
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Object[] loadChiTietHoaDon(String maHD) {
        String sql = "SELECT hd.MaHD, hd.MaKH, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, " +
                     "hd.MaNV, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai, " +
                     "hd.MaKhuyenMai, hd.MaPhieuDat, hd.TienPhong, hd.TienDichVu, hd.TienGiam, hd.ThueVAT " +
                     "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE hd.MaHD = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("MaHD"), rs.getString("MaKH"), rs.getString("TenKH"), rs.getString("SdtKH"),
                        rs.getString("MaNV"), rs.getString("TenNV"), rs.getTimestamp("NgayLap"), rs.getBigDecimal("TongTien"),
                        rs.getString("TrangThai"), rs.getString("MaKhuyenMai"), rs.getString("MaPhieuDat"),
                        rs.getBigDecimal("TienPhong"), rs.getBigDecimal("TienDichVu"), rs.getBigDecimal("TienGiam"), rs.getBigDecimal("ThueVAT")
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Object[] loadChiTietPhong(String maPhong) {
        if (maPhong == null || !maPhong.matches(REGEX_MA_PHONG)) return null;
        // SỬA LỖI: Join lấy thông tin từ LoaiPhong
        String sql = "SELECT p.MaPhong, p.MaLoaiPhong, lp.TenLoai, lp.DonGia, lp.SucChua, p.MaTrangThai, ttp.TenTrangThai, lp.MoTa AS MoTaLoai " +
                     "FROM Phong p " +
                     "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE p.MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("MaPhong"),      // 0
                        rs.getString("MaLoaiPhong"),  // 1
                        rs.getString("TenLoai"),       // 2
                        rs.getBigDecimal("DonGia"),    // 3 
                        rs.getInt("SucChua"),         // 4
                        rs.getString("MaTrangThai"),  // 5
                        rs.getString("TenTrangThai"), // 6
                        rs.getString("MoTaLoai")      // 7
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}