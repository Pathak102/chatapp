import java.io.Serializable;
import java.util.*;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private MessageType type;
    private String username;
    private String password;
    private String email;
    private String content;
    private String sender;
    private int targetId;
    private int groupId;
    private boolean success;
    private Date timestamp;
    
    public Message(MessageType type) {
        this.type = type;
        this.timestamp = new Date();
    }
    
    // Getters
    public MessageType getType() { return type; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getContent() { return content; }
    public String getSender() { return sender; }
    public int getTargetId() { return targetId; }
    public int getGroupId() { return groupId; }
    public boolean isSuccess() { return success; }
    public Date getTimestamp() { return timestamp; }
    
    // Setters
    public void setType(MessageType type) { this.type = type; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email) { this.email = email; }
    public void setContent(String content) { this.content = content; }
    public void setSender(String sender) { this.sender = sender; }
    public void setTargetId(int targetId) { this.targetId = targetId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }
    public void setSuccess(boolean success) { this.success = success; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}

enum MessageType {
    LOGIN, LOGIN_RESPONSE, REGISTER, REGISTER_RESPONSE,
    PRIVATE_MESSAGE
}