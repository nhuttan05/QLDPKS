package DAO;

import Entity.HoaDon;
import enums.TrangThaiHoaDon;
import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public interface IHoaDonDAO extends Remote {
    String generateNextMaHD() throws RemoteException;
    boolean addHoaDon(HoaDon hd) throws RemoteException;
    HoaDon getHoaDonById(String maHD) throws RemoteException;
    String getMaHoaDonHienTaiByPhong(String maPhong) throws RemoteException;
    boolean updateTrangThaiHoaDon(String maHD, TrangThaiHoaDon trangThai) throws RemoteException;
    boolean updateTienHoaDon(String maHD, BigDecimal tongTien, BigDecimal tienPhong, BigDecimal tienDichVu, BigDecimal tienGiam, BigDecimal thueVAT) throws RemoteException;
    boolean updateKhuyenMai(String maHD, String maKM, BigDecimal tienGiam) throws RemoteException;
    List<HoaDon> getListHoaDonByMaKH(String maKH) throws RemoteException;
    List<Object[]> timKiemHoaDon(String keyword, String status, LocalDate fromDate, LocalDate toDate) throws RemoteException;
    List<HoaDon> getHoaDonByDate(LocalDate date) throws RemoteException;
    boolean thanhToanHoaDon(String maHD) throws RemoteException;
    boolean thanhToanHoaDon(String maHD, String maNV) throws RemoteException;
    double getDoanhThuNgay(LocalDate date) throws RemoteException;
    java.util.Map<String, Double> getDoanhThu6ThangGanNhat() throws RemoteException;
}
