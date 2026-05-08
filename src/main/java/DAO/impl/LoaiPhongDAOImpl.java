package DAO.impl;

import DAO.ILoaiPhongDAO;
import Entity.LoaiPhong;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class LoaiPhongDAOImpl extends UnicastRemoteObject implements ILoaiPhongDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public LoaiPhongDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<LoaiPhong> getAllLoaiPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT l FROM LoaiPhong l";
            return em.createQuery(jpql, LoaiPhong.class).getResultList();
        } finally { em.close(); }
    }
}
