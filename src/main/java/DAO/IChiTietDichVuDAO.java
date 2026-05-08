package DAO;

import Entity.ChiTietDichVu;
import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

public interface IChiTietDichVuDAO extends Remote {
    boolean add(ChiTietDichVu ctdv) throws RemoteException;
    List<ChiTietDichVu> getChiTietByMaHD(String maHD) throws RemoteException;
    BigDecimal calculateTotal(String maHD) throws RemoteException;
    ChiTietDichVu getByMaHDAndMaDV(String maHD, String maDV) throws RemoteException;
    boolean updateSoLuong(String maHD, String maDV, int newSoLuong, LocalDateTime thoiGian) throws RemoteException;
    boolean addOrStackService(String maHD, String maDV, int soLuongThem, BigDecimal donGia) throws RemoteException;
}
