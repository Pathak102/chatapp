import java.sql.*;

public class DatabaseManager {
    // CHANGE THIS PASSWORD TO YOUR MYSQL PASSWORD
    private static final String URL = "jdbc:mysql://localhost:3306/chat_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root";  // ← CHANGE THIS TO YOUR MySQL PASSWORD
    
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public boolean authenticateUser(String username, String password) {
        System.out.println("🔐 AUTHENTICATING: User='" + username + "', Pass='" + password + "'");
        
        String query = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password_hash");
                System.out.println("📦 Stored password: '" + storedPassword + "'");
                System.out.println("🔑 Input password: '" + password + "'");
                boolean match = storedPassword.equals(password);
                System.out.println("✅ Match result: " + match);
                return match;
            } else {
                System.out.println("❌ User not found: " + username);
                return false;
            }
        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
            return false;
        }
    }
    
    public boolean registerUser(String username, String password, String email) {
        String query = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, email);
            stmt.executeUpdate();
            System.out.println("✅ User registered: " + username);
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Register error: " + e.getMessage());
            return false;
        }
    }
    
    public int getUserId(String username) {
        String query = "SELECT user_id FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        System.out.println("Testing Database Connection...");
        try {
            Connection conn = db.getConnection();
            System.out.println("✅ Database connection successful!");
            conn.close();
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
    }
}