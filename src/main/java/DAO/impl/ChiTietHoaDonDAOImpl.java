package DAO.impl;

import DAO.IChiTietHoaDonDAO;
import Entity.ChiTietHoaDon;
import Entity.ChiTietHoaDonId;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

public class ChiTietHoaDonDAOImpl extends UnicastRemoteObject implements IChiTietHoaDonDAO {
    private static final long serialVersionUID = 1L;

    public ChiTietHoaDonDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean addChiTiet(ChiTietHoaDon cthd) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(cthd);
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
    public String findActiveMaHDByMaPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT cthd.MaHD FROM ChiTietHoaDon cthd JOIN HoaDon hd ON cthd.MaHD = hd.MaHD " +
                         "WHERE cthd.MaPhong = ?1 AND hd.TrangThai = 'CHUA_THANH_TOAN' AND cthd.NgayTraPhong IS NULL";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maPhong);
            List<?> results = query.getResultList();
            if (!results.isEmpty()) return (String) results.get(0);
        } catch (Exception e) { e.printStackTrace(); }
        finally {
            em.close();
        }
        return null;
    }

    @Override
    public List<ChiTietHoaDon> getChiTietByMaHD(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD";
            return em.createQuery(jpql, ChiTietHoaDon.class).setParameter("maHD", maHD).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateChiTietOnCheckout(String maHD, String maPhong, BigDecimal thanhTienMoi, LocalDateTime ngayTraMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ChiTietHoaDon cthd = em.find(ChiTietHoaDon.class, new ChiTietHoaDonId(maHD, maPhong));
            if (cthd != null) {
                cthd.setThanhTien(thanhTienMoi);
                cthd.setNgayTraPhong(ngayTraMoi);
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
    public ChiTietHoaDon getChiTietByMaHDAndMaPhong(String maHD, String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(ChiTietHoaDon.class, new ChiTietHoaDonId(maHD, maPhong));
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateMaPhong(String maHD, String maPhongCu, String maPhongMoi, BigDecimal donGiaMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Since we can't easily change part of an ID in JPA without deleting and recreating
            ChiTietHoaDon oldCthd = em.find(ChiTietHoaDon.class, new ChiTietHoaDonId(maHD, maPhongCu));
            if (oldCthd != null) {
                ChiTietHoaDon newCthd = new ChiTietHoaDon();
                newCthd.setMaHD(maHD);
                newCthd.setMaPhong(maPhongMoi);
                newCthd.setDonGiaPhong(donGiaMoi);
                newCthd.setNgayNhanPhong(oldCthd.getNgayNhanPhong());
                newCthd.setNgayTraPhong(oldCthd.getNgayTraPhong());
                newCthd.setThanhTien(oldCthd.getThanhTien());
                
                em.remove(oldCthd);
                em.persist(newCthd);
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
    public List<ChiTietHoaDon> getChiTietHoaDonGanDay(int topN) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.thanhTien > 0 ORDER BY c.ngayNhanPhong DESC";
            return em.createQuery(jpql, ChiTietHoaDon.class).setMaxResults(topN).getResultList();
        } finally {
            em.close();
        }
    }
}
