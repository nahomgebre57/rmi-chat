package client;

import common.ChatServerInterface;
import common.ChatClientInterface;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class ChatClient extends JFrame {
    private ChatServerInterface server;
    private ChatClientInterface client;
    private String username;
    
    // GUI Components
    private JTextArea chatArea;
    private JTextField messageField;
    private JList<String> usersList;
    private DefaultListModel<String> usersModel;
    private JButton sendButton, privateMessageButton;
    
    public ChatClient(String serverIP, int port, String serviceName) {
        initializeGUI();
        connectToServer(serverIP, port, serviceName);
    }
    
    private void initializeGUI() {
        setTitle("RMI Chat Client - Connecting...");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane chatScroll = new JScrollPane(chatArea);
        mainPanel.add(chatScroll, BorderLayout.CENTER);
        
        // Users panel
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setPreferredSize(new Dimension(200, 0));
        usersPanel.setBorder(BorderFactory.createTitledBorder("Online Users"));
        
        usersModel = new DefaultListModel<>();
        usersList = new JList<>(usersModel);
        JScrollPane usersScroll = new JScrollPane(usersList);
        usersPanel.add(usersScroll, BorderLayout.CENTER);
        
        privateMessageButton = new JButton("Private Message");
        privateMessageButton.addActionListener(e -> sendPrivateMessage());
        usersPanel.add(privateMessageButton, BorderLayout.SOUTH);
        
        mainPanel.add(usersPanel, BorderLayout.EAST);
        
        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        messageField = new JTextField();
        messageField.addActionListener(e -> sendMessage());
        
        sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        mainPanel.add(inputPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private void connectToServer(String serverIP, int port, String serviceName) {
        try {
            // Get username
            username = JOptionPane.showInputDialog(this, "Enter your username:", "Login", JOptionPane.PLAIN_MESSAGE);
            if (username == null || username.trim().isEmpty()) {
                System.exit(0);
            }
            
            // Connect to registry
            Registry registry = LocateRegistry.getRegistry(serverIP, port);
            server = (ChatServerInterface) registry.lookup(serviceName);
            
            // Create client object
            client = new ChatClientImpl(username, this);
            
            // Register with server
            if (server.registerClient(client, username)) {
                setTitle("RMI Chat Client - " + username + " @ " + serverIP);
                displayMessage("=== Connected to chat server ===");
                
                // Get initial user list
                updateUsersList(server.getOnlineUsers());
                
            } else {
                JOptionPane.showMessageDialog(this, "Username already taken!", "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to connect: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            try {
                server.broadcastMessage(message, username);
                messageField.setText("");
            } catch (Exception e) {
                displayMessage("*** Error sending message: " + e.getMessage());
            }
        }
    }
    
    private void sendPrivateMessage() {
        String selectedUser = usersList.getSelectedValue();
        if (selectedUser != null && !selectedUser.equals(username)) {
            String message = JOptionPane.showInputDialog(this, "Private message to " + selectedUser + ":", "Private Message", JOptionPane.PLAIN_MESSAGE);
            if (message != null && !message.trim().isEmpty()) {
                try {
                    server.sendPrivateMessage(message, username, selectedUser);
                } catch (Exception e) {
                    displayMessage("*** Error sending private message: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user from the list", "No User Selected", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    public void displayMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    public void displayPrivateMessage(String message, String fromUser) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append("[" + fromUser + " PRIVATE]: " + message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    public void updateUsersList(List<String> users) {
        SwingUtilities.invokeLater(() -> {
            usersModel.clear();
            for (String user : users) {
                usersModel.addElement(user);
            }
        });
    }
    
    public void serverShutdown() {
        SwingUtilities.invokeLater(() -> {
            displayMessage("*** Server has been shut down. Disconnecting...");
            JOptionPane.showMessageDialog(this, "Server has been shut down", "Disconnected", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        });
    }
    
    public static void main(String[] args) {
        if (args.length < 1) {
            JOptionPane.showMessageDialog(null, "Usage: java client.ChatClient <server-ip>", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        String serverIP = args[0];
        int port = 1099;
        String serviceName = "ChatServer";
        
        SwingUtilities.invokeLater(() -> new ChatClient(serverIP, port, serviceName));
    }
}
