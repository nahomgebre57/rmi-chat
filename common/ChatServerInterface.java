package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatServerInterface extends Remote {
    boolean registerClient(ChatClientInterface client, String username) throws RemoteException;
    void unregisterClient(String username) throws RemoteException;
    void broadcastMessage(String message, String username) throws RemoteException;
    void sendPrivateMessage(String message, String fromUser, String toUser) throws RemoteException;
    List<String> getOnlineUsers() throws RemoteException;
    boolean isUsernameTaken(String username) throws RemoteException;
}
