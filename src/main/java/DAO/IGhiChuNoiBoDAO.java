package DAO;

import Entity.GhiChuNoiBo;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IGhiChuNoiBoDAO extends Remote {
    boolean addNote(GhiChuNoiBo note) throws RemoteException;
    List<GhiChuNoiBo> getRecentNotes(int limit) throws RemoteException;
    boolean deleteNote(long id) throws RemoteException;
}
