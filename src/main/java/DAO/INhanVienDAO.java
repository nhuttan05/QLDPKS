package DAO;

import Entity.NhanVien;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface INhanVienDAO extends Remote {
    NhanVien kiemTraDangNhap(String maNV, String plainPassword) throws RemoteException;
    List<String[]> getNhanVienCaLam() throws RemoteException;
    NhanVien getByMaNV(String maNV) throws RemoteException;
    NhanVien getByCMND(String soCMND) throws RemoteException;
    boolean add(NhanVien nv) throws RemoteException;
    boolean update(NhanVien nv) throws RemoteException;
    boolean delete(String maNV) throws RemoteException;
    String generateSmartMaNV(String roleCode, String gioiTinh) throws RemoteException;
    boolean updateStatusInDAO(String maNV, String newStatus) throws RemoteException;
    boolean promoteAndChangeID(String oldID, String newRole, String gender) throws RemoteException;
    List<Object[]> getAllNhanVienWithShift() throws RemoteException;
    String[] getContractData(String maNV) throws RemoteException;
    NhanVien getByEmail(String email) throws RemoteException;
    boolean updatePassword(String maNV, String newPassword) throws RemoteException;
}

