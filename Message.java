import java.util.Objects;

/**
 * Represents a single secret message exchanged between two agents in Modified Saraha.
 */
public class Message {
    private final String senderId;
    private final String receiverId;
    private final String content;
    private final String timestamp;

    public Message(String senderId, String receiverId, String content, String timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getContent() {
        return content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Message other)) return false;
        return Objects.equals(senderId, other.senderId)
                && Objects.equals(receiverId, other.receiverId)
                && Objects.equals(content, other.content)
                && Objects.equals(timestamp, other.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(senderId, receiverId, content, timestamp);
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + senderId + " -> " + receiverId + ": " + content;
    }
}
