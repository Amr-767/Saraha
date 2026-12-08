import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

/**
 * Represents a registered agent (user) and their personal data structures:
 * - Stack<Message> sentMessages: LIFO stack for latest-to-oldest view and O(1) Undo (pop).
 * - Queue<Message> favoriteMessages: FIFO queue (LinkedList) for pinned favorites and O(1) oldest removal (poll).
 * - List<Message> receivedMessages: Chronological list of incoming messages.
 * - HashMap<String, Integer> contacts: Maps contactId -> total messages exchanged for O(1) lookup.
 */
public class User {
    private final String id;
    private final String username;
    private final String password;
    private final SarahaDetectiveDesk.Avatar avatar;

    private final Stack<Message> sentMessages;
    private final Queue<Message> favoriteMessages;
    private final List<Message> receivedMessages;
    private final HashMap<String, Integer> contacts;

    public User(String id, String username, String password, SarahaDetectiveDesk.Avatar avatar) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.avatar = avatar;
        this.sentMessages = new Stack<>();
        this.favoriteMessages = new LinkedList<>();
        this.receivedMessages = new ArrayList<>();
        this.contacts = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public SarahaDetectiveDesk.Avatar getAvatar() {
        return avatar;
    }

    public Stack<Message> getSentMessages() {
        return sentMessages;
    }

    public Queue<Message> getFavoriteMessages() {
        return favoriteMessages;
    }

    public List<Message> getReceivedMessages() {
        return receivedMessages;
    }

    public HashMap<String, Integer> getContacts() {
        return contacts;
    }
}
