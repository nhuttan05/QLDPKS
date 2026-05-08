package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ITraCuuDAO extends Remote {
    List<Object[]> traCuuPhieuDatPhong(String tuKhoa, String trangThai) throws RemoteException;
    List<Object[]> traCuuHoaDon(String tuKhoa, String trangThai) throws RemoteException;
    List<Object[]> traCuuPhong(String tuKhoa, String trangThai) throws RemoteException;
    Object[] loadChiTietPhieuDatPhong(String maPhieu) throws RemoteException;
    Object[] loadChiTietHoaDon(String maHD) throws RemoteException;
    Object[] loadChiTietPhong(String maPhong) throws RemoteException;
    List<Object[]> globalSearch(String keyword) throws RemoteException;

}
