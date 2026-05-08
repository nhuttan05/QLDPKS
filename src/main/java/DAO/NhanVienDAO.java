package DAO;

import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import ConnectDB.DatabaseConnection;
import Entity.NhanVien;
import enums.TrangThaiNhanVien;

public class NhanVienDAO {

    public NhanVienDAO() {}

    public String generateStructID(String role, String gender, int year) {
        // 1. Role Code [A/M/R]
        String roleCode = "R"; // Default Receptionist
        if ("QTV".equals(role)) roleCode = "A";
        else if ("QL".equals(role)) roleCode = "M";
        
        // 2. Gender Code [M/F]
        String genderCode = "Nam".equalsIgnoreCase(gender) ? "M" : "F";
        
        // 3. Year Code [yy]
        String yearCode = String.valueOf(year).substring(2);
        
        // Prefix: NV + Role + Gender + Year (Ví dụ: NVRM25)
        String prefix = "NV" + roleCode + genderCode + yearCode;
        
        // 4. Sequence [xxx]
        int nextSeq = 1;
        String sql = "SELECT MAX(MaNV) FROM NhanVien WHERE MaNV LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String maxId = rs.getString(1);
                    if (maxId != null && maxId.length() >= prefix.length() + 3) {
                        try {
                            String seqStr = maxId.substring(maxId.length() - 3);
                            nextSeq = Integer.parseInt(seqStr) + 1;
                        } catch (NumberFormatException e) {}
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        
        return String.format("%s%03d", prefix, nextSeq);
    }

    
    public NhanVien kiemTraDangNhap(String maNV, String plainPassword) throws SQLException {
        String query = "SELECT * FROM NhanVien WHERE MaNV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, maNV);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("MatKhau");
                    if (storedPassword != null && storedPassword.equals(plainPassword)) {
                        return mapResultSetToNhanVien(rs);
                    }
                }
            }
        }
        return null;
    }

    public List<String[]> getNhanVienCaLam() throws SQLException {
        List<String[]> danhSach = new ArrayList<>();
        String query = "SELECT HoTen, MaLoaiNhanVien, TrangThai FROM NhanVien WHERE MaLoaiNhanVien IN ('QL', 'LT')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String hoTen = rs.getString("HoTen");
                String maLoai = rs.getString("MaLoaiNhanVien");
                String trangThai = rs.getString("TrangThai");
                String vaiTro = "QL".equals(maLoai) ? "Quản lý" : ("LT".equals(maLoai) ? "Lễ tân" : "Khác");
                danhSach.add(new String[]{hoTen + " (" + vaiTro + ")", trangThai});
            }
        }
        return danhSach;
    }

    public String generateSmartMaNV(String roleCode, String gioiTinh) throws SQLException {
        String prefix = "NV"; 
        int nextNumber = 1;
        String sql = "SELECT MAX(CAST(SUBSTRING(MaNV, 3, LEN(MaNV)-2) AS INT)) FROM NhanVien WHERE MaNV LIKE 'NV%'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                int max = rs.getInt(1);
                if(!rs.wasNull()) nextNumber = max + 1;
            }
        }
        return String.format("%s%03d", prefix, nextNumber);
    }

    public boolean add(NhanVien nv) throws SQLException {
        if (getByCMND(nv.getSoCCCD()) != null) throw new SQLException("CCCD_DUPLICATE");

        if (nv.getMaNV() == null || nv.getMaNV().isEmpty()) {
            nv.setMaNV(generateSmartMaNV(nv.getMaLoaiNhanVien(), nv.getGioiTinh()));
        }

        String sql = "INSERT INTO NhanVien (MaNV, HoTen, NgaySinh, SoCMND, SoDienThoai, Email, " +
                     "MaLoaiNhanVien, MatKhau, TrangThai, GioiTinh, MaDiaChi, QuanLy, AnhDaiDien) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nv.getMaNV());
            ps.setString(2, nv.getHoTen());
            ps.setObject(3, nv.getNgaySinh());
            ps.setString(4, nv.getSoCCCD());
            ps.setString(5, nv.getSoDienThoai());
            ps.setString(6, nv.getEmail());
            ps.setString(7, nv.getMaLoaiNhanVien());
            ps.setString(8, nv.getMatKhau());
            ps.setString(9, nv.getTrangThai() != null ? nv.getTrangThai().name() : TrangThaiNhanVien.DANG_LAM_VIEC.name());
            ps.setString(10, nv.getGioiTinh());
            ps.setString(11, nv.getMaDiaChi());
            ps.setString(12, nv.getQuanLy());
            ps.setString(13, nv.getAnhDaiDien());
            
            boolean success = ps.executeUpdate() > 0;
            if(success) {
                createDefaultContract(nv);
            }
            return success;
        }
    }

    private void createDefaultContract(NhanVien nv) {
        String sql = "INSERT INTO HopDong (MaNV, LoaiHD, NgayKy, NgayHetHan, LuongCoBan, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nv.getMaNV());
            ps.setString(2, "Có thời hạn");
            ps.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
            ps.setDate(4, java.sql.Date.valueOf(LocalDate.now().plusYears(1)));
            double luong = 8000000;
            if("QL".equals(nv.getMaLoaiNhanVien())) luong = 20000000;
            else if("QTV".equals(nv.getMaLoaiNhanVien())) luong = 30000000;
            ps.setBigDecimal(5, new java.math.BigDecimal(luong));
            ps.setString(6, "HIEU_LUC");
            ps.executeUpdate();
        } catch(Exception e) { e.printStackTrace(); }
    }

    public boolean promoteEmployee(String maNV, String newRole) throws SQLException {
        String sql = "UPDATE NhanVien SET MaLoaiNhanVien = ? WHERE MaNV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newRole);
            ps.setString(2, maNV);
            return ps.executeUpdate() > 0;
        }
    }

    public NhanVien getByMaNV(String maNV) throws SQLException {
        String sql = "SELECT * FROM NhanVien WHERE MaNV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToNhanVien(rs);
            }
        }
        return null;
    }

    public NhanVien getByCMND(String soCMND) throws SQLException {
        String sql = "SELECT * FROM NhanVien WHERE SoCMND = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soCMND);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToNhanVien(rs);
            }
        }
        return null;
    }

    public boolean update(NhanVien nv) throws SQLException {
        String sql = "UPDATE NhanVien SET HoTen=?, NgaySinh=?, SoCMND=?, SoDienThoai=?, Email=?, " +
                     "MaLoaiNhanVien=?, MatKhau=?, TrangThai=?, GioiTinh=?, MaDiaChi=?, QuanLy=?, AnhDaiDien=? " +
                     "WHERE MaNV=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nv.getHoTen());
            ps.setObject(2, nv.getNgaySinh());
            ps.setString(3, nv.getSoCCCD());
            ps.setString(4, nv.getSoDienThoai());
            ps.setString(5, nv.getEmail());
            ps.setString(6, nv.getMaLoaiNhanVien());
            ps.setString(7, nv.getMatKhau());
            ps.setString(8, nv.getTrangThai() != null ? nv.getTrangThai().name() : null);
            ps.setString(9, nv.getGioiTinh());
            ps.setString(10, nv.getMaDiaChi());
            ps.setString(11, nv.getQuanLy());
            ps.setString(12, nv.getAnhDaiDien());
            ps.setString(13, nv.getMaNV());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusInDAO(String maNV, String newStatus) throws SQLException {
        String sql = "UPDATE NhanVien SET TrangThai = ? WHERE MaNV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setString(2, maNV);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean delete(String maNV) throws SQLException {
        String sql = "DELETE FROM NhanVien WHERE MaNV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, maNV);
            return stmt.executeUpdate() > 0;
        }
    }

    private NhanVien mapResultSetToNhanVien(ResultSet rs) throws SQLException {
        NhanVien user = new NhanVien();
        user.setMaNV(rs.getString("MaNV"));
        user.setHoTen(rs.getString("HoTen"));
        user.setMaLoaiNhanVien(rs.getString("MaLoaiNhanVien"));
        user.setSoCCCD(rs.getString("SoCMND"));
        user.setSoDienThoai(rs.getString("SoDienThoai"));
        user.setEmail(rs.getString("Email"));
        user.setMaDiaChi(rs.getString("MaDiaChi"));
        user.setGioiTinh(rs.getString("GioiTinh"));
        user.setMatKhau(rs.getString("MatKhau"));
        user.setQuanLy(rs.getString("QuanLy"));
        user.setAnhDaiDien(rs.getString("AnhDaiDien"));
        try { user.setNgaySinh(rs.getDate("NgaySinh").toLocalDate()); } catch (Exception e) { user.setNgaySinh(null); }
        try {
            String ts = rs.getString("TrangThai");
            if (ts != null) user.setTrangThai(TrangThaiNhanVien.valueOf(ts));
        } catch (Exception e) { user.setTrangThai(TrangThaiNhanVien.DANG_LAM_VIEC); }
        return user;
    }

    public String requestPasswordReset(String email) throws SQLException {
        String generatedOtp = null;
        if (checkEmailExists(email)) {
            generatedOtp = String.valueOf(new Random().nextInt(900000) + 100000);
            String sql = "UPDATE NhanVien SET ResetOTP = ?, ResetOTPExpiry = ? WHERE Email = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, generatedOtp);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now().plusMinutes(5)));
                ps.setString(3, email);
                ps.executeUpdate();
            }
        }
        return generatedOtp;
    }

    private boolean checkEmailExists(String email) throws SQLException {
        String sql = "SELECT MaNV FROM NhanVien WHERE Email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public boolean verifyOTP(String email, String otp) throws SQLException {
        String sql = "SELECT ResetOTP, ResetOTPExpiry FROM NhanVien WHERE Email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbOtp = rs.getString("ResetOTP");
                    Timestamp expiry = rs.getTimestamp("ResetOTPExpiry");
                    if (dbOtp != null && dbOtp.equals(otp) && expiry.after(Timestamp.valueOf(LocalDateTime.now()))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean updatePassword(String email, String newPassword) throws SQLException {
        String sql = "UPDATE NhanVien SET MatKhau = ?, ResetOTP = NULL, ResetOTPExpiry = NULL WHERE Email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        }
    }

    public String resetPasswordAndGetNew(String email) throws SQLException {
        String newPass = generateRandomPassword(6);
        String sql = "UPDATE NhanVien SET MatKhau = ?, ResetOTP = NULL, ResetOTPExpiry = NULL WHERE Email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPass);
            ps.setString(2, email);
            if (ps.executeUpdate() > 0) return newPass;
        }
        return null;
    }

    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }
    
    public boolean promoteAndChangeID(String oldID, String newRole, String gender) throws SQLException {
        // 1. Tạo ID mới dựa trên Role mới, Giới tính cũ, Năm hiện tại
        String newID = generateStructID(newRole, gender, Year.now().getValue());
        
        // 2. Câu lệnh Update (Lưu ý: DB cần set ON UPDATE CASCADE ở các khóa ngoại liên kết)
        String sql = "UPDATE NhanVien SET MaNV = ?, MaLoaiNhanVien = ? WHERE MaNV = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newID);
            ps.setString(2, newRole);
            ps.setString(3, oldID);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Nếu lỗi FK, thường do chưa set Cascade Update trong SQL Server
            System.err.println("Lỗi đổi ID: Kiểm tra Foreign Key Constraints (ON UPDATE CASCADE)");
            throw e;
        }
    }
}