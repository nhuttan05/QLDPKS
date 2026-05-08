package DAO.impl;

import DAO.IThongKeDAO;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThongKeDAOImpl extends UnicastRemoteObject implements IThongKeDAO {
    private static final long serialVersionUID = 1L;

    public ThongKeDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public int getSoPhongDangSuDung() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT COUNT(*) FROM Phong WHERE MaTrangThai = 'DSD'";
            return ((Number) em.createNativeQuery(sql).getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    @Override
    public int getTongSoPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT COUNT(*) FROM Phong";
            return ((Number) em.createNativeQuery(sql).getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    @Override
    public double getDoanhThuHomNay() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE DATE(NgayLap) = CURDATE() AND TrangThai = 'DA_THANH_TOAN'";
            Object res = em.createNativeQuery(sql).getSingleResult();
            return res != null ? ((Number) res).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public int getSoLuongCheckIn() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT COUNT(*) FROM PhieuDatPhong WHERE NgayNhan = CURDATE()";
            return ((Number) em.createNativeQuery(sql).getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    @Override
    public int getSoLuongCheckOut() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT COUNT(DISTINCT MaKH) FROM HoaDon WHERE DATE(NgayLap) = CURDATE()";
            return ((Number) em.createNativeQuery(sql).getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    @Override
    public double getTongDoanhThuTheoNgay(int y, int m, int d) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT SUM(TienPhong + TienDichVu) FROM HoaDon WHERE YEAR(NgayLap) = ?1 AND MONTH(NgayLap) = ?2 AND DAY(NgayLap) = ?3 AND TrangThai = 'DA_THANH_TOAN'";
            Object res = em.createNativeQuery(sql).setParameter(1, y).setParameter(2, m).setParameter(3, d).getSingleResult();
            return res != null ? ((Number) res).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public double getTongDoanhThuTheoThang(int y, int m) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT SUM(TienPhong + TienDichVu) FROM HoaDon WHERE YEAR(NgayLap) = ?1 AND MONTH(NgayLap) = ?2 AND TrangThai = 'DA_THANH_TOAN'";
            Object res = em.createNativeQuery(sql).setParameter(1, y).setParameter(2, m).getSingleResult();
            return res != null ? ((Number) res).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public double getTongDoanhThuTheoNam(int y) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT SUM(TienPhong + TienDichVu) FROM HoaDon WHERE YEAR(NgayLap) = ?1 AND TrangThai = 'DA_THANH_TOAN'";
            Object res = em.createNativeQuery(sql).setParameter(1, y).getSingleResult();
            return res != null ? ((Number) res).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public double[] getDoanhThuThuanTungThang(int year) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            double[] data = new double[12];
            String sql = "SELECT MONTH(NgayLap) as Thang, SUM(TongTien) as DoanhThu FROM HoaDon WHERE YEAR(NgayLap) = ?1 AND TrangThai = 'DA_THANH_TOAN' GROUP BY MONTH(NgayLap)";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).setParameter(1, year).getResultList();
            for (Object[] row : results) {
                int thang = ((Number) row[0]).intValue();
                if (thang >= 1 && thang <= 12) data[thang - 1] = ((Number) row[1]).doubleValue();
            }
            return data;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Integer> getTyLeLoaiPhongTheoThang(int y, int m) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            Map<String, Integer> map = new HashMap<>();
            String sql = "SELECT lp.TenLoai, COUNT(*) as SoLuong FROM ChiTietHoaDon cthd " +
                         "JOIN HoaDon hd ON cthd.MaHD = hd.MaHD JOIN Phong p ON cthd.MaPhong = p.MaPhong " +
                         "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                         "WHERE hd.TrangThai = 'DA_THANH_TOAN' AND YEAR(hd.NgayLap) = ?1 AND MONTH(hd.NgayLap) = ?2 GROUP BY lp.TenLoai";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).setParameter(1, y).setParameter(2, m).getResultList();
            for (Object[] row : results) {
                map.put((String) row[0], ((Number) row[1]).intValue());
            }
            return map;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Double> getDoanhThu7NgayGanNhat() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            Map<String, Double> data = new LinkedHashMap<>();
            String sql = "SELECT DATE(NgayLap) as Ngay, SUM(TongTien) as Tong FROM HoaDon " +
                         "WHERE TrangThai = 'DA_THANH_TOAN' AND NgayLap >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                         "GROUP BY DATE(NgayLap)";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).getResultList();
            for (Object[] row : results) {
                data.put(row[0].toString(), ((Number) row[1]).doubleValue());
            }
            return data;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT dv.TenDV, SUM(ct.SoLuong) as TongSoLuong FROM ChiTietDichVu ct " +
                         "JOIN DichVu dv ON ct.MaDV = dv.MaDV GROUP BY dv.MaDV, dv.TenDV ORDER BY TongSoLuong DESC";
            @SuppressWarnings("unchecked")
            List<Object[]> results = em.createNativeQuery(sql).setMaxResults(limit).getResultList();
            return results;
        } finally {
            em.close();
        }
    }
}
