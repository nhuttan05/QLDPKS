package DAO;

import Entity.KhachHang;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;

public interface IKhachHangDAO extends Remote {
    List<String> getDanhSachCMNDGoiY(String prefix) throws RemoteException, SQLException;
    List<KhachHang> getAllKhachHang() throws RemoteException, SQLException;
    String generateSmartMaKH() throws RemoteException, SQLException;
    boolean addKhachHang(KhachHang kh) throws RemoteException, SQLException;
    boolean updateKhachHang(KhachHang kh) throws RemoteException, SQLException;
    boolean deleteKhachHang(String maKH) throws RemoteException, SQLException;
    KhachHang getKhachHang(String maKH) throws RemoteException, SQLException;
    KhachHang getBySoCMND(String soCMND) throws RemoteException, SQLException;
}
