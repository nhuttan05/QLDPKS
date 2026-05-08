package DAO.impl;

import Util.PasswordUtil;


import DAO.INhanVienDAO;
import Entity.NhanVien;
import enums.TrangThaiNhanVien;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAOImpl extends UnicastRemoteObject implements INhanVienDAO {
    private static final long serialVersionUID = 1L;
    public NhanVienDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public NhanVien kiemTraDangNhap(String maNV, String plainPassword) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null && nv.getMatKhau() != null && PasswordUtil.checkPassword(plainPassword, nv.getMatKhau())) {
                EntityTransaction tx = em.getTransaction();
                try {
                    tx.begin();
                    em.persist(new Entity.LichSuThaoTac(maNV, "Đăng nhập", "Nhân viên " + maNV + " đăng nhập thành công."));
                    tx.commit();
                } catch (Exception e) {
                    if (tx.isActive()) tx.rollback();
                }
                return nv;
            }
        } catch (Exception e) { e.printStackTrace(); }
        finally { em.close(); }
        return null;
    }

    @Override
    public List<String[]> getNhanVienCaLam() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT n.hoTen, n.maLoaiNhanVien, n.trangThai FROM NhanVien n WHERE n.maLoaiNhanVien IN ('QL', 'LT')";
            List<Object[]> results = em.createQuery(jpql).getResultList();
            List<String[]> list = new ArrayList<>();
            for (Object[] row : results) {
                String hoTen = (String) row[0];
                String maLoai = (String) row[1];
                Object tt = row[2];
                String vaiTro = "QL".equals(maLoai) ? "Quản lý" : ("LT".equals(maLoai) ? "Lễ tân" : "Khác");
                list.add(new String[]{hoTen + " (" + vaiTro + ")", tt != null ? tt.toString() : ""});
            }
            return list;
        } finally { em.close(); }
    }

    @Override
    public NhanVien getByMaNV(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try { return em.find(NhanVien.class, maNV); }
        finally { em.close(); }
    }

    @Override
    public NhanVien getByCMND(String soCMND) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT n FROM NhanVien n WHERE n.soCCCD = :soCMND";
            return em.createQuery(jpql, NhanVien.class).setParameter("soCMND", soCMND).getSingleResult();
        } catch (NoResultException e) { return null; }
        finally { em.close(); }
    }

    @Override
    public boolean add(NhanVien nv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (nv.getMatKhau() != null) nv.setMatKhau(PasswordUtil.hashPassword(nv.getMatKhau()));
            em.persist(nv);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean update(NhanVien nv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(nv);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean delete(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                em.remove(nv);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public String generateSmartMaNV(String roleCode, String gioiTinh) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String prefix = "NV";
            String sql = "SELECT MAX(CAST(SUBSTRING(MaNV, 3, LEN(MaNV)-2) AS INT)) FROM NhanVien WHERE MaNV LIKE 'NV%'";
            Query query = em.createNativeQuery(sql);
            Object result = query.getSingleResult();
            int nextNumber = 1;
            if (result != null) {
                nextNumber = ((Number) result).intValue() + 1;
            }
            return String.format("%s%03d", prefix, nextNumber);
        } finally { em.close(); }
    }

    @Override
    public boolean updateStatusInDAO(String maNV, String newStatus) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                nv.setTrangThai(TrangThaiNhanVien.valueOf(newStatus));
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    @Override
    public boolean promoteAndChangeID(String oldID, String newRole, String gender) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, oldID);
            if (nv != null) {
                String newID = generateStructID(newRole, gender, java.time.Year.now().getValue(), em);
                String sql = "UPDATE NhanVien SET MaNV = ?1, MaLoaiNhanVien = ?2 WHERE MaNV = ?3";
                Query q = em.createNativeQuery(sql);
                q.setParameter(1, newID);
                q.setParameter(2, newRole);
                q.setParameter(3, oldID);
                int count = q.executeUpdate();
                tx.commit();
                em.clear();
                return count > 0;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }

    private String generateStructID(String role, String gender, int year, EntityManager em) {
        String roleCode = "R";
        if ("QTV".equals(role)) roleCode = "A";
        else if ("QL".equals(role)) roleCode = "M";
        String genderCode = "Nam".equalsIgnoreCase(gender) ? "M" : "F";
        String yearCode = String.valueOf(year).substring(2);
        String prefix = "NV" + roleCode + genderCode + yearCode;
        String sql = "SELECT MAX(MaNV) FROM NhanVien WHERE MaNV LIKE ?1";
        Query query = em.createNativeQuery(sql);
        query.setParameter(1, prefix + "%");
        Object result = query.getSingleResult();
        int nextSeq = 1;
        if (result != null) {
            String maxId = (String) result;
            if (maxId.length() >= prefix.length() + 3) {
                try {
                    String seqStr = maxId.substring(maxId.length() - 3);
                    nextSeq = Integer.parseInt(seqStr) + 1;
                } catch (Exception e) {}
            }
        }
        return String.format("%s%03d", prefix, nextSeq);
    }

    @Override
    public List<Object[]> getAllNhanVienWithShift() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT nv.MaNV, nv.HoTen, nv.MaLoaiNhanVien, nv.GioiTinh, nv.SoDienThoai, nv.Email, nv.TrangThai, IFNULL(llv.CaLam, 0) " +
                         "FROM NhanVien nv LEFT JOIN LichLamViec llv ON nv.MaNV = llv.MaNV AND llv.NgayLam = CURDATE()";
            Query query = em.createNativeQuery(sql);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally { em.close(); }
    }

    @Override
    public String[] getContractData(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String sql = "SELECT nv.HoTen, nv.NgaySinh, nv.GioiTinh, nv.SoCMND, nv.SoDienThoai, " +
                         "       (SELECT CONCAT(dc.SoNha, ' ', dc.TenDuong, ', ', dc.QuanHuyen, ', ', dc.TinhThanh) FROM DiaChi dc WHERE dc.MaDiaChi = nv.MaDiaChi) AS DiaChi, " +
                         "       hd.LoaiHD, hd.NgayKy, hd.NgayHetHan, hd.LuongCoBan, " +
                         "       (SELECT lnv.TenLoai FROM LoaiNhanVien lnv WHERE lnv.MaLoai = nv.MaLoaiNhanVien) AS TenLoaiNV, hd.MaHD " +
                         "FROM NhanVien nv LEFT JOIN HopDong hd ON nv.MaNV = hd.MaNV " +
                         "WHERE nv.MaNV = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maNV);
            Object[] row = (Object[]) query.getSingleResult();
            String[] data = new String[row.length];
            for (int i = 0; i < row.length; i++) {
                data[i] = row[i] != null ? row[i].toString() : "";
            }
            return data;
        } catch (NoResultException e) { return null; }
        finally { em.close(); }
    }

    @Override
    public NhanVien getByEmail(String email) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT n FROM NhanVien n WHERE n.email = :email";
            return em.createQuery(jpql, NhanVien.class).setParameter("email", email).getSingleResult();
        } catch (NoResultException e) { return null; }
        finally { em.close(); }
    }

    @Override
    public boolean updatePassword(String maNV, String newPassword) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                nv.setMatKhau(PasswordUtil.hashPassword(newPassword));
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally { em.close(); }
    }
}

