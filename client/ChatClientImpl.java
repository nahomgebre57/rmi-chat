package client;

import common.ChatClientInterface;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ChatClientImpl extends UnicastRemoteObject implements ChatClientInterface {
    private String username;
    private ChatClient gui;

    public ChatClientImpl(String username, ChatClient gui) throws RemoteException {
        super();
        this.username = username;
        this.gui = gui;
    }

    @Override
    public void receiveMessage(String message) throws RemoteException {
        if (gui != null) {
            gui.displayMessage(message);
        }
    }

    @Override
    public void receivePrivateMessage(String message, String fromUser) throws RemoteException {
        if (gui != null) {
            gui.displayPrivateMessage(message, fromUser);
        }
    }

    @Override
    public void updateOnlineUsers(List<String> users) throws RemoteException {
        if (gui != null) {
            gui.updateUsersList(users);
        }
    }

    @Override
    public void serverShutdown() throws RemoteException {
        if (gui != null) {
            gui.serverShutdown();
        }
    }

    @Override
    public String getUsername() throws RemoteException {
        return username;
    }
}
