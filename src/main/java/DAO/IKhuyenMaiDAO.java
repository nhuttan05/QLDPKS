package DAO;

import Entity.KhuyenMai;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;

public interface IKhuyenMaiDAO extends Remote {
    List<KhuyenMai> getAllKhuyenMai() throws RemoteException;
    List<KhuyenMai> getFilteredKhuyenMai(String tuKhoa, String loai, String trangThai) throws RemoteException;
    String generateSmartMaKM() throws RemoteException, SQLException;
    boolean addKhuyenMai(KhuyenMai km) throws RemoteException;
    boolean updateKhuyenMai(KhuyenMai km) throws RemoteException;
    boolean anKhuyenMai(String maKhuyenMai) throws RemoteException;
    KhuyenMai getKhuyenMaiById(String maKM) throws RemoteException, SQLException;
    boolean updateTrangThai(String maKM, String trangThaiMoi) throws RemoteException;
}
