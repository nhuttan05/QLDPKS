package DAO.impl;

import DAO.IChiTietDichVuDAO;
import Entity.ChiTietDichVu;
import Entity.ChiTietDichVuId;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

public class ChiTietDichVuDAOImpl extends UnicastRemoteObject implements IChiTietDichVuDAO {
    private static final long serialVersionUID = 1L;

    public ChiTietDichVuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean add(ChiTietDichVu ctdv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(ctdv);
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
    public List<ChiTietDichVu> getChiTietByMaHD(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietDichVu c WHERE c.maHD = :maHD";
            return em.createQuery(jpql, ChiTietDichVu.class).setParameter("maHD", maHD).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public BigDecimal calculateTotal(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT SUM(c.soLuong * c.donGia) FROM ChiTietDichVu c WHERE c.maHD = :maHD";
            Object res = em.createQuery(jpql).setParameter("maHD", maHD).getSingleResult();
            return res != null ? (BigDecimal) res : BigDecimal.ZERO;
        } finally {
            em.close();
        }
    }

    @Override
    public ChiTietDichVu getByMaHDAndMaDV(String maHD, String maDV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(ChiTietDichVu.class, new ChiTietDichVuId(maHD, maDV));
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateSoLuong(String maHD, String maDV, int newSoLuong, LocalDateTime thoiGian) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ChiTietDichVu ctdv = em.find(ChiTietDichVu.class, new ChiTietDichVuId(maHD, maDV));
            if (ctdv != null) {
                ctdv.setSoLuong(newSoLuong);
                ctdv.setThoiGianSuDung(thoiGian);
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
    public boolean addOrStackService(String maHD, String maDV, int soLuongThem, BigDecimal donGia) throws RemoteException {
        ChiTietDichVu existing = getByMaHDAndMaDV(maHD, maDV);
        if (existing != null) {
            return updateSoLuong(maHD, maDV, existing.getSoLuong() + soLuongThem, LocalDateTime.now());
        } else {
            ChiTietDichVu ctdv = new ChiTietDichVu();
            ctdv.setMaHD(maHD);
            ctdv.setMaDV(maDV);
            ctdv.setSoLuong(soLuongThem);
            ctdv.setDonGia(donGia);
            ctdv.setThoiGianSuDung(LocalDateTime.now());
            return add(ctdv);
        }
    }
}
