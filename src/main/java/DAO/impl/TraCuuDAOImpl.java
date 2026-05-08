package DAO.impl;

import DAO.ITraCuuDAO;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class TraCuuDAOImpl extends UnicastRemoteObject implements ITraCuuDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public TraCuuDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Object[]> traCuuPhieuDatPhong(String tuKhoa, String trangThai) throws RemoteException {
        String baseSql = "SELECT p.MaPhieu, kh.HoTen AS TenKH, p.MaPhong, p.NgayDangKi, p.NgayNhan, p.TienCoc, p.TinhTrang " + 
                         "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH WHERE 1=1";
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            where.append(" AND (p.MaPhieu LIKE ?1 OR p.MaPhong LIKE ?2 OR kh.HoTen LIKE ?3 OR kh.SoDienThoai LIKE ?4)");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 4; i++) params.add(pattern);
        }
        if (trangThai != null && !trangThai.equals("Tất cả")) {
            where.append(" AND p.TinhTrang = ?" + (params.size() + 1));
            if (trangThai.equals("Chờ nhận phòng")) params.add("CHO_NHAN");
            else if (trangThai.equals("Đã nhận phòng")) params.add("DA_NHAN");
            else if (trangThai.equals("Đã trả phòng")) params.add("DA_TRA");
            else if (trangThai.equals("Đã hủy")) params.add("HUY");
            else params.add(trangThai);
        }
        Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY p.NgayDangKi DESC");
        for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
        return query.getResultList();
    }

    @Override
    public List<Object[]> traCuuHoaDon(String tuKhoa, String trangThai) throws RemoteException {
        String baseSql = "SELECT hd.MaHD, kh.HoTen AS TenKH, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai " + 
                         "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE 1=1";
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            where.append(" AND (hd.MaHD LIKE ?1 OR kh.HoTen LIKE ?2 OR nv.HoTen LIKE ?3)");
            String pattern = "%" + tuKhoa.trim() + "%";
            for (int i = 0; i < 3; i++) params.add(pattern);
        }
        if (trangThai != null && !trangThai.equals("Tất cả")) {
            where.append(" AND hd.TrangThai = ?" + (params.size() + 1));
            if (trangThai.equals("Đã thanh toán")) params.add("DA_THANH_TOAN");
            else if (trangThai.equals("Chưa thanh toán")) params.add("CHUA_THANH_TOAN");
            else params.add(trangThai);
        }
        Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY hd.NgayLap DESC");
        for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
        return query.getResultList();
    }

    @Override
    public List<Object[]> traCuuPhong(String tuKhoa, String trangThai) throws RemoteException {
        String baseSql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua FROM Phong p " +
                         "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                         "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE 1=1";
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            where.append(" AND (p.MaPhong LIKE ?1 OR lp.TenLoai LIKE ?2)");
            String pattern = "%" + tuKhoa.trim() + "%";
            params.add(pattern); params.add(pattern);
        }
        if (trangThai != null && !trangThai.equals("Tất cả")) {
            where.append(" AND ttp.TenTrangThai = ?" + (params.size() + 1));
            params.add(trangThai);
        }
        Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY p.MaPhong");
        for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
        return query.getResultList();
    }

    @Override
    public Object[] loadChiTietPhieuDatPhong(String maPhieu) throws RemoteException {
        String sql = "SELECT p.MaPhieu, p.MaKhachHang, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, kh.SoCMND AS CCCDKH, p.MaPhong, " +
                     "p.NgayDangKi, p.NgayNhan, p.NgayTraDuKien, p.TienCoc, p.TinhTrang, p.MaNhanVien, nv.HoTen AS TenNV " +
                     "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH LEFT JOIN NhanVien nv ON p.MaNhanVien = nv.MaNV WHERE p.MaPhieu = ?1";
        Query query = em.createNativeQuery(sql);
        query.setParameter(1, maPhieu);
        try {
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Object[] loadChiTietHoaDon(String maHD) throws RemoteException {
        String sql = "SELECT hd.MaHD, hd.MaKH, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, " +
                     "hd.MaNV, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai, " +
                     "hd.MaKhuyenMai, hd.MaPhieuDat, hd.TienPhong, hd.TienDichVu, hd.TienGiam, hd.ThueVAT " +
                     "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE hd.MaHD = ?1";
        Query query = em.createNativeQuery(sql);
        query.setParameter(1, maHD);
        try {
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Object[] loadChiTietPhong(String maPhong) throws RemoteException {
        String sql = "SELECT p.MaPhong, p.MaLoaiPhong, lp.TenLoai, lp.DonGia, lp.SucChua, p.MaTrangThai, ttp.TenTrangThai, lp.MoTa AS MoTaLoai " +
                     "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE p.MaPhong = ?1";
        Query query = em.createNativeQuery(sql);
        query.setParameter(1, maPhong);
        try {
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
    @Override
    public List<Object[]> globalSearch(String keyword) throws RemoteException {
        if (keyword == null || keyword.trim().isEmpty()) return new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        
        String sql = 
            // 1. Search Rooms (Include Price)
            "SELECT 'Phòng' AS Loai, p.MaPhong AS ID, lp.TenLoai AS Main, " +
            "CONCAT(FORMAT(lp.DonGia, 0), ' VNĐ') AS Ngay, ttp.TenTrangThai AS Detail " +
            "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
            "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
            "WHERE p.MaPhong LIKE ?1 OR lp.TenLoai LIKE ?1 " +
            "UNION ALL " +
            // 2. Search Customers
            "SELECT 'Khách Hàng' AS Loai, kh.MaKH AS ID, kh.HoTen AS Main, kh.SoCMND AS Ngay, kh.SoDienThoai AS Detail " +
            "FROM KhachHang kh " +
            "WHERE kh.HoTen LIKE ?1 OR kh.SoDienThoai LIKE ?1 OR kh.SoCMND LIKE ?1 " +
            "UNION ALL " +
            // 3. Search Invoices (Include Date)
            "SELECT 'Hóa Đơn' AS Loai, hd.MaHD AS ID, kh.HoTen AS Main, " +
            "FORMAT(hd.NgayLap, 'HH:mm dd/MM/yyyy') AS Ngay, hd.TrangThai AS Detail " +
            "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH " +
            "WHERE hd.MaHD LIKE ?1 OR kh.HoTen LIKE ?1 " +
            "UNION ALL " +
            // 4. Search Bookings
            "SELECT 'Phiếu Đặt' AS Loai, pdp.MaPhieu AS ID, kh.HoTen AS Main, " +
            "FORMAT(pdp.NgayDangKi, 'dd/MM/yyyy') AS Ngay, pdp.TinhTrang AS Detail " +
            "FROM PhieuDatPhong pdp JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
            "WHERE pdp.MaPhieu LIKE ?1 OR kh.HoTen LIKE ?1";

        Query query = em.createNativeQuery(sql);
        query.setParameter(1, pattern);
        return query.getResultList();
    }
}

