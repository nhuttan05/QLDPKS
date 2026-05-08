package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;
import java.util.List;

public interface IThongKeDAO extends Remote {
    int getSoPhongDangSuDung() throws RemoteException;
    int getTongSoPhong() throws RemoteException;
    double getDoanhThuHomNay() throws RemoteException;
    int getSoLuongCheckIn() throws RemoteException;
    int getSoLuongCheckOut() throws RemoteException;
    
    double getTongDoanhThuTheoNgay(int y, int m, int d) throws RemoteException;
    double getTongDoanhThuTheoThang(int y, int m) throws RemoteException;
    double getTongDoanhThuTheoNam(int y) throws RemoteException;
    
    double[] getDoanhThuThuanTungThang(int year) throws RemoteException;
    Map<String, Integer> getTyLeLoaiPhongTheoThang(int y, int m) throws RemoteException;
    Map<String, Double> getDoanhThu7NgayGanNhat() throws RemoteException;
    
    List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException;
}
