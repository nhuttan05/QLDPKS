package DAO.impl;

import DAO.IBangGiaDacBietDAO;
import Entity.BangGiaDacBiet;
import Entity.BangGiaDacBietId;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BangGiaDacBietDAOImpl extends UnicastRemoteObject implements IBangGiaDacBietDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public BangGiaDacBietDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public boolean themGiaDacBiet(String maLoai, LocalDate ngay, double heSo, String ghiChu) throws RemoteException, SQLException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            BangGiaDacBiet bg = em.find(BangGiaDacBiet.class, new BangGiaDacBietId(maLoai, ngay));
            if (bg == null) {
                bg = new BangGiaDacBiet();
                bg.setMaLoaiPhong(maLoai);
                bg.setNgayApDung(ngay);
                bg.setHeSoGia(heSo);
                bg.setGhiChu(ghiChu);
                em.persist(bg);
            } else {
                bg.setHeSoGia(heSo);
                bg.setGhiChu(ghiChu);
                em.merge(bg);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    @Override
    public BigDecimal getGiaDacBiet(String maLoai, LocalDate ngay) throws RemoteException {
        // Native query to match legacy SQL logic
        String sql = "SELECT p.GiaTienMotDem * IFNULL(bg.HeSoGia, 1.0) AS GiaThuc " +
                     "FROM Phong p LEFT JOIN BangGiaDacBiet bg ON p.MaLoaiPhong = bg.MaLoaiPhong AND bg.NgayApDung = ?1 WHERE p.MaLoaiPhong = ?2";
        Query query = em.createNativeQuery(sql);
        query.setParameter(1, java.sql.Date.valueOf(ngay));
        query.setParameter(2, maLoai);
        List<?> results = query.getResultList();
        if (!results.isEmpty()) {
            return (BigDecimal) results.get(0);
        }
        return null;
    }

    @Override
    public List<Object[]> getDanhSachGiaDacBiet() throws RemoteException {
        String sql = "SELECT b.MaLoaiPhong, l.TenLoai, b.NgayApDung, b.HeSoGia, b.GhiChu " +
                     "FROM BangGiaDacBiet b JOIN LoaiPhong l ON b.MaLoaiPhong = l.MaLoaiPhong ORDER BY b.NgayApDung DESC";
        return em.createNativeQuery(sql).getResultList();
    }

    @Override
    public boolean xoaGiaDacBiet(String maLoai, LocalDate ngay) throws RemoteException, SQLException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            BangGiaDacBiet bg = em.find(BangGiaDacBiet.class, new BangGiaDacBietId(maLoai, ngay));
            if (bg != null) {
                em.remove(bg);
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
