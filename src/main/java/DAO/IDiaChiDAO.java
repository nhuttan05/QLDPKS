package DAO;

import Entity.DiaChi;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;

import java.util.List;

public interface IDiaChiDAO extends Remote {
    String addDiaChi(DiaChi dc) throws RemoteException, SQLException;
    DiaChi getDiaChiById(String maDiaChi) throws RemoteException, SQLException;
    List<DiaChi> getAllDiaChi() throws RemoteException, SQLException;
    DiaChi findExistingDiaChi(String soNha, String duong, String quanHuyen, String tinhThanh) throws RemoteException, SQLException;
}
