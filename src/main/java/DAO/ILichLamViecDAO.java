package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public interface ILichLamViecDAO extends Remote {
    List<Object[]> getLichLamViecTuan(LocalDate startOfWeek) throws RemoteException;
    boolean saveLichLamViec(List<Object[]> data, LocalDate startOfWeek) throws RemoteException;
}
