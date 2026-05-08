package DAO.impl;

import DAO.IPhieuDatPhongDAO;
import Entity.KhachHang;
import Entity.PhieuDatPhong;
import enums.TrangThaiPhieuDat;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhieuDatPhongDAOImpl extends UnicastRemoteObject implements IPhieuDatPhongDAO {
    private static final long serialVersionUID = 1L;

    public PhieuDatPhongDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean addPhieuDatPhong(PhieuDatPhong pdp, String strKhachDiCung, String maTrangThaiPhong) throws RemoteException {
        pdp.setKhachDiCung(strKhachDiCung);
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // 1. Lưu phiếu đặt phòng
            em.persist(pdp);
            
            // 2. Cập nhật trạng thái phòng ngay trong cùng transaction
            if (maTrangThaiPhong != null && !maTrangThaiPhong.isEmpty()) {
                em.createNativeQuery("UPDATE Phong SET MaTrangThai = ?1 WHERE MaPhong = ?2")
                    .setParameter(1, maTrangThaiPhong)
                    .setParameter(2, pdp.getMaPhong())
                    .executeUpdate();
            }
            
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<String> getDanhSachKhachDiCung(String maPhieu) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getKhachDiCung() != null) {
                return List.of(pdp.getKhachDiCung().split(","));
            }
            return List.of();
        } finally {
            em.close();
        }
    }

    @Override
    public PhieuDatPhong getActivePhieuDatPhongByMaPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Lấy phiếu mới nhất đang trong trạng thái chờ nhận hoặc đã nhận
            String jpql = "SELECT p FROM PhieuDatPhong p WHERE p.maPhong = :maPhong AND p.tinhTrang IN (:tt1, :tt2) ORDER BY p.ngayNhan DESC";
            List<PhieuDatPhong> results = em.createQuery(jpql, PhieuDatPhong.class)
                .setParameter("maPhong", maPhong)
                .setParameter("tt1", TrangThaiPhieuDat.DA_NHAN)
                .setParameter("tt2", TrangThaiPhieuDat.CHO_NHAN)
                .setMaxResults(1)
                .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTinhTrang(String maPhieu, String tinhTrangMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null) {
                pdp.setTinhTrang(TrangThaiPhieuDat.valueOf(tinhTrangMoi));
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
    public boolean updateNgayTraDuKien(String maPhieu, LocalDate ngayTraMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getTinhTrang() == TrangThaiPhieuDat.DA_NHAN) {
                pdp.setNgayTraDuKien(ngayTraMoi);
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
    public boolean updateMaPhongForPhieu(String maPhieu, String maPhongMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getTinhTrang() == TrangThaiPhieuDat.DA_NHAN) {
                pdp.setMaPhong(maPhongMoi);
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
    public Map<PhieuDatPhong, KhachHang> getUpcomingBookingsByCustomer(String cmndOrSdt) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT p, k FROM PhieuDatPhong p JOIN KhachHang k ON p.maKhachHang = k.maKH " +
                         "WHERE (k.soCMND = :val OR k.soDienThoai = :val) AND p.tinhTrang = :tt AND p.ngayNhan >= :today ORDER BY p.ngayNhan ASC";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createQuery(jpql)
                .setParameter("val", cmndOrSdt)
                .setParameter("tt", TrangThaiPhieuDat.CHO_NHAN)
                .setParameter("today", LocalDate.now())
                .getResultList();
            
            Map<PhieuDatPhong, KhachHang> map = new HashMap<>();
            for (Object[] row : results) {
                map.put((PhieuDatPhong) row[0], (KhachHang) row[1]);
            }
            return map;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> getOverdueBookings() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT p, k, r FROM PhieuDatPhong p " +
                          "JOIN KhachHang k ON p.maKhachHang = k.maKH " +
                          "JOIN Phong r ON p.maPhong = r.maPhong " +
                          "WHERE p.tinhTrang = :tt AND p.ngayTraDuKien < :today";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createQuery(jpql)
                .setParameter("tt", TrangThaiPhieuDat.DA_NHAN)
                .setParameter("today", LocalDate.now())
                .getResultList();
            return results;
        } finally {
            em.close();
        }
    @Override
    public List<String> getActiveRoomsByCustomerOfRoom(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            // 1. Tìm MaKH đang ở phòng này
            String sqlKH = "SELECT MaKhachHang FROM PhieuDatPhong WHERE MaPhong = ?1 AND TinhTrang = 'DA_NHAN'";
            List<?> listKH = em.createNativeQuery(sqlKH).setParameter(1, maPhong).getResultList();
            if (listKH.isEmpty()) return java.util.Collections.emptyList();
            String maKH = (String) listKH.get(0);

            // 2. Tìm tất cả các phòng khác của MaKH này đang ở
            String sqlRooms = "SELECT MaPhong FROM PhieuDatPhong WHERE MaKhachHang = ?1 AND TinhTrang = 'DA_NHAN'";
            @SuppressWarnings("unchecked")
            List<String> rooms = em.createNativeQuery(sqlRooms).setParameter(1, maKH).getResultList();
            return rooms;
        } finally { em.close(); }
    }
}


