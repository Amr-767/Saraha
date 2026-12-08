import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * Core in-memory backend for Modified Saraha ("Detective's Desk").
 * Uses a HashMap<String, User> for O(1) user authentication and message routing,
 * and delegates per-user operations to each User's Stack, Queue, List, and HashMap.
 */
public class SarahaSystem {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final HashMap<String, User> users = new HashMap<>();
    private User currentUser;

    public HashMap<String, User> getUsers() {
        return users;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public SarahaDetectiveDesk.Avatar getAvatarFor(String userId) {
        User u = users.get(userId);
        return u != null ? u.getAvatar() : SarahaDetectiveDesk.Avatar.DETECTIVE;
    }

    // ===================== 1. REGISTER / LOGIN =====================

    /**
     * Registers a new agent if the ID is not already taken (O(1) HashMap lookup).
     */
    public User register(String id, String password, SarahaDetectiveDesk.Avatar avatar) {
        String cleanId = id == null ? "" : id.trim();
        if (cleanId.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Codename and passcode are required.");
        }
        if (cleanId.contains("|") || cleanId.contains("\n")) {
            throw new IllegalArgumentException("Codename cannot contain '|' or newlines.");
        }
        if (users.containsKey(cleanId)) {
            throw new IllegalArgumentException("Agent @" + cleanId + " already exists. Choose another codename.");
        }
        User newUser = new User(cleanId, cleanId, password, avatar);
        users.put(cleanId, newUser);
        currentUser = newUser;
        return newUser;
    }

    /**
     * Authenticates an existing agent in O(1) time using the users HashMap.
     */
    public User login(String id, String password) {
        String cleanId = id == null ? "" : id.trim();
        User u = users.get(cleanId);
        if (u == null || !u.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid codename or passcode.");
        }
        currentUser = u;
        return u;
    }

    public void logout() {
        currentUser = null;
    }

    // ===================== 2. ADD CONTACT (STRICT RULE) =====================

    /**
     * Adds contactId to the logged-in user's contacts HashMap ONLY IF contactId
     * has previously sent at least one message to the logged-in user.
     */
    public int addContact(String contactId) {
        requireLogin();
        String cleanId = contactId == null ? "" : contactId.trim();
        if (cleanId.isEmpty()) {
            throw new IllegalArgumentException("Please enter a suspect ID.");
        }
        if (cleanId.equals(currentUser.getId())) {
            throw new IllegalArgumentException("You cannot add yourself as a suspect.");
        }
        if (currentUser.getContacts().containsKey(cleanId)) {
            throw new IllegalArgumentException("@" + cleanId + " is already in your Suspect Notebook.");
        }

        boolean hasMessagedMe = false;
        int exchangedCount = 0;
        for (Message m : currentUser.getReceivedMessages()) {
            if (m.getSenderId().equals(cleanId)) {
                hasMessagedMe = true;
                exchangedCount++;
            }
        }
        if (!hasMessagedMe) {
            throw new IllegalArgumentException("Cannot add @" + cleanId + ": they must send you a message first.");
        }

        for (Message m : currentUser.getSentMessages()) {
            if (m.getReceiverId().equals(cleanId)) {
                exchangedCount++;
            }
        }
        currentUser.getContacts().put(cleanId, exchangedCount);
        return exchangedCount;
    }

    // ===================== 3. REMOVE CONTACT =====================

    /**
     * Removes a contact from the contacts HashMap while preserving all message history.
     */
    public void removeContact(String contactId) {
        requireLogin();
        currentUser.getContacts().remove(contactId);
    }

    // ===================== 4. SEND MESSAGE =====================

    /**
     * Routes a message to a valid recipient:
     * - Pushes onto sender's sentMessages Stack (O(1))
     * - Appends to receiver's receivedMessages List (O(1))
     * - Increments contact message counts if they are contacts (O(1))
     */
    public Message sendMessage(String receiverId, String content) {
        requireLogin();
        String cleanReceiver = receiverId == null ? "" : receiverId.trim();
        String cleanContent = content == null ? "" : content.trim();
        if (cleanReceiver.isEmpty() || cleanContent.isEmpty()) {
            throw new IllegalArgumentException("The envelope needs a recipient AND a message.");
        }
        if (cleanReceiver.equals(currentUser.getId())) {
            throw new IllegalArgumentException("You cannot send a secret message to yourself.");
        }
        User receiver = users.get(cleanReceiver);
        if (receiver == null) {
            throw new IllegalArgumentException("Recipient @" + cleanReceiver + " is not a registered agent.");
        }

        Message msg = new Message(
                currentUser.getId(),
                cleanReceiver,
                cleanContent,
                LocalDateTime.now().format(TIME_FORMAT)
        );

        currentUser.getSentMessages().push(msg);
        receiver.getReceivedMessages().add(msg);

        if (currentUser.getContacts().containsKey(cleanReceiver)) {
            currentUser.getContacts().put(cleanReceiver, currentUser.getContacts().get(cleanReceiver) + 1);
        }
        if (receiver.getContacts().containsKey(currentUser.getId())) {
            receiver.getContacts().put(currentUser.getId(), receiver.getContacts().get(currentUser.getId()) + 1);
        }
        return msg;
    }

    // ===================== 5. UNDO LAST SENT MESSAGE =====================

    /**
     * Pops the most recent message from sender's sentMessages Stack (O(1))
     * and removes it from the receiver's receivedMessages (and favorites if pinned).
     */
    public Message undoLastSentMessage() {
        requireLogin();
        Stack<Message> sent = currentUser.getSentMessages();
        if (sent.isEmpty()) {
            return null;
        }
        Message undone = sent.pop();
        User receiver = users.get(undone.getReceiverId());
        if (receiver != null) {
            receiver.getReceivedMessages().remove(undone);
            receiver.getFavoriteMessages().remove(undone);

            if (currentUser.getContacts().containsKey(receiver.getId())) {
                int c = Math.max(0, currentUser.getContacts().get(receiver.getId()) - 1);
                currentUser.getContacts().put(receiver.getId(), c);
            }
            if (receiver.getContacts().containsKey(currentUser.getId())) {
                int c = Math.max(0, receiver.getContacts().get(currentUser.getId()) - 1);
                receiver.getContacts().put(currentUser.getId(), c);
            }
        }
        return undone;
    }

    // ===================== 6. SEARCH CONTACT =====================

    /**
     * O(1) lookup in the logged-in user's contacts HashMap.
     */
    public boolean hasContact(String contactId) {
        if (currentUser == null || contactId == null) return false;
        return currentUser.getContacts().containsKey(contactId.trim());
    }

    public Integer getContactMessageCount(String contactId) {
        if (currentUser == null || contactId == null) return null;
        return currentUser.getContacts().get(contactId.trim());
    }

    // ===================== 7. VIEW CONTACTS SORTED BY MESSAGE COUNT =====================

    public List<Map.Entry<String, Integer>> getContactsList() {
        requireLogin();
        return new ArrayList<>(currentUser.getContacts().entrySet());
    }

    /**
     * Returns contacts sorted in descending order by total messages exchanged.
     */
    public List<Map.Entry<String, Integer>> getContactsSortedByMessageCount() {
        requireLogin();
        List<Map.Entry<String, Integer>> list = new ArrayList<>(currentUser.getContacts().entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()));
        return list;
    }

    // ===================== 8. VIEW SENT MESSAGES =====================

    /**
     * Iterates the sentMessages Stack from top to bottom (latest to oldest).
     */
    public List<Message> getSentMessagesLatestFirst() {
        requireLogin();
        Stack<Message> stack = currentUser.getSentMessages();
        List<Message> result = new ArrayList<>(stack.size());
        for (int i = stack.size() - 1; i >= 0; i--) {
            result.add(stack.get(i));
        }
        return result;
    }

    // ===================== 9. VIEW RECEIVED MESSAGES =====================

    public List<Message> getReceivedMessages() {
        requireLogin();
        return Collections.unmodifiableList(currentUser.getReceivedMessages());
    }

    /**
     * Filters receivedMessages by a specific sender ID.
     */
    public List<Message> getReceivedMessagesFrom(String senderId) {
        requireLogin();
        List<Message> result = new ArrayList<>();
        for (Message m : currentUser.getReceivedMessages()) {
            if (m.getSenderId().equals(senderId)) {
                result.add(m);
            }
        }
        return result;
    }

    /**
     * Returns receivedMessages from senders NOT in the user's contacts HashMap.
     */
    public List<Message> getAnonymousReceivedMessages() {
        requireLogin();
        List<Message> result = new ArrayList<>();
        for (Message m : currentUser.getReceivedMessages()) {
            if (!currentUser.getContacts().containsKey(m.getSenderId())) {
                result.add(m);
            }
        }
        return result;
    }

    // ===================== 10-12. FAVORITES QUEUE =====================

    /**
     * Enqueues a received message into the FIFO favoriteMessages Queue.
     */
    public boolean addToFavorites(Message msg) {
        requireLogin();
        if (msg == null || currentUser.getFavoriteMessages().contains(msg)) {
            return false;
        }
        return currentUser.getFavoriteMessages().offer(msg);
    }

    public boolean isFavorite(Message msg) {
        if (currentUser == null || msg == null) return false;
        return currentUser.getFavoriteMessages().contains(msg);
    }

    /**
     * Dequeues (poll()) the oldest message from the favoriteMessages Queue.
     */
    public Message removeOldestFavorite() {
        requireLogin();
        return currentUser.getFavoriteMessages().poll();
    }

    /**
     * Returns all messages currently in the favoriteMessages Queue (oldest to newest).
     */
    public List<Message> getFavoriteMessages() {
        requireLogin();
        return new ArrayList<>(currentUser.getFavoriteMessages());
    }

    private void requireLogin() {
        if (currentUser == null) {
            throw new IllegalStateException("No agent is currently logged in.");
        }
    }
}
