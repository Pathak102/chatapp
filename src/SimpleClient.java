import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SimpleClient {
    public static void main(String[] args) {
        try {
            System.out.println("🔌 Connecting to chat server...");
            Socket socket = new Socket("localhost", 12345);
            ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream input = new ObjectInputStream(socket.getInputStream());
            Scanner scanner = new Scanner(System.in);
            
            System.out.print("👤 Enter username: ");
            String username = scanner.nextLine();
            System.out.print("🔑 Enter password: ");
            String password = scanner.nextLine();
            
            // Send login
            Message loginMsg = new Message(MessageType.LOGIN);
            loginMsg.setUsername(username);
            loginMsg.setPassword(password);
            output.writeObject(loginMsg);
            
            // Get response
            Message response = (Message) input.readObject();
            if (response.isSuccess()) {
                System.out.println("\n✅ LOGIN SUCCESSFUL!");
                System.out.println("🎉 Welcome " + username + "!");
                System.out.println("=========================================");
                System.out.println("📝 To send message: @username message");
                System.out.println("🚪 To quit: /quit");
                System.out.println("=========================================\n");
                
                // Listen for messages
                Thread listener = new Thread(() -> {
                    try {
                        while (true) {
                            Message msg = (Message) input.readObject();
                            if (msg.getType() == MessageType.PRIVATE_MESSAGE) {
                                System.out.println("\n💬 [" + msg.getSender() + "]: " + msg.getContent());
                                System.out.print("> ");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("\n🔌 Disconnected from server");
                    }
                });
                listener.setDaemon(true);
                listener.start();
                
                // Send messages
                while (true) {
                    System.out.print("> ");
                    String message = scanner.nextLine();
                    
                    if (message.equals("/quit")) {
                        System.out.println("👋 Goodbye!");
                        break;
                    } else if (message.startsWith("@")) {
                        int spaceIndex = message.indexOf(" ");
                        if (spaceIndex > 0) {
                            String targetUser = message.substring(1, spaceIndex);
                            String content = message.substring(spaceIndex + 1);
                            
                            int targetId = 0;
                            if (targetUser.equals("alice")) targetId = 1;
                            else if (targetUser.equals("bob")) targetId = 2;
                            else if (targetUser.equals("charlie")) targetId = 3;
                            
                            if (targetId == 0) {
                                System.out.println("❌ User '" + targetUser + "' not found. Try: alice, bob, or charlie");
                                continue;
                            }
                            
                            Message msg = new Message(MessageType.PRIVATE_MESSAGE);
                            msg.setTargetId(targetId);
                            msg.setContent(content);
                            output.writeObject(msg);
                            System.out.println("📤 [Me to " + targetUser + "]: " + content);
                        } else {
                            System.out.println("❌ Usage: @username message");
                        }
                    } else {
                        System.out.println("❌ Use @username message to send message");
                    }
                }
            } else {
                System.out.println("\n❌ LOGIN FAILED: " + response.getContent());
            }
            
            socket.close();
            scanner.close();
            
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}