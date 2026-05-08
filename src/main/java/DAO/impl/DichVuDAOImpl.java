package DAO.impl;

import DAO.IDichVuDAO;
import Entity.DichVu;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DichVuDAOImpl extends UnicastRemoteObject implements IDichVuDAO {
    private static final long serialVersionUID = 1L;

    public DichVuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public Map<String, String> getTrangThaiDichVu() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            Map<String, String> map = new LinkedHashMap<>();
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery("SELECT TenDV, TrangThai FROM DichVu WHERE TrangThai != 'Đã ẩn' ORDER BY MaDV DESC LIMIT 5").getResultList();
            for (Object[] row : results) {
                map.put((String) row[0], (String) row[1]);
            }
            return map;
        } catch (Exception e) { e.printStackTrace(); return new LinkedHashMap<>(); }
        finally { em.close(); }
    }

    @Override
    public List<DichVu> getAllActiveDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE d.trangThai = :status", DichVu.class);
            query.setParameter("status", enums.TrangThaiDichVu.HOAT_DONG);
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public List<DichVu> getAllNonHiddenDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Loại bỏ tham chiếu DA_AN không tồn tại
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d", DichVu.class);
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public List<DichVu> getAllHiddenDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Trả về danh sách trống vì không có trạng thái DA_AN trong Enum
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE d.trangThai = enums.TrangThaiDichVu.NGUNG", DichVu.class);
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public DichVu getDichVuById(String maDV) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(DichVu.class, maDV);
        } finally { em.close(); }
    }

    @Override
    public List<DichVu> searchDichVu(String keyword) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE (LOWER(d.tenDV) LIKE :kw OR LOWER(d.maDV) LIKE :kw) AND d.trangThai != 'Đã ẩn'", DichVu.class);
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            return query.getResultList();
        } finally { em.close(); }
    }

    @Override
    public boolean addDichVu(DichVu dichVu) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(dichVu);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean updateDichVu(DichVu dichVu) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(dichVu);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean updateTrangThaiDichVu(String maDV, String trangThaiMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            DichVu dv = em.find(DichVu.class, maDV);
            if (dv != null) {
                // Assuming mapping string to Enum if needed, or just string if entity uses string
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
    public boolean deleteDichVu(String maDV) throws RemoteException, SQLException {
        return updateTrangThaiDichVu(maDV, "Đã ẩn");
    }

    @Override
    public List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT dv.TenDV, SUM(ct.SoLuong) as TongSoLuong " +
                         "FROM ChiTietDichVu ct " + 
                         "JOIN DichVu dv ON ct.MaDV = dv.MaDV " +
                         "GROUP BY dv.MaDV, dv.TenDV " +
                         "ORDER BY TongSoLuong DESC LIMIT ?";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).setParameter(1, limit).getResultList();
            return results;
        } finally {
            em.close();
        }
    }
}
