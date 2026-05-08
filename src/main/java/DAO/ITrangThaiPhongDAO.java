package DAO;

import Entity.TrangThaiPhong;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;

public interface ITrangThaiPhongDAO extends Remote {
    List<TrangThaiPhong> getAllTrangThaiPhong() throws RemoteException;
    boolean resetAllPhongTrangThai() throws RemoteException;
    TrangThaiPhong getTrangThaiPhongById(String maTrangThai) throws RemoteException;
    boolean addTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException;
    boolean updateTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException;
    boolean deleteTrangThaiPhong(String maTrangThai) throws RemoteException, SQLException;
}
