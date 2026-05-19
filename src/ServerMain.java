import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ServerMain {
    private static final int PORT = 12345;
    private static final ConcurrentHashMap<Integer, ClientHandler> onlineUsers = new ConcurrentHashMap<>();
    private static DatabaseManager dbManager = new DatabaseManager();
    
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   CHAT SERVER STARTING ON PORT " + PORT);
        System.out.println("=========================================");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            ExecutorService threadPool = Executors.newCachedThreadPool();
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("📱 New client connected!");
                ClientHandler clientHandler = new ClientHandler(clientSocket, dbManager, onlineUsers);
                threadPool.execute(clientHandler);
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}