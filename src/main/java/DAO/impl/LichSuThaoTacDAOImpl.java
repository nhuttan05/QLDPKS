package DAO.impl;

import DAO.ILichSuThaoTacDAO;
import Entity.LichSuThaoTac;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class LichSuThaoTacDAOImpl extends UnicastRemoteObject implements ILichSuThaoTacDAO {
    private static final long serialVersionUID = 1L;

    public LichSuThaoTacDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean log(LichSuThaoTac log) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(log);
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
    public boolean logQuick(String maNV, String hanhDong, String moTa) throws RemoteException {
        return log(new LichSuThaoTac(maNV, hanhDong, moTa));
    }

    @Override
    public List<LichSuThaoTac> getRecentLogs(int limit) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT l FROM LichSuThaoTac l ORDER BY l.thoiGian DESC";
            return em.createQuery(jpql, LichSuThaoTac.class)
                     .setMaxResults(limit)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}
