package DAO;

import Entity.KhachHang;
import Entity.PhieuDatPhong;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IPhieuDatPhongDAO extends Remote {
    boolean addPhieuDatPhong(PhieuDatPhong pdp, String strKhachDiCung, String maTrangThaiPhong) throws RemoteException;
    List<String> getDanhSachKhachDiCung(String maPhieu) throws RemoteException;
    PhieuDatPhong getActivePhieuDatPhongByMaPhong(String maPhong) throws RemoteException;
    boolean updateTinhTrang(String maPhieu, String tinhTrangMoi) throws RemoteException;
    boolean updateNgayTraDuKien(String maPhieu, LocalDate ngayTraMoi) throws RemoteException;
    boolean updateMaPhongForPhieu(String maPhieu, String maPhongMoi) throws RemoteException;
    Map<PhieuDatPhong, KhachHang> getUpcomingBookingsByCustomer(String cmndOrSdt) throws RemoteException;
    List<Object[]> getOverdueBookings() throws RemoteException;
    List<String> getActiveRoomsByCustomerOfRoom(String maPhong) throws RemoteException;
}

