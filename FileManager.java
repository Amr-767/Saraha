import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * Handles single-shot startup loading and shutdown saving for Modified Saraha.
 * Plain text files:
 *  - users.txt:    id|username|password|avatar
 *  - contacts.txt: ownerId|contactId|messageCount
 *  - messages.txt: senderId|receiverId|timestamp|favIndex|content
 */
public class FileManager {
    private static final Path USERS_FILE = Paths.get("users.txt");
    private static final Path CONTACTS_FILE = Paths.get("contacts.txt");
    private static final Path MESSAGES_FILE = Paths.get("messages.txt");

    /**
     * Loads all users, contacts, and messages into memory ONCE at application startup.
     * Pre-populates realistic sample data if the text files do not exist yet.
     */
    public static void loadAll(SarahaSystem system) {
        if (!Files.exists(USERS_FILE) || !Files.exists(CONTACTS_FILE) || !Files.exists(MESSAGES_FILE)) {
            populateSampleData(system);
            saveAll(system);
            return;
        }

        HashMap<String, User> users = system.getUsers();
        users.clear();

        loadUsers(users);
        loadContacts(users);
        loadMessages(users);
    }

    /**
     * Saves all in-memory Data Structures back to plain text files ONCE when the window closes.
     */
    public static void saveAll(SarahaSystem system) {
        HashMap<String, User> users = system.getUsers();
        saveUsers(users);
        saveContacts(users);
        saveMessages(users);
    }

    private static void loadUsers(HashMap<String, User> users) {
        try (BufferedReader br = Files.newBufferedReader(USERS_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> parts = splitEscaped(line, 4);
                if (parts.size() < 4) continue;
                String id = parts.get(0);
                String username = parts.get(1);
                String password = parts.get(2);
                SarahaDetectiveDesk.Avatar avatar;
                try {
                    avatar = SarahaDetectiveDesk.Avatar.valueOf(parts.get(3));
                } catch (IllegalArgumentException e) {
                    avatar = SarahaDetectiveDesk.Avatar.DETECTIVE;
                }
                users.put(id, new User(id, username, password, avatar));
            }
        } catch (IOException e) {
            System.err.println("Failed to load users.txt: " + e.getMessage());
        }
    }

    private static void loadContacts(HashMap<String, User> users) {
        try (BufferedReader br = Files.newBufferedReader(CONTACTS_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> parts = splitEscaped(line, 3);
                if (parts.size() < 3) continue;
                User owner = users.get(parts.get(0));
                String contactId = parts.get(1);
                if (owner == null || !users.containsKey(contactId)) continue;
                try {
                    int count = Integer.parseInt(parts.get(2));
                    owner.getContacts().put(contactId, Math.max(0, count));
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load contacts.txt: " + e.getMessage());
        }
    }

    private static void loadMessages(HashMap<String, User> users) {
        record PendingFav(User receiver, int order, Message msg) {}
        List<PendingFav> pendingFavs = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(MESSAGES_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> parts = splitEscaped(line, 5);
                if (parts.size() < 5) continue;
                String senderId = parts.get(0);
                String receiverId = parts.get(1);
                String timestamp = parts.get(2);
                int favOrder = -1;
                try {
                    favOrder = Integer.parseInt(parts.get(3));
                } catch (NumberFormatException ignored) {
                }
                String content = parts.get(4);

                User sender = users.get(senderId);
                User receiver = users.get(receiverId);
                if (sender == null || receiver == null) continue;

                Message msg = new Message(senderId, receiverId, content, timestamp);
                // Messages were saved oldest -> newest, so push() restores exact LIFO Stack order
                sender.getSentMessages().push(msg);
                receiver.getReceivedMessages().add(msg);
                if (favOrder >= 0) {
                    pendingFavs.add(new PendingFav(receiver, favOrder, msg));
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load messages.txt: " + e.getMessage());
        }

        // Restore FIFO order of each user's favoriteMessages Queue
        pendingFavs.sort(Comparator.comparingInt(PendingFav::order));
        for (PendingFav pf : pendingFavs) {
            pf.receiver().getFavoriteMessages().offer(pf.msg());
        }
    }

    private static void saveUsers(HashMap<String, User> users) {
        try (BufferedWriter bw = Files.newBufferedWriter(USERS_FILE, StandardCharsets.UTF_8)) {
            for (User u : users.values()) {
                bw.write(escape(u.getId()) + "|" + escape(u.getUsername()) + "|"
                        + escape(u.getPassword()) + "|" + u.getAvatar().name());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save users.txt: " + e.getMessage());
        }
    }

    private static void saveContacts(HashMap<String, User> users) {
        try (BufferedWriter bw = Files.newBufferedWriter(CONTACTS_FILE, StandardCharsets.UTF_8)) {
            for (User u : users.values()) {
                for (Map.Entry<String, Integer> entry : u.getContacts().entrySet()) {
                    bw.write(escape(u.getId()) + "|" + escape(entry.getKey()) + "|" + entry.getValue());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save contacts.txt: " + e.getMessage());
        }
    }

    private static void saveMessages(HashMap<String, User> users) {
        try (BufferedWriter bw = Files.newBufferedWriter(MESSAGES_FILE, StandardCharsets.UTF_8)) {
            for (User sender : users.values()) {
                Stack<Message> sent = sender.getSentMessages();
                // Save bottom -> top (oldest -> newest) so push() on load restores the Stack order
                for (int i = 0; i < sent.size(); i++) {
                    Message m = sent.get(i);
                    User receiver = users.get(m.getReceiverId());
                    int favIndex = -1;
                    if (receiver != null) {
                        int idx = 0;
                        for (Message fav : receiver.getFavoriteMessages()) {
                            if (fav.equals(m)) {
                                favIndex = idx;
                                break;
                            }
                            idx++;
                        }
                    }
                    bw.write(escape(m.getSenderId()) + "|" + escape(m.getReceiverId()) + "|"
                            + escape(m.getTimestamp()) + "|" + favIndex + "|" + escape(m.getContent()));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save messages.txt: " + e.getMessage());
        }
    }

    private static void populateSampleData(SarahaSystem system) {
        HashMap<String, User> users = system.getUsers();
        users.clear();

        User det = new User("detective_01", "detective_01", "pass123", SarahaDetectiveDesk.Avatar.DETECTIVE);
        User luna = new User("luna_92", "luna_92", "pass123", SarahaDetectiveDesk.Avatar.GHOST);
        User fox = new User("shadow_fox", "shadow_fox", "pass123", SarahaDetectiveDesk.Avatar.NINJA);
        User bot = new User("bolt_bot", "bolt_bot", "pass123", SarahaDetectiveDesk.Avatar.ROBOT);
        User casper = new User("casper_x", "casper_x", "pass123", SarahaDetectiveDesk.Avatar.GHOST);
        User owl = new User("night_owl", "night_owl", "pass123", SarahaDetectiveDesk.Avatar.NINJA);
        User u7731 = new User("user_7731", "user_7731", "pass123", SarahaDetectiveDesk.Avatar.DETECTIVE);
        User u4402 = new User("user_4402", "user_4402", "pass123", SarahaDetectiveDesk.Avatar.GHOST);
        User u9001 = new User("user_9001", "user_9001", "pass123", SarahaDetectiveDesk.Avatar.ROBOT);

        for (User u : List.of(det, luna, fox, bot, casper, owl, u7731, u4402, u9001)) {
            users.put(u.getId(), u);
        }

        // Contacts for detective_01
        det.getContacts().put("luna_92", 12);
        det.getContacts().put("bolt_bot", 8);
        det.getContacts().put("casper_x", 6);
        det.getContacts().put("shadow_fox", 5);
        det.getContacts().put("night_owl", 2);

        luna.getContacts().put("detective_01", 12);
        bot.getContacts().put("detective_01", 8);

        // Sample messages routed to both sender's sentMessages Stack and receiver's receivedMessages List
        addSampleMsg(luna, det, "Coffee on me next week?", "2026-12-06 14:20", false);
        addSampleMsg(u4402, det, "Your playlist taste is suspiciously good.", "2026-12-07 18:05", false);
        addSampleMsg(fox, det, "Thanks for covering my shift, I owe you one.", "2026-12-07 20:40", false);
        addSampleMsg(casper, det, "You make hard days feel lighter.", "2026-12-08 09:15", true);
        addSampleMsg(bot, det, "Your last presentation was genuinely brilliant.", "2026-12-08 16:30", true);
        addSampleMsg(u7731, det, "I think you should tell them how you really feel.", "2026-12-08 21:10", false);
        addSampleMsg(u7731, det, "You are braver than you think.", "2026-12-08 22:05", true);
        addSampleMsg(luna, det, "You always make the whole office laugh. Never change!", "2026-12-08 23:40", false);

        // Sample sent messages from detective_01 (oldest -> newest so Stack top is latest)
        addSampleMsg(det, fox, "No problem, you'd do the same for me.", "2026-12-06 21:00", false);
        addSampleMsg(det, u9001, "Whoever you are, thank you for the kind words.", "2026-12-07 19:15", false);
        addSampleMsg(det, bot, "Debug your sleep schedule, friend.", "2026-12-08 21:45", false);
        addSampleMsg(det, luna, "Haha, you're too kind! See you Monday.", "2026-12-08 23:45", false);
    }

    private static void addSampleMsg(User sender, User receiver, String content, String timestamp, boolean favorite) {
        Message m = new Message(sender.getId(), receiver.getId(), content, timestamp);
        sender.getSentMessages().push(m);
        receiver.getReceivedMessages().add(m);
        if (favorite) {
            receiver.getFavoriteMessages().offer(m);
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static List<String> splitEscaped(String line, int expectedFields) {
        List<String> fields = new ArrayList<>(expectedFields);
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (esc) {
                switch (ch) {
                    case 'n' -> cur.append('\n');
                    case 'r' -> cur.append('\r');
                    default -> cur.append(ch);
                }
                esc = false;
            } else if (ch == '\\') {
                esc = true;
            } else if (ch == '|' && fields.size() < expectedFields - 1) {
                fields.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        fields.add(cur.toString());
        return fields;
    }
}
