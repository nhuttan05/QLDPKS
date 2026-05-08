package DAO;

import Entity.ChiTietHoaDon;
import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

public interface IChiTietHoaDonDAO extends Remote {
    boolean addChiTiet(ChiTietHoaDon cthd) throws RemoteException;
    String findActiveMaHDByMaPhong(String maPhong) throws RemoteException;
    List<ChiTietHoaDon> getChiTietByMaHD(String maHD) throws RemoteException;
    boolean updateChiTietOnCheckout(String maHD, String maPhong, BigDecimal thanhTienMoi, LocalDateTime ngayTraMoi) throws RemoteException;
    ChiTietHoaDon getChiTietByMaHDAndMaPhong(String maHD, String maPhong) throws RemoteException;
    boolean updateMaPhong(String maHD, String maPhongCu, String maPhongMoi, BigDecimal donGiaMoi) throws RemoteException;
    List<ChiTietHoaDon> getChiTietHoaDonGanDay(int topN) throws RemoteException;
}
