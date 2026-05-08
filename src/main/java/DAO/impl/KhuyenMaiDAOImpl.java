package DAO.impl;

import DAO.IKhuyenMaiDAO;
import Entity.KhuyenMai;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class KhuyenMaiDAOImpl extends UnicastRemoteObject implements IKhuyenMaiDAO {
    private static final long serialVersionUID = 1L;
    public KhuyenMaiDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<KhuyenMai> getAllKhuyenMai() throws RemoteException {
        return getFilteredKhuyenMai("", "Tất cả loại", "Tất cả");
    }

    @Override
    public List<KhuyenMai> getFilteredKhuyenMai(String tuKhoa, String loai, String trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT k FROM KhuyenMai k WHERE 1=1");
            
            if (tuKhoa != null && !tuKhoa.isEmpty()) {
                jpql.append(" AND (k.tenKM LIKE :tuKhoa OR k.maKhuyenMai LIKE :tuKhoa)");
            }
            if (loai != null && !loai.equals("Tất cả loại")) {
                jpql.append(" AND (k.loaiKhuyenMai = :loai OR k.loaiKhuyenMai = 'ALL')");
            }
            
            if (trangThai != null && !trangThai.equals("Tất cả")) {
                jpql.append(" AND k.trangThai = :st");
            }

            Query query = em.createQuery(jpql.toString(), KhuyenMai.class);
            
            if (trangThai != null && !trangThai.equals("Tất cả")) {
                try {
                    query.setParameter("st", enums.TrangThaiKhuyenMai.valueOf(trangThai));
                } catch (Exception e) {}
            }
            if (tuKhoa != null && !tuKhoa.isEmpty()) query.setParameter("tuKhoa", "%" + tuKhoa + "%");
            if (loai != null && !loai.equals("Tất cả loại")) {
                 String dbLoai = loai.equals("Phòng") ? "PHONG" : "DICHVU";
                 query.setParameter("loai", dbLoai);
            }
            
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public String generateSmartMaKM() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
            String prefix = "KM" + today;
            String sql = "SELECT MAX(MaKhuyenMai) FROM KhuyenMai WHERE MaKhuyenMai LIKE ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, prefix + "%");
            String maxID = (String) query.getSingleResult();
            int nextSequence = 1;
            if (maxID != null && maxID.length() >= 11) {
                try { nextSequence = Integer.parseInt(maxID.substring(8)) + 1; }
                catch(Exception e) { nextSequence = 1; }
            }
            return String.format("%s%03d", prefix, nextSequence);
        } finally { em.close(); }
    }

    @Override
    public boolean addKhuyenMai(KhuyenMai km) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(km);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean updateKhuyenMai(KhuyenMai km) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(km);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean anKhuyenMai(String maKhuyenMai) throws RemoteException {
        // Simplified: just update status
        return updateTrangThai(maKhuyenMai, "DA_AN");
    }

    @Override
    public KhuyenMai getKhuyenMaiById(String maKM) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try { return em.find(KhuyenMai.class, maKM); }
        finally { em.close(); }
    }

    @Override
    public boolean updateTrangThai(String maKM, String trangThaiMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            KhuyenMai km = em.find(KhuyenMai.class, maKM);
            if (km != null) {
                try {
                    km.setTrangThai(enums.TrangThaiKhuyenMai.valueOf(trangThaiMoi));
                } catch (Exception e) {}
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
}
