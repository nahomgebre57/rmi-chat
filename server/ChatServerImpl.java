package server;

import common.ChatServerInterface;
import common.ChatClientInterface;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServerImpl extends UnicastRemoteObject implements ChatServerInterface {
    private final ConcurrentHashMap<String, ChatClientInterface> clients;
    private final ConcurrentHashMap<String, Long> lastActivity;
    private static final long TIMEOUT = 300000; // 5 minutes

    public ChatServerImpl() throws RemoteException {
        super();
        this.clients = new ConcurrentHashMap<>();
        this.lastActivity = new ConcurrentHashMap<>();
        startCleanupThread();
    }

    @Override
    public boolean registerClient(ChatClientInterface client, String username) throws RemoteException {
        if (username == null || username.trim().isEmpty()) return false;

        synchronized (clients) {
            if (clients.containsKey(username.toLowerCase()) || isUsernameTaken(username)) return false;

            clients.put(username.toLowerCase(), client);
            lastActivity.put(username.toLowerCase(), System.currentTimeMillis());

            // Broadcast join message
            broadcastMessage(username + " has joined the chat!", "Server");

            // Update online user list for all clients
            updateAllClientsUserList();

            System.out.println("User registered: " + username);
            return true;
        }
    }

    @Override
    public void unregisterClient(String username) throws RemoteException {
        if (username == null) return;

        synchronized (clients) {
            clients.remove(username.toLowerCase());
            lastActivity.remove(username.toLowerCase());
            broadcastMessage(username + " has left the chat!", "Server");

            // Update online user list for all clients
            updateAllClientsUserList();

            System.out.println("User unregistered: " + username);
        }
    }

    @Override
    public void broadcastMessage(String message, String username) throws RemoteException {
        if (message == null || message.trim().isEmpty()) return;

        String formattedMessage = "[" + new Date() + "] " + username + ": " + message;
        System.out.println("Broadcast: " + formattedMessage);

        lastActivity.put(username.toLowerCase(), System.currentTimeMillis());

        List<String> disconnectedUsers = new ArrayList<>();
        clients.forEach((user, client) -> {
            try {
                client.receiveMessage(formattedMessage);
            } catch (RemoteException e) {
                System.err.println("Client " + user + " disconnected: " + e.getMessage());
                disconnectedUsers.add(user);
            }
        });

        disconnectedUsers.forEach(user -> {
            clients.remove(user);
            lastActivity.remove(user);
            updateAllClientsUserList();
        });
    }

    @Override
    public void sendPrivateMessage(String message, String fromUser, String toUser) throws RemoteException {
        if (message == null || fromUser == null || toUser == null) return;

        ChatClientInterface targetClient = clients.get(toUser.toLowerCase());
        if (targetClient != null) {
            String privateMessage = "[" + new Date() + "] PM from " + fromUser + ": " + message;
            try {
                targetClient.receivePrivateMessage(privateMessage, fromUser);

                // Send confirmation to sender
                ChatClientInterface senderClient = clients.get(fromUser.toLowerCase());
                if (senderClient != null) {
                    senderClient.receivePrivateMessage("PM to " + toUser + ": " + message, fromUser);
                }
                System.out.println("Private message from " + fromUser + " to " + toUser);
            } catch (RemoteException e) {
                System.err.println("Failed to send private message to " + toUser);
                unregisterClient(toUser);
            }
        }
    }

    @Override
    public List<String> getOnlineUsers() throws RemoteException {
        return new ArrayList<>(clients.keySet());
    }

    @Override
    public boolean isUsernameTaken(String username) throws RemoteException {
        return clients.containsKey(username.toLowerCase());
    }

    private void startCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60000); // Check every minute
                    cleanupInactiveClients();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }

    private void cleanupInactiveClients() {
        long currentTime = System.currentTimeMillis();
        List<String> inactiveUsers = new ArrayList<>();

        lastActivity.forEach((user, lastActive) -> {
            if (currentTime - lastActive > TIMEOUT) {
                inactiveUsers.add(user);
            }
        });

        inactiveUsers.forEach(user -> {
            System.out.println("Removing inactive user: " + user);
            clients.remove(user);
            lastActivity.remove(user);
            try {
                broadcastMessage(user + " was removed due to inactivity", "Server");
                updateAllClientsUserList();
            } catch (RemoteException e) {
                // Ignore
            }
        });
    }

    private void updateAllClientsUserList() {
        List<String> onlineUsers = new ArrayList<>(clients.keySet());
        clients.forEach((user, client) -> {
            try {
                client.updateOnlineUsers(onlineUsers);
            } catch (RemoteException e) {
                System.err.println("Failed to update user list for " + user + ": " + e.getMessage());
            }
        });
    }
}
