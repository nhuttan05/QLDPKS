package DAO.impl;

import DAO.ITrangThaiPhongDAO;
import Entity.TrangThaiPhong;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

public class TrangThaiPhongDAOImpl extends UnicastRemoteObject implements ITrangThaiPhongDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public TrangThaiPhongDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<TrangThaiPhong> getAllTrangThaiPhong() throws RemoteException {
        String jpql = "SELECT t FROM TrangThaiPhong t";
        return em.createQuery(jpql, TrangThaiPhong.class).getResultList();
    }

    @Override
    public boolean resetAllPhongTrangThai() throws RemoteException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = 'TRONG'").executeUpdate();
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    @Override
    public TrangThaiPhong getTrangThaiPhongById(String maTrangThai) throws RemoteException {
        return em.find(TrangThaiPhong.class, maTrangThai);
    }

    @Override
    public boolean addTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(ttp);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean updateTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(ttp);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean deleteTrangThaiPhong(String maTrangThai) throws RemoteException, SQLException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            TrangThaiPhong ttp = em.find(TrangThaiPhong.class, maTrangThai);
            if (ttp != null) {
                em.remove(ttp);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }
}
