package DAO.impl;

import DAO.IKhachHangDAO;
import Entity.KhachHang;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class KhachHangDAOImpl extends UnicastRemoteObject implements IKhachHangDAO {
    private static final long serialVersionUID = 1L;

    public KhachHangDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<String> getDanhSachCMNDGoiY(String prefix) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<String> query = em.createQuery("SELECT DISTINCT k.soCCCD FROM KhachHang k WHERE k.soCCCD LIKE :prefix", String.class);
            query.setParameter("prefix", prefix + "%");
            query.setMaxResults(10);
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public List<KhachHang> getAllKhachHang() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("FROM KhachHang", KhachHang.class).getResultList();
        } finally { em.close(); }
    }

    @Override
    public String generateSmartMaKH() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            String prefix = "KH" + today;
            
            TypedQuery<String> query = em.createQuery("SELECT MAX(k.maKH) FROM KhachHang k WHERE k.maKH LIKE :prefix", String.class);
            query.setParameter("prefix", prefix + "%");
            String maxID = query.getSingleResult();
            
            int nextSequence = 1;
            if (maxID != null && maxID.length() >= 11) {
                String suffix = maxID.substring(8);
                try {
                    nextSequence = Integer.parseInt(suffix) + 1;
                } catch (NumberFormatException e) {
                    nextSequence = 1;
                }
            }
            return String.format("%s%03d", prefix, nextSequence);
        } finally { em.close(); }
    }

    @Override
    public boolean addKhachHang(KhachHang kh) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (kh.getMaKH() == null || kh.getMaKH().isEmpty()) {
                kh.setMaKH(generateSmartMaKH());
            }
            em.persist(kh);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean updateKhachHang(KhachHang kh) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(kh);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean deleteKhachHang(String maKH) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            KhachHang kh = em.find(KhachHang.class, maKH);
            if (kh != null) {
                em.remove(kh);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public KhachHang getKhachHang(String maKH) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(KhachHang.class, maKH);
        } finally { em.close(); }
    }

    @Override
    public KhachHang getBySoCMND(String soCMND) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<KhachHang> query = em.createQuery("FROM KhachHang k WHERE k.soCCCD = :soCMND", KhachHang.class);
            query.setParameter("soCMND", soCMND);
            List<KhachHang> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally { em.close(); }
    }
}
