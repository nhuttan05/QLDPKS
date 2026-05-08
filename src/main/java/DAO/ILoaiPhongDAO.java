package DAO;

import Entity.LoaiPhong;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ILoaiPhongDAO extends Remote {
    List<LoaiPhong> getAllLoaiPhong() throws RemoteException;
}
