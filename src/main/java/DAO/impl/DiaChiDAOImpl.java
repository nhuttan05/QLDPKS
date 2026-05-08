package DAO.impl;

import DAO.IDiaChiDAO;
import Entity.DiaChi;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;

public class DiaChiDAOImpl extends UnicastRemoteObject implements IDiaChiDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public DiaChiDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    private String generateNewMaDiaChi() throws SQLException {
        String prefix = "DC";
        String sql = "SELECT MAX(CAST(SUBSTRING(MaDiaChi, 3) AS SIGNED)) FROM DiaChi WHERE MaDiaChi LIKE 'DC%'";
        Query query = em.createNativeQuery(sql);
        Object result = query.getSingleResult();
        int nextNumber = 1;
        if (result != null) {
            nextNumber = ((Number) result).intValue() + 1;
        }
        return String.format("%s%03d", prefix, nextNumber);
    }

    @Override
    public String addDiaChi(DiaChi dc) throws RemoteException, SQLException {
        if (dc == null) return null;
        String newMaDC = generateNewMaDiaChi();
        dc.setMaDiaChi(newMaDC);
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(dc);
            tx.commit();
            return newMaDC;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return null;
        }
    }

    @Override
    public DiaChi getDiaChiById(String maDiaChi) throws RemoteException, SQLException {
        return em.find(DiaChi.class, maDiaChi);
    }

    @Override
    public java.util.List<DiaChi> getAllDiaChi() throws RemoteException, SQLException {
        return em.createQuery("SELECT d FROM DiaChi d", DiaChi.class).getResultList();
    }
    
    @Override
    public DiaChi findExistingDiaChi(String soNha, String duong, String quanHuyen, String tinhThanh) throws RemoteException, SQLException {
        try {
            String jpql = "SELECT d FROM DiaChi d WHERE d.soNha = :sn AND d.duong = :duong AND d.quanHuyen = :qh AND d.tinhThanh = :tt";
            return em.createQuery(jpql, DiaChi.class)
                    .setParameter("sn", soNha)
                    .setParameter("duong", duong)
                    .setParameter("qh", quanHuyen)
                    .setParameter("tt", tinhThanh)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
