package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List; 
public interface ChatClientInterface extends Remote {
    void receiveMessage(String message) throws RemoteException;
    void receivePrivateMessage(String message, String fromUser) throws RemoteException;
    void updateOnlineUsers(List<String> users) throws RemoteException;
    void serverShutdown() throws RemoteException;
    String getUsername() throws RemoteException;
}
