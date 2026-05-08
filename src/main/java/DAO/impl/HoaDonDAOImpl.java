package DAO.impl;

import DAO.IHoaDonDAO;
import Entity.HoaDon;
import enums.TrangThaiHoaDon;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HoaDonDAOImpl extends UnicastRemoteObject implements IHoaDonDAO {
    private static final long serialVersionUID = 1L;

    public HoaDonDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public String generateNextMaHD() throws RemoteException {
        LocalDateTime now = LocalDateTime.now();
        return "HD" + now.format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
    }

    @Override
    public boolean addHoaDon(HoaDon hd) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(hd);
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
    public HoaDon getHoaDonById(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(HoaDon.class, maHD);
        } finally {
            em.close();
        }
    }

    @Override
    public String getMaHoaDonHienTaiByPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT hd.MaHD FROM HoaDon hd JOIN ChiTietHoaDon cthd ON hd.MaHD = cthd.MaHD " +
                         "WHERE cthd.MaPhong = ?1 AND hd.TrangThai = 'CHUA_THANH_TOAN' ORDER BY hd.NgayLap DESC";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maPhong);
            List<?> results = query.getResultList();
            if (!results.isEmpty()) return (String) results.get(0);
        } catch (Exception e) { e.printStackTrace(); }
        finally {
            em.close();
        }
        return null;
    }

    @Override
    public boolean updateTrangThaiHoaDon(String maHD, TrangThaiHoaDon trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setTrangThai(trangThai);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTienHoaDon(String maHD, BigDecimal tongTien, BigDecimal tienPhong, BigDecimal tienDichVu, BigDecimal tienGiam, BigDecimal thueVAT) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setTongTien(tongTien);
                hd.setTienPhong(tienPhong);
                hd.setTienDichVu(tienDichVu);
                hd.setTienGiam(tienGiam);
                hd.setThueVAT(thueVAT);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateKhuyenMai(String maHD, String maKM, BigDecimal tienGiam) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setMaKM(maKM);
                hd.setTienGiam(tienGiam);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<HoaDon> getListHoaDonByMaKH(String maKH) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT h FROM HoaDon h WHERE h.maKH = :maKH ORDER BY h.ngayLap DESC";
            return em.createQuery(jpql, HoaDon.class).setParameter("maKH", maKH).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> timKiemHoaDon(String keyword, String status, LocalDate fromDate, LocalDate toDate) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            StringBuilder sql = new StringBuilder("SELECT hd.MaHD, hd.NgayLap, nv.HoTen as TenNV, kh.HoTen as TenKH, hd.TongTien, hd.TrangThai " +
                                                 "FROM HoaDon hd " +
                                                 "LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH " +
                                                 "LEFT JOIN NhanVien nv ON hd.MaNV = nv.MaNV " +
                                                 "WHERE 1=1 ");
            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) sql.append("AND (hd.MaHD LIKE ?").append(index++).append(" OR kh.HoTen LIKE ?").append(index++).append(" OR nv.HoTen LIKE ?").append(index++).append(") ");
            if (status != null && !status.trim().isEmpty() && !status.equals("Tất cả") && !status.equals("Tất cả trạng thái")) sql.append("AND hd.TrangThai = ?").append(index++).append(" ");
            if (fromDate != null) sql.append("AND hd.NgayLap >= ?").append(index++).append(" ");
            if (toDate != null) sql.append("AND hd.NgayLap <= ?").append(index++).append(" ");
            sql.append("ORDER BY hd.NgayLap DESC");
    
            Query query = em.createNativeQuery(sql.toString());
            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                query.setParameter(paramIndex++, "%" + keyword + "%");
                query.setParameter(paramIndex++, "%" + keyword + "%");
                query.setParameter(paramIndex++, "%" + keyword + "%");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("Tất cả") && !status.equals("Tất cả trạng thái")) {
                String tt = "";
                if (status.equalsIgnoreCase("Đã thanh toán")) tt = "DA_THANH_TOAN";
                else if (status.equalsIgnoreCase("Chưa thanh toán")) tt = "CHUA_THANH_TOAN";
                else if (status.equalsIgnoreCase("Đã hủy")) tt = "DA_HUY";
                else tt = status; // Trực tiếp nếu là mã code
                query.setParameter(paramIndex++, tt);
            }
            if (fromDate != null) {
                query.setParameter(paramIndex++, fromDate.atStartOfDay());
            }
            if (toDate != null) {
                query.setParameter(paramIndex++, toDate.atTime(LocalTime.MAX));
            }
    
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<HoaDon> getHoaDonByDate(LocalDate date) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT h FROM HoaDon h WHERE CAST(h.ngayLap as date) = :date";
            return em.createQuery(jpql, HoaDon.class).setParameter("date", date).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean thanhToanHoaDon(String maHD) throws RemoteException {
        return updateTrangThaiHoaDon(maHD, TrangThaiHoaDon.DA_THANH_TOAN);
    }

    @Override
    public boolean thanhToanHoaDon(String maHD, String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
                hd.setMaNV(maNV);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public double getDoanhThuNgay(LocalDate date) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE DATE(NgayLap) = :date AND TrangThai = 'DA_THANH_TOAN'";
            Query query = em.createNativeQuery(sql);
            query.setParameter("date", date);
            Object result = query.getSingleResult();
            return result != null ? ((Number) result).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public java.util.Map<String, Double> getDoanhThu6ThangGanNhat() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            java.util.Map<String, Double> results = new java.util.LinkedHashMap<>();
            LocalDate now = LocalDate.now();
            
            for (int i = 5; i >= 0; i--) {
                LocalDate target = now.minusMonths(i);
                int month = target.getMonthValue();
                int year = target.getYear();
                
                String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE MONTH(NgayLap) = :m AND YEAR(NgayLap) = :y AND TrangThai = 'DA_THANH_TOAN'";
                Query query = em.createNativeQuery(sql);
                query.setParameter("m", month);
                query.setParameter("y", year);
                Object res = query.getSingleResult();
                
                String key = month + "/" + year;
                results.put(key, res != null ? ((Number) res).doubleValue() : 0.0);
            }
            return results;
        } finally {
            em.close();
        }
    }
}
