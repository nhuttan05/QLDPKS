package DAO.impl;

import DAO.IGhiChuNoiBoDAO;
import Entity.GhiChuNoiBo;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class GhiChuNoiBoDAOImpl extends UnicastRemoteObject implements IGhiChuNoiBoDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public GhiChuNoiBoDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public boolean addNote(GhiChuNoiBo note) throws RemoteException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(note);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    @Override
    public List<GhiChuNoiBo> getRecentNotes(int limit) throws RemoteException {
        return em.createQuery("SELECT g FROM GhiChuNoiBo g ORDER BY g.thoiGian DESC", GhiChuNoiBo.class)
                 .setMaxResults(limit)
                 .getResultList();
    }

    @Override
    public boolean deleteNote(long id) throws RemoteException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            GhiChuNoiBo note = em.find(GhiChuNoiBo.class, id);
            if (note != null) {
                em.remove(note);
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
