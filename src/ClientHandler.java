import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private DatabaseManager dbManager;
    private ConcurrentHashMap<Integer, ClientHandler> onlineUsers;
    private int userId;
    private String username;
    
    public ClientHandler(Socket socket, DatabaseManager dbManager, 
                         ConcurrentHashMap<Integer, ClientHandler> onlineUsers) {
        this.socket = socket;
        this.dbManager = dbManager;
        this.onlineUsers = onlineUsers;
    }
    
    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            
            while (true) {
                Message message = (Message) input.readObject();
                handleMessage(message);
            }
        } catch (EOFException e) {
            System.out.println("📱 Client disconnected: " + username);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (userId > 0) {
                onlineUsers.remove(userId);
            }
            try { socket.close(); } catch (IOException e) {}
        }
    }
    
    private void handleMessage(Message message) throws IOException {
        switch (message.getType()) {
            case LOGIN:
                handleLogin(message);
                break;
            case REGISTER:
                handleRegister(message);
                break;
            case PRIVATE_MESSAGE:
                handlePrivateMessage(message);
                break;
            default:
                System.out.println("Unknown message type");
        }
    }
    
    private void handleLogin(Message message) throws IOException {
        System.out.println("=========================================");
        System.out.println("📝 LOGIN REQUEST: " + message.getUsername());
        
        boolean success = dbManager.authenticateUser(message.getUsername(), message.getPassword());
        
        Message response = new Message(MessageType.LOGIN_RESPONSE);
        response.setSuccess(success);
        
        if (success) {
            this.username = message.getUsername();
            this.userId = dbManager.getUserId(username);
            onlineUsers.put(userId, this);
            response.setUsername(username);
            response.setContent("Welcome " + username + "!");
            System.out.println("✅ LOGIN SUCCESS: " + username);
        } else {
            response.setContent("Invalid username or password");
            System.out.println("❌ LOGIN FAILED: " + message.getUsername());
        }
        System.out.println("=========================================");
        
        output.writeObject(response);
        output.flush();
    }
    
    private void handleRegister(Message message) throws IOException {
        System.out.println("📝 REGISTER REQUEST: " + message.getUsername());
        
        boolean success = dbManager.registerUser(message.getUsername(), message.getPassword(), message.getEmail());
        
        Message response = new Message(MessageType.REGISTER_RESPONSE);
        response.setSuccess(success);
        response.setContent(success ? "Registration successful! Please login." : "Username already exists");
        output.writeObject(response);
        output.flush();
        
        System.out.println(success ? "✅ REGISTER SUCCESS: " + message.getUsername() : "❌ REGISTER FAILED: " + message.getUsername());
    }
    
    private void handlePrivateMessage(Message message) throws IOException {
        System.out.println("💬 Private message from " + username + ": " + message.getContent());
        
        ClientHandler recipient = onlineUsers.get(message.getTargetId());
        if (recipient != null) {
            Message forward = new Message(MessageType.PRIVATE_MESSAGE);
            forward.setSender(username);
            forward.setContent(message.getContent());
            forward.setTimestamp(new Date());
            recipient.output.writeObject(forward);
            recipient.output.flush();
            System.out.println("✅ Message delivered");
        } else {
            System.out.println("❌ Recipient offline");
        }
    }
}