package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import ConnectDB.DatabaseConnection;
import Entity.KhuyenMai;
import enums.TrangThaiKhuyenMai;

public class KhuyenMaiDAO {

    public static final String TRANGTHAI_DA_AN = "Đã ẩn"; 

    public List<KhuyenMai> getAllKhuyenMai() {
        return getFilteredKhuyenMai("", "Tất cả loại", "Tất cả");
    }
    
    public List<KhuyenMai> getFilteredKhuyenMai(String tuKhoa, String loai, String trangThai) {
        List<KhuyenMai> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM KhuyenMai WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // Loại bỏ các khuyến mãi đã ẩn mặc định
        if (!TRANGTHAI_DA_AN.equals(trangThai)) {
            sql.append(" AND TrangThai != ?");
            params.add(TRANGTHAI_DA_AN);
        }
        
        // Lọc theo từ khóa
        if (tuKhoa != null && !tuKhoa.isEmpty()) {
            sql.append(" AND (TenKM LIKE ? OR MaKhuyenMai LIKE ?)");
            params.add("%" + tuKhoa + "%");
            params.add("%" + tuKhoa + "%");
        }
        
        // Logic lọc loại: Phòng/Dịch vụ sẽ bao gồm cả loại 'ALL'
        if (loai != null && !loai.equals("Tất cả loại")) {
            String dbLoai = loai.equals("Phòng") ? "PHONG" : "DICHVU";
            sql.append(" AND (LoaiKhuyenMai = ? OR LoaiKhuyenMai = 'ALL')");
            params.add(dbLoai);
        }
        
        // Lọc theo trạng thái thời gian
        if (trangThai != null && !trangThai.equals("Tất cả") && !TRANGTHAI_DA_AN.equals(trangThai)) {
            if ("DANG_DIEN_RA".equals(trangThai)) {
                sql.append(" AND (TrangThai = 'DANG_DIEN_RA' OR TrangThai = N'Đang diễn ra' OR TrangThai = N'Hoạt động')");
            } else if ("SAP_DIEN_RA".equals(trangThai)) {
                sql.append(" AND (TrangThai = 'SAP_DIEN_RA' OR TrangThai = N'Sắp diễn ra' OR TrangThai = N'Sắp tới')");
            } else if ("DA_KET_THUC".equals(trangThai)) {
                sql.append(" AND (TrangThai = 'DA_KET_THUC' OR TrangThai = N'Đã kết thúc' OR TrangThai = N'Hết hạn')");
            } else {
                sql.append(" AND TrangThai = ?");
                params.add(trangThai);
            }
        } else if (TRANGTHAI_DA_AN.equals(trangThai)) {
             sql.append(" AND (TrangThai = ? OR TrangThai = N'Đã ẩn')");
             params.add(TRANGTHAI_DA_AN);
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToKhuyenMai(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateSmartMaKM() throws SQLException {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String prefix = "KM" + today;
        int nextSequence = 1;

        String sql = "SELECT MAX(MaKhuyenMai) FROM KhuyenMai WHERE MaKhuyenMai LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String maxID = rs.getString(1);
                    if (maxID != null && maxID.length() >= 11) {
                        try { nextSequence = Integer.parseInt(maxID.substring(8)) + 1; }
                        catch(Exception e) { nextSequence = 1; }
                    }
                }
            }
        }
        return String.format("%s%03d", prefix, nextSequence);
    }
    
    public boolean addKhuyenMai(KhuyenMai km) {
        String sql = "INSERT INTO KhuyenMai (MaKhuyenMai, TenKM, LoaiKhuyenMai, ChietKhau, NgayBatDau, NgayKetThuc, MoTa, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (km.getMaKhuyenMai() == null || km.getMaKhuyenMai().isEmpty()) {
                km.setMaKhuyenMai(generateSmartMaKM());
            }

            ps.setString(1, km.getMaKhuyenMai());
            ps.setString(2, km.getTenKM());
            ps.setString(3, km.getLoaiKhuyenMai());
            ps.setString(4, km.getChietKhau());
            ps.setDate(5, java.sql.Date.valueOf(km.getNgayBatDau()));
            ps.setDate(6, java.sql.Date.valueOf(km.getNgayKetThuc()));
            ps.setString(7, km.getMoTa());
            ps.setString(8, km.getTrangThai().name());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateKhuyenMai(KhuyenMai km) {
        String sql = "UPDATE KhuyenMai SET TenKM = ?, LoaiKhuyenMai = ?, ChietKhau = ?, NgayBatDau = ?, NgayKetThuc = ?, MoTa = ?, TrangThai = ? WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, km.getTenKM());
            ps.setString(2, km.getLoaiKhuyenMai());
            ps.setString(3, km.getChietKhau());
            ps.setDate(4, java.sql.Date.valueOf(km.getNgayBatDau()));
            ps.setDate(5, java.sql.Date.valueOf(km.getNgayKetThuc()));
            ps.setString(6, km.getMoTa());
            ps.setString(7, km.getTrangThai().name());
            ps.setString(8, km.getMaKhuyenMai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean anKhuyenMai(String maKhuyenMai) {
        String sql = "UPDATE KhuyenMai SET TrangThai = ? WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TRANGTHAI_DA_AN);
            ps.setString(2, maKhuyenMai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public KhuyenMai getKhuyenMaiById(String maKM) throws SQLException {
        String sql = "SELECT * FROM KhuyenMai WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKM);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToKhuyenMai(rs);
            }
        }
        return null;
    }

    public boolean updateTrangThai(String maKM, String trangThaiMoi) {
        String sql = "UPDATE KhuyenMai SET TrangThai = ? WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setString(2, maKM);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private KhuyenMai mapRowToKhuyenMai(ResultSet rs) throws SQLException {
        KhuyenMai km = new KhuyenMai();
        km.setMaKhuyenMai(rs.getString("MaKhuyenMai"));
        km.setTenKM(rs.getString("TenKM"));
        km.setChietKhau(rs.getString("ChietKhau"));
        km.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
        km.setNgayKetThuc(rs.getDate("NgayKetThuc").toLocalDate());
        km.setLoaiKhuyenMai(rs.getString("LoaiKhuyenMai"));
        km.setMoTa(rs.getString("MoTa"));
        
        String tt = rs.getString("TrangThai");
        try {
            km.setTrangThai(TrangThaiKhuyenMai.valueOf(tt));
        } catch(Exception e) {
            if(tt.contains("Sắp")) km.setTrangThai(TrangThaiKhuyenMai.SAP_DIEN_RA);
            else if(tt.contains("kết thúc")) km.setTrangThai(TrangThaiKhuyenMai.DA_KET_THUC);
            else km.setTrangThai(TrangThaiKhuyenMai.DANG_DIEN_RA);
        }
        return km;
    }
}