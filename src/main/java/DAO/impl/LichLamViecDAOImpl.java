package DAO.impl;

import DAO.ILichLamViecDAO;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LichLamViecDAOImpl extends UnicastRemoteObject implements ILichLamViecDAO {
    private static final long serialVersionUID = 1L;
    private EntityManager em;

    public LichLamViecDAOImpl() throws RemoteException {
        super();
        this.em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Object[]> getLichLamViecTuan(LocalDate startOfWeek) throws RemoteException {
        List<Object[]> rows = new ArrayList<>();
        try {
            String sqlNV = "SELECT MaNV, HoTen FROM NhanVien WHERE TrangThai = 'DANG_LAM_VIEC'";
            Query qNV = em.createNativeQuery(sqlNV);
            @SuppressWarnings("unchecked")
            List<Object[]> emps = qNV.getResultList();

            for (Object[] emp : emps) {
                String maNV = (String) emp[0];
                String hoTen = (String) emp[1];
                Object[] row = new Object[9];
                row[0] = maNV;
                row[1] = hoTen;
                for (int i = 2; i < 9; i++) row[i] = "-";

                String sqlLich = "SELECT NgayLam, CaLam FROM LichLamViec WHERE MaNV = ?1 AND NgayLam BETWEEN ?2 AND ?3";
                Query qLich = em.createNativeQuery(sqlLich);
                qLich.setParameter(1, maNV);
                qLich.setParameter(2, java.sql.Date.valueOf(startOfWeek));
                qLich.setParameter(3, java.sql.Date.valueOf(startOfWeek.plusDays(6)));
                
                @SuppressWarnings("unchecked")
                List<Object[]> litchResults = qLich.getResultList();
                for (Object[] lr : litchResults) {
                    LocalDate d = ((java.sql.Date) lr[0]).toLocalDate();
                    int dayIndex = d.getDayOfWeek().getValue() + 1; // Mon=1 -> 2, Sun=7 -> 8
                    if (dayIndex >= 2 && dayIndex <= 8) {
                        row[dayIndex] = "Ca " + lr[1];
                    }
                }
                rows.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    @Override
    public boolean saveLichLamViec(List<Object[]> data, LocalDate startOfWeek) throws RemoteException {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (Object[] row : data) {
                String maNV = (String) row[0];
                for (int c = 2; c < 9; c++) {
                    String val = (String) row[c];
                    LocalDate date = startOfWeek.plusDays(c - 2);
                    int ca = (val != null && val.startsWith("Ca ")) ? Integer.parseInt(val.substring(3)) : 0;

                    if (ca > 0) {
                        // Using native query for MERGE (SQL Server specific)
                        String sql = "INSERT INTO LichLamViec (MaNV, NgayLam, CaLam) VALUES (?1, ?2, ?3) " +
                                     "ON DUPLICATE KEY UPDATE CaLam = ?4";
                        Query q = em.createNativeQuery(sql);
                        q.setParameter(1, maNV);
                        q.setParameter(2, java.sql.Date.valueOf(date));
                        q.setParameter(3, ca);
                        q.setParameter(4, ca);
                        q.executeUpdate();
                    } else {
                        String delSql = "DELETE FROM LichLamViec WHERE MaNV = ?1 AND NgayLam = ?2";
                        Query q = em.createNativeQuery(delSql);
                        q.setParameter(1, maNV);
                        q.setParameter(2, java.sql.Date.valueOf(date));
                        q.executeUpdate();
                    }
                }
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }
}
