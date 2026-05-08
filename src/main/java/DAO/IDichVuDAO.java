package DAO;

import Entity.DichVu;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface IDichVuDAO extends Remote {
    Map<String, String> getTrangThaiDichVu() throws RemoteException;
    List<DichVu> getAllActiveDichVu() throws RemoteException, SQLException;
    List<DichVu> getAllNonHiddenDichVu() throws RemoteException, SQLException;
    List<DichVu> getAllHiddenDichVu() throws RemoteException, SQLException;
    DichVu getDichVuById(String maDV) throws RemoteException, SQLException;
    List<DichVu> searchDichVu(String keyword) throws RemoteException, SQLException;
    boolean addDichVu(DichVu dichVu) throws RemoteException, SQLException;
    boolean updateDichVu(DichVu dichVu) throws RemoteException, SQLException;
    boolean updateTrangThaiDichVu(String maDV, String trangThaiMoi) throws RemoteException;
    boolean deleteDichVu(String maDV) throws RemoteException, SQLException;
    List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException;
}
