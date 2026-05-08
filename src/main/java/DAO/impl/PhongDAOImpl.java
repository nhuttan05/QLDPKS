package DAO.impl;

import DAO.IPhongDAO;
import Entity.Phong;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PhongDAOImpl extends UnicastRemoteObject implements IPhongDAO {
    private static final long serialVersionUID = 1L;
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public PhongDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<Object[]> getDanhSachPhongFull() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua, " +
                         "       kh.HoTen, pdp.NgayNhan, pdp.NgayTraDuKien, ttp.MaTrangThai, p.MoTa " +
                         "FROM Phong p " + 
                         "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                         "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
                         "LEFT JOIN ( " +
                         "    SELECT MaPhong, MaKhachHang, NgayNhan, NgayTraDuKien, " +
                         "           ROW_NUMBER() OVER(PARTITION BY MaPhong ORDER BY NgayNhan DESC) as rn " +
                         "    FROM PhieuDatPhong " + 
                         "    WHERE TinhTrang IN ('DA_NHAN', 'CHO_NHAN') " +
                         ") AS pdp ON p.MaPhong = pdp.MaPhong AND pdp.rn = 1 " +
                         "LEFT JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
                         "ORDER BY p.MaPhong";
            
            Query query = em.createNativeQuery(sql);
            @SuppressWarnings("unchecked")
            List<Object[]> results = query.getResultList();
            
            // Xử lý logic "Tới hạn" nếu ngày trả dự kiến <= hôm nay
            LocalDate today = LocalDate.now();
            for (Object[] row : results) {
                String maTrangThai = (String) row[8];
                Object ngayTraObj = row[7];
                if (("DSD".equals(maTrangThai) || "Đang sử dụng".equals(row[2])) && ngayTraObj != null) {
                    LocalDate ngayTra;
                    if (ngayTraObj instanceof java.sql.Date) ngayTra = ((java.sql.Date) ngayTraObj).toLocalDate();
                    else if (ngayTraObj instanceof java.sql.Timestamp) ngayTra = ((java.sql.Timestamp) ngayTraObj).toLocalDateTime().toLocalDate();
                    else ngayTra = LocalDate.parse(ngayTraObj.toString());
                    
                    if (ngayTra.isEqual(today) || ngayTra.isBefore(today)) {
                        row[2] = "Tới hạn";
                    }
                }
            }
            return results;
        } finally {
            em.close();
        }
    }

    @Override
    public Object[] getPhongByIdSimple(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            Phong phong = em.find(Phong.class, maPhong);
            if (phong != null) {
                return new Object[] { phong.getMaPhong(), "Loai", "Trang Thai", phong.getGiaTienMotDem(), phong.getSucChua(), "" };
            }
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updatePhongTrangThai(String maPhong, String maTrangThaiMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Sử dụng Native Query để đảm bảo cập nhật trực tiếp xuống database
            int updated = em.createNativeQuery("UPDATE Phong SET MaTrangThai = ?1 WHERE MaPhong = ?2")
                .setParameter(1, maTrangThaiMoi)
                .setParameter(2, maPhong)
                .executeUpdate();
            tx.commit();
            
            // Nếu đổi sang trạng thái dọn dẹp (DD), tự động chuyển về TRONG sau 30 phút
            if ("DD".equals(maTrangThaiMoi) && updated > 0) {
                scheduler.schedule(() -> {
                    try {
                        donDepXong(maPhong);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }, 30, TimeUnit.MINUTES);
            }
            
            return updated > 0;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addPhong(Phong phong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(phong);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> filterPhong(String tenTrangThai, String tenLoai, String khoangGia, String sucChuaStr) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT p.MaPhong, lp.TenLoai, " +
                "CASE WHEN ttp.MaTrangThai = 'DSD' AND pdp.NgayTraDuKien < NOW() THEN 'Tới hạn' ELSE ttp.TenTrangThai END as TenTrangThai, " +
                "lp.DonGia, lp.SucChua, " +
                "kh.HoTen, pdp.NgayNhan, pdp.NgayTraDuKien, ttp.MaTrangThai, p.MoTa " +
                "FROM Phong p " +
                "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
                "LEFT JOIN ( " +
                "    SELECT MaPhong, MaKhachHang, NgayNhan, NgayTraDuKien, " +
                "           ROW_NUMBER() OVER(PARTITION BY MaPhong ORDER BY NgayNhan DESC) as rn " +
                "    FROM PhieuDatPhong " +
                "    WHERE TinhTrang = 'DA_NHAN' " +
                ") AS pdp ON p.MaPhong = pdp.MaPhong AND pdp.rn = 1 " +
                "LEFT JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
                "WHERE ttp.MaTrangThai <> 'DA_AN' "
            );

            if (tenTrangThai != null && !tenTrangThai.equals("Tất cả TT")) {
                sql.append(" AND ttp.TenTrangThai = :tenTrangThai");
            }
            if (tenLoai != null && !tenLoai.equals("Tất cả Loại")) {
                sql.append(" AND lp.TenLoai = :tenLoai");
            }
            if (sucChuaStr != null && !sucChuaStr.isEmpty()) {
                if (sucChuaStr.contains("1")) sql.append(" AND lp.SucChua = 1");
                else if (sucChuaStr.contains("2")) sql.append(" AND lp.SucChua = 2");
                else if (sucChuaStr.contains("3")) sql.append(" AND lp.SucChua >= 3");
            }

            Query query = em.createNativeQuery(sql.toString());
            if (tenTrangThai != null && !tenTrangThai.equals("Tất cả TT")) query.setParameter("tenTrangThai", tenTrangThai);
            if (tenLoai != null && !tenLoai.equals("Tất cả Loại")) query.setParameter("tenLoai", tenLoai);

            @SuppressWarnings("unchecked")
            List<Object[]> results = query.getResultList();
            return results;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> getDanhSachPhongTheoTrangThai(String maTrangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT p.MaPhong, p.MaPhong, lp.TenLoai, lp.DonGia, lp.DonGia, p.MoTa, '', '', '', p.MoTa " +
                         "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                         "WHERE p.MaTrangThai = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maTrangThai);
            @SuppressWarnings("unchecked")
            List<Object[]> results = query.getResultList();
            return results;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean swapRoomData(String sourceRoomId, String targetRoomId) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            
            // 1. Lấy trạng thái và giá mới
            String statusToMove = (String) em.createNativeQuery("SELECT MaTrangThai FROM Phong WHERE MaPhong = ?1").setParameter(1, sourceRoomId).getSingleResult();
            BigDecimal newPrice = (BigDecimal) em.createNativeQuery("SELECT lp.DonGia FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong WHERE p.MaPhong = ?1").setParameter(1, targetRoomId).getSingleResult();

            // 2. Kiểm tra xem phòng đích có phiếu đặt nào không để quyết định cách swap
            Long countTarget = (Long) em.createNativeQuery("SELECT COUNT(*) FROM PhieuDatPhong WHERE MaPhong = ?1 AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN')").setParameter(1, targetRoomId).getSingleResult();

            if (countTarget == 0) {
                // TRƯỜNG HỢP PHÒNG ĐÍCH TRỐNG: Update trực tiếp (Tránh lỗi FK 'TEMP_SWAP')
                em.createNativeQuery("UPDATE PhieuDatPhong SET MaPhong = ?1 WHERE MaPhong = ?2 AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN')").setParameter(1, targetRoomId).setParameter(2, sourceRoomId).executeUpdate();
                em.createNativeQuery("UPDATE ChiTietHoaDon SET MaPhong = ?1, DonGiaPhong = ?2 WHERE MaPhong = ?3 AND NgayTraPhong IS NULL").setParameter(1, targetRoomId).setParameter(2, newPrice).setParameter(3, sourceRoomId).executeUpdate();
            } else {
                // TRƯỜNG HỢP ĐỔI 2 PHÒNG ĐỀU ĐANG CÓ KHÁCH (Cần tắt FK check tạm thời hoặc dùng mã tồn tại)
                em.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();
                em.createNativeQuery("UPDATE PhieuDatPhong SET MaPhong = 'TMP' WHERE MaPhong = ?1 AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN')").setParameter(1, sourceRoomId).executeUpdate();
                em.createNativeQuery("UPDATE PhieuDatPhong SET MaPhong = ?1 WHERE MaPhong = ?2 AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN')").setParameter(1, sourceRoomId).setParameter(2, targetRoomId).executeUpdate();
                em.createNativeQuery("UPDATE PhieuDatPhong SET MaPhong = ?1 WHERE MaPhong = 'TMP' AND TinhTrang IN ('DA_NHAN', 'CHO_NHAN')").setParameter(1, targetRoomId).executeUpdate();
                
                em.createNativeQuery("UPDATE ChiTietHoaDon SET MaPhong = 'TMP' WHERE MaPhong = ?1 AND NgayTraPhong IS NULL").setParameter(1, sourceRoomId).executeUpdate();
                em.createNativeQuery("UPDATE ChiTietHoaDon SET MaPhong = ?1, DonGiaPhong = ?2 WHERE MaPhong = ?3 AND NgayTraPhong IS NULL").setParameter(1, sourceRoomId).setParameter(2, newPrice).setParameter(3, targetRoomId).executeUpdate();
                em.createNativeQuery("UPDATE ChiTietHoaDon SET MaPhong = ?1, DonGiaPhong = ?2 WHERE MaPhong = 'TMP' AND NgayTraPhong IS NULL").setParameter(1, targetRoomId).setParameter(2, newPrice).executeUpdate();
                em.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
            }

            // 3. Cập nhật trạng thái phòng
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = ?1 WHERE MaPhong = ?2").setParameter(1, statusToMove).setParameter(2, targetRoomId).executeUpdate();
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = 'DD' WHERE MaPhong = ?1").setParameter(1, sourceRoomId).executeUpdate();

            tx.commit();
            updatePhongTrangThai(sourceRoomId, "DD");
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean checkInPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Update Room status to DANG_SU_DUNG (DSD)
            Phong p = em.find(Phong.class, maPhong);
            if (p != null) p.setMaTrangThai("DSD");

            // Update PhieuDatPhong status to DA_NHAN
            em.createQuery("UPDATE PhieuDatPhong p SET p.tinhTrang = enums.TrangThaiPhieuDat.DA_NHAN WHERE p.maPhong = :maPhong AND p.tinhTrang = enums.TrangThaiPhieuDat.CHO_NHAN")
              .setParameter("maPhong", maPhong).executeUpdate();

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean checkOutPhong(String maPhong) throws RemoteException {
        return checkOutMultiple(java.util.Collections.singletonList(maPhong));
    }

    @Override
    public boolean checkOutMultiple(List<String> maPhongList) throws RemoteException {
        if (maPhongList == null || maPhongList.isEmpty()) return false;
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (String ma : maPhongList) {
                em.createNativeQuery("UPDATE Phong SET MaTrangThai = 'DD' WHERE MaPhong = ?1").setParameter(1, ma).executeUpdate();
                em.createNativeQuery("UPDATE PhieuDatPhong SET TinhTrang = 'DA_TRA' WHERE MaPhong = ?1 AND TinhTrang = 'DA_NHAN'").setParameter(1, ma).executeUpdate();
                em.createNativeQuery("UPDATE ChiTietHoaDon SET NgayTraPhong = NOW() WHERE MaPhong = ?1 AND NgayTraPhong IS NULL").setParameter(1, ma).executeUpdate();
            }
            tx.commit();
            for (String ma : maPhongList) { updatePhongTrangThai(ma, "DD"); }
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean donDepXong(String maPhong) throws RemoteException {
        return updatePhongTrangThai(maPhong, "TRONG");
    }

    @Override
    public int donDepTatCaPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createQuery("UPDATE Phong p SET p.maTrangThai = 'TRONG' WHERE p.maTrangThai = 'DD'").executeUpdate();
            tx.commit();
            return updated;
        } catch (Exception e) { if (tx.isActive()) tx.rollback(); return 0; }
        finally { em.close(); }
    }

    @Override
    public int anNhieuPhong(List<String> maPhongList) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createQuery("UPDATE Phong p SET p.maTrangThai = 'DA_AN' WHERE p.maPhong IN :list")
              .setParameter("list", maPhongList).executeUpdate();
            tx.commit();
            return updated;
        } catch (Exception e) { if (tx.isActive()) tx.rollback(); return 0; }
        finally { em.close(); }
    }

    @Override
    public int khoiPhucNhieuPhong(List<String> maPhongList) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createQuery("UPDATE Phong p SET p.maTrangThai = 'TRONG' WHERE p.maPhong IN :list AND p.maTrangThai = 'DA_AN'")
              .setParameter("list", maPhongList).executeUpdate();
            tx.commit();
            return updated;
        } catch (Exception e) { if (tx.isActive()) tx.rollback(); return 0; }
        finally { em.close(); }
    }

    @Override
    public List<String> getDanhSachTenLoaiPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT lp.tenLoai FROM LoaiPhong lp", String.class).getResultList();
        } finally { em.close(); }
    }

    @Override
    public String getMaLoaiPhongByTen(String tenLoai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            List<String> results = em.createQuery("SELECT lp.maLoaiPhong FROM LoaiPhong lp WHERE lp.tenLoai = :ten", String.class)
                                     .setParameter("ten", tenLoai).getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally { em.close(); }
    }

    @Override
    public BigDecimal getDonGiaApDung(String maPhong, LocalDate ngayCheckin) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            Phong p = em.find(Phong.class, maPhong);
            if (p == null) return BigDecimal.ZERO;
            
            BigDecimal basePrice = p.getGiaTienMotDem();
            String jpql = "SELECT b.heSoGia FROM BangGiaDacBiet b WHERE b.maLoaiPhong = :maLoai AND b.ngayApDung = :ngay";
            List<Double> results = em.createQuery(jpql, Double.class)
                .setParameter("maLoai", p.getMaLoaiPhong())
                .setParameter("ngay", ngayCheckin)
                .getResultList();
                
            if (!results.isEmpty()) {
                double heSo = results.get(0);
                return basePrice.multiply(BigDecimal.valueOf(heSo));
            }
            return basePrice;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Integer> getTinhTrangPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT ttp.TenTrangThai, COUNT(p.MaPhong) " +
                         "FROM Phong p JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
                         "GROUP BY ttp.TenTrangThai";
            Query query = em.createNativeQuery(sql);
            @SuppressWarnings("unchecked")
            List<Object[]> results = (List<Object[]>) query.getResultList();
            Map<String, Integer> map = new HashMap<>();
            for (Object[] row : results) {
                map.put((String) row[0], ((Long) row[1]).intValue());
            }
            return map;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Integer> getTanSuatDatPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT MaPhong, COUNT(*) FROM PhieuDatPhong GROUP BY MaPhong";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).getResultList();
            Map<String, Integer> map = new HashMap<>();
            for (Object[] row : results) {
                map.put((String) row[0], ((Long) row[1]).intValue());
            }
            return map;
        } finally { em.close(); }
    }

    @Override
    public boolean updatePhong(String maPhong, String maLoaiPhong, BigDecimal giaTien, int sucChua, String moTa, int tang) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Phong p = em.find(Phong.class, maPhong);
            if (p != null) {
                p.setMaLoaiPhong(maLoaiPhong);
                p.setGiaTienMotDem(giaTien);
                p.setSucChua(sucChua);
                p.setMoTa(moTa);
                p.setTang(tang);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean deletePhongPermanently(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Phong p = em.find(Phong.class, maPhong);
            if (p != null) { em.remove(p); tx.commit(); return true; }
            tx.rollback(); return false;
        } catch (Exception e) { if (tx.isActive()) tx.rollback(); return false; }
        finally { em.close(); }
    }

    @Override
    public int xoaTatCaPhongAn() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int deleted = em.createQuery("DELETE FROM Phong p WHERE p.maTrangThai = 'DA_AN'").executeUpdate();
            tx.commit();
            return deleted;
        } catch (Exception e) { if (tx.isActive()) tx.rollback(); return 0; }
        finally { em.close(); }
    }
}
