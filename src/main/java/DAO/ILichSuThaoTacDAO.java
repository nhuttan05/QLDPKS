package DAO;

import Entity.LichSuThaoTac;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ILichSuThaoTacDAO extends Remote {
    boolean log(LichSuThaoTac log) throws RemoteException;
    boolean logQuick(String maNV, String hanhDong, String moTa) throws RemoteException;
    List<LichSuThaoTac> getRecentLogs(int limit) throws RemoteException;
}
