package DAO;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface IBangGiaDacBietDAO extends Remote {
    boolean themGiaDacBiet(String maLoai, LocalDate ngay, double heSo, String ghiChu) throws RemoteException, SQLException;
    BigDecimal getGiaDacBiet(String maLoai, LocalDate ngay) throws RemoteException;
    List<Object[]> getDanhSachGiaDacBiet() throws RemoteException;
    boolean xoaGiaDacBiet(String maLoai, LocalDate ngay) throws RemoteException, SQLException;
}
