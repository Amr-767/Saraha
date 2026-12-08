# 🕵️ Modified-Saraha: The Detective's Desk

An interactive, game-like Java application simulating an anonymous messaging platform (**Modified-Saraha**) with a custom **2D Detective's Desk GUI** built using Java Swing & `Graphics2D`.

---

## ✨ Key Features & Interactive Experience
* **Immersive Detective Desk UI:** Instead of standard menus, users interact with props on a detective's desk (a typewriter to send secret envelopes, a paper shredder for Undo, secret dossiers for Inbox, a corkboard for Favorites, and a suspect notebook for Contacts).
* **Custom Drawn Avatars:** Vector-style characters (*Detective, Ghost, Ninja, Robot*) rendered via `Graphics2D`.
* **12 Core Functionalities:**
  1. User Registration & Login with avatar selection.
  2. Strict Contact Addition (can only add a user if they have sent you a message first).
  3. Contact Removal while preserving historical messages.
  4. Anonymous Message Sending via recipient ID.
  5. **Undo** last sent message (Paper Shredder).
  6. Instant Contact Search (`NOT FOUND` alert if absent).
  7. View Contacts sorted descending by message count.
  8. View Sent Messages (latest to oldest).
  9. Filter Received Messages by specific contact or anonymous senders.
  10. Pin messages to Favorites (Corkboard).
  11. Remove the oldest Favorite message.
  12. View all Favorite messages.

---

## 🧠 Data Structures & Complexity Analysis

| Feature | Data Structure Used | Time Complexity | Why We Chose It |
| :--- | :--- | :--- | :--- |
| **User Authentication & Routing** | `HashMap<String, User>` | **$O(1)$** average | Instant lookup by User ID during login and message delivery. |
| **Sent Messages & Undo** | `Stack<Message>` | **$O(1)$** (`push`/`pop`) | Follows **LIFO** order, making "Undo last message" and viewing latest-first effortless. |
| **Favorite Messages** | `Queue<Message>` (`LinkedList`) | **$O(1)$** (`offer`/`poll`) | Follows **FIFO** order to remove the oldest favorite without memory shifting. |
| **Contacts Management** | `HashMap<String, Integer>` | **$O(1)$** lookup/update | Maps Contact ID to message count for fast searching and count increments. |
| **Sorting Contacts** | Java `TimSort` (`Comparator`) | **$O(n \log n)$** | Efficiently sorts contacts by exchanged message counts when requested. |

---

## 💾 File Persistence Strategy
To optimize performance and minimize disk I/O overhead:
* **Startup:** `FileManager` loads `users.txt`, `messages.txt`, and `contacts.txt` **once** into in-memory Data Structures.
* **Runtime:** All operations execute purely in RAM.
* **Shutdown:** Updated data structures are saved back to the `.txt` files **once** upon closing the application window.

---

## 🚀 How to Run
1. Clone or download this repository as a ZIP and extract it.
2. Open the project folder in **VS Code**, **IntelliJ IDEA**, or **NetBeans** (requires **Java 17+**).
3. Run `SarahaDetectiveDesk.java`.

---

## 👥 Team Members
* **Amr Mohamed**
* **Haneen Haytham**
* **Mariam Elshamly**
