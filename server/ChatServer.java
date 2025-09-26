package server;

import common.ChatServerInterface;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ChatServer {
    private static final String SERVICE_NAME = "ChatServer";
    private static final int RMI_PORT = 1099;

    public static void main(String[] args) {
        try {
            // Get server IP from command line or use localhost
            String serverIP = args.length > 0 ? args[0] : "0.0.0.0";

            // Create RMI registry
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);

            // Create and bind the service
            ChatServerInterface chatServer = new ChatServerImpl();
            registry.rebind(SERVICE_NAME, chatServer);

            System.out.println("=== RMI Chat Server Started ===");
            System.out.println("Server IP: " + java.net.InetAddress.getLocalHost().getHostAddress());
            System.out.println("Service Name: " + SERVICE_NAME);
            System.out.println("Port: " + RMI_PORT);
            System.out.println("Server is ready for connections...");
            System.out.println("Press Ctrl+C to stop the server");

            // Keep server running
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
