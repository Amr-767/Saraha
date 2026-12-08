import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Modified-Saraha : "Detective's Desk" - a game-like, top-down desk scene drawn with Graphics2D.
 * Java 17+.   Run:  javac SarahaDetectiveDesk.java && java SarahaDetectiveDesk
 */
public class SarahaDetectiveDesk extends JFrame {

    // ===================== PALETTE & HELPERS =====================
    static final Color PANEL = new Color(0x2B2520), ACC = new Color(0xE8B04A), TXT = new Color(0xF3E9D8);
    static final Color MUTED = new Color(0xA89880), FIELD = new Color(0x1D1814), RED = new Color(0xB3261E);
    static final Color PAPER = new Color(0xF4ECD8), INK = new Color(0x2A2118), MANILLA = new Color(0xD9B77E);
    static final Color BTN2 = new Color(0x4A3F36), ORANGE = new Color(0xD9692B), DARKRED = new Color(0x7B1E1E);

    static Font font(int style, int size) { return new Font("Segoe UI", style, size); }
    static Font mono(int size) { return new Font("Courier New", Font.BOLD, size); }
    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    static void fill(Graphics2D g, Shape s, Color c) { g.setColor(c); g.fill(s); }
    static void line(Graphics2D g, Shape s, Color c, float w) {
        g.setColor(c); g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(s);
    }
    static RoundRectangle2D rr(double x, double y, double w, double h, double a) { return new RoundRectangle2D.Double(x, y, w, h, a, a); }
    static Ellipse2D oval(double x, double y, double w, double h) { return new Ellipse2D.Double(x, y, w, h); }
    static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    static double easeOutBack(double t) { double c1 = 1.70158, c3 = c1 + 1; return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2); }
    static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }

    static JLabel label(String t, int size, boolean bold, Color c) {
        JLabel l = new JLabel(t); l.setFont(font(bold ? Font.BOLD : Font.PLAIN, size)); l.setForeground(c); l.setAlignmentX(0f); return l;
    }
    static javax.swing.border.Border fieldBorder() {
        return new CompoundBorder(new LineBorder(new Color(0x5A4B3C), 1, true), new EmptyBorder(8, 10, 8, 10));
    }
    static void styleField(JTextComponent f) {
        f.setBackground(FIELD); f.setForeground(TXT); f.setCaretColor(ACC); f.setFont(font(Font.PLAIN, 14)); f.setBorder(fieldBorder());
    }
    static JTextField field() { JTextField f = new JTextField(); styleField(f); f.setAlignmentX(0f); return f; }
    static JPanel col() { JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false); return p; }
    static JPanel row(JComponent... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); p.setOpaque(false); p.setAlignmentX(0f);
        for (JComponent c : cs) p.add(c);
        return p;
    }
    static JButton link(String t) {
        JButton b = new JButton(t); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setForeground(ACC); b.setFont(font(Font.BOLD, 13)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setAlignmentX(0f);
        return b;
    }
    static JScrollPane scroll(JComponent list) {
        JPanel wrap = new JPanel(new BorderLayout()); wrap.setOpaque(false); wrap.add(list, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null); sp.setOpaque(false); sp.getViewport().setOpaque(false); sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    static class Btn extends JButton {
        final Color base;
        Btn(String t, Color base) {
            super(t); this.base = base;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setFont(font(Font.BOLD, 13)); setForeground(base == ACC ? INK : TXT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); setBorder(new EmptyBorder(10, 18, 10, 18));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            Color c = !isEnabled() ? BTN2.darker() : getModel().isPressed() ? base.darker() : getModel().isRollover() ? base.brighter() : base;
            fill(g2, rr(0, 0, getWidth(), getHeight(), 16), c); g2.dispose();
            super.paintComponent(g);
        }
    }

    static class Card extends JPanel {
        Card(LayoutManager lm) { super(lm); setOpaque(false); setBorder(new EmptyBorder(18, 22, 18, 22)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            fill(g2, rr(0, 0, getWidth(), getHeight(), 24), PANEL);
            line(g2, rr(1, 1, getWidth() - 3, getHeight() - 3, 24), new Color(232, 176, 74, 120), 1.5f);
            g2.dispose(); super.paintComponent(g);
        }
    }

    /** Paper / manila-folder card used for messages. */
    static class PaperCard extends JPanel {
        final Color c; final boolean tab;
        PaperCard(Color c, boolean tab) {
            super(new BorderLayout(14, 0)); this.c = c; this.tab = tab; setOpaque(false);
            setBorder(new EmptyBorder(tab ? 28 : 14, 16, 14, 16));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            if (tab) {
                fill(g2, rr(0, 0, 112, 26, 12), c.darker());
                g2.setFont(font(Font.BOLD, 10)); g2.setColor(RED); g2.drawString("TOP SECRET", 16, 16);
            }
            fill(g2, rr(0, tab ? 12 : 0, getWidth(), getHeight() - (tab ? 12 : 0), 14), c);
            g2.dispose(); super.paintComponent(g);
        }
    }

    // ===================== AVATARS =====================
    enum Avatar {
        DETECTIVE("Detective"), GHOST("Ghost"), NINJA("Ninja"), ROBOT("Robot");
        final String label;
        Avatar(String l) { label = l; }
    }

    static class AvatarArt {   // all characters drawn in a 100x100 space
        static void drawAt(Graphics2D g, Avatar a, double x, double y, double size) {
            Graphics2D c = (Graphics2D) g.create(); aa(c);
            c.translate(x, y); c.scale(size / 100, size / 100);
            fill(c, oval(2, 2, 96, 96), new Color(0x3A322B));
            switch (a) { case DETECTIVE -> detective(c); case GHOST -> ghost(c); case NINJA -> ninja(c); case ROBOT -> robot(c); }
            c.dispose();
        }
        static void detective(Graphics2D g) {
            Color dark = new Color(0x111118);
            fill(g, rr(26, 72, 48, 26, 14), new Color(0x6B5B4B));
            fill(g, new Polygon(new int[]{40, 50, 60}, new int[]{72, 86, 72}, 3), new Color(0xE8E8F0));
            fill(g, oval(26, 34, 48, 50), new Color(0xF2C9A0));
            fill(g, oval(10, 33, 80, 15), new Color(0x3B3B4F));
            fill(g, rr(28, 8, 44, 32, 18), new Color(0x4A4A63));
            fill(g, new Rectangle2D.Double(28, 29, 44, 7), ACC);
            fill(g, rr(29, 51, 19, 14, 7), dark); fill(g, rr(52, 51, 19, 14, 7), dark);
            fill(g, new Rectangle2D.Double(47, 54, 6, 3), dark);
            fill(g, oval(33, 53, 6, 3), new Color(255, 255, 255, 110)); fill(g, oval(56, 53, 6, 3), new Color(255, 255, 255, 110));
            line(g, new Arc2D.Double(41, 66, 18, 10, 200, 140, Arc2D.OPEN), new Color(0x8A5A44), 2f);
        }
        static void ghost(Graphics2D g) {
            fill(g, oval(28, 91, 44, 6), new Color(0, 0, 0, 60));
            Path2D.Double p = new Path2D.Double();
            p.moveTo(22, 86); p.lineTo(22, 42); p.curveTo(22, 2, 78, 2, 78, 42); p.lineTo(78, 86);
            p.quadTo(71, 74, 64, 86); p.quadTo(57, 74, 50, 86); p.quadTo(43, 74, 36, 86); p.quadTo(29, 74, 22, 86); p.closePath();
            fill(g, p, Color.WHITE); line(g, p, new Color(0xC9CCE0), 2f);
            Color eye = new Color(0x22223A);
            fill(g, oval(35, 34, 11, 17), eye); fill(g, oval(54, 34, 11, 17), eye);
            fill(g, oval(38, 36, 4, 5), Color.WHITE); fill(g, oval(57, 36, 4, 5), Color.WHITE);
            fill(g, oval(29, 54, 10, 6), new Color(255, 140, 170, 120)); fill(g, oval(61, 54, 10, 6), new Color(255, 140, 170, 120));
            fill(g, oval(45, 56, 10, 10), new Color(0x55557A));
        }
        static void ninja(Graphics2D g) {
            Color dark = new Color(0x23232F), band = new Color(0xFF5C73);
            fill(g, rr(30, 76, 40, 20, 14), dark); fill(g, oval(20, 12, 60, 68), dark);
            fill(g, rr(26, 38, 48, 22, 18), new Color(0xF2C9A0));
            Path2D.Double tail = new Path2D.Double();
            tail.moveTo(78, 26); tail.lineTo(95, 18); tail.lineTo(90, 28); tail.lineTo(97, 38); tail.lineTo(78, 33); tail.closePath();
            fill(g, tail, band); fill(g, new Rectangle2D.Double(20, 24, 60, 10), band); fill(g, new Rectangle2D.Double(46, 24, 8, 10), new Color(0xFFD166));
            fill(g, oval(33, 43, 13, 10), Color.WHITE); fill(g, oval(54, 43, 13, 10), Color.WHITE);
            fill(g, oval(38, 44, 6, 8), Color.BLACK); fill(g, oval(56, 44, 6, 8), Color.BLACK);
            line(g, new Line2D.Double(32, 39, 46, 43), Color.BLACK, 2.5f); line(g, new Line2D.Double(68, 39, 54, 43), Color.BLACK, 2.5f);
        }
        static void robot(Graphics2D g) {
            Color teal = new Color(0x00BFA6), steel = new Color(0x7D90AD);
            fill(g, rr(32, 78, 36, 18, 8), steel); line(g, new Line2D.Double(50, 10, 50, 22), steel, 3f);
            fill(g, oval(41, -1, 18, 18), new Color(0, 191, 166, 70)); fill(g, oval(44, 2, 12, 12), teal);
            fill(g, rr(11, 38, 10, 20, 5), steel); fill(g, rr(79, 38, 10, 20, 5), steel);
            fill(g, rr(20, 20, 60, 56, 18), new Color(0x9FB4D0)); line(g, rr(20, 20, 60, 56, 18), new Color(0x6F83A0), 2f);
            fill(g, rr(27, 30, 46, 28, 12), new Color(0x14141F));
            for (double x : new double[]{41, 59}) {
                fill(g, oval(x - 10, 34, 20, 20), new Color(0, 191, 166, 60));
                g.setPaint(new RadialGradientPaint(new Point2D.Double(x, 44), 7f, new float[]{0f, 1f}, new Color[]{Color.WHITE, teal}));
                g.fill(oval(x - 6, 38, 12, 12));
            }
            for (int i = 0; i < 4; i++) fill(g, new Rectangle2D.Double(38 + i * 7, 64, 4, 7), new Color(0x4A5A74));
        }
    }

    static class AvatarPanel extends JComponent {
        final Avatar type; boolean selected;
        AvatarPanel(Avatar t, int size) { type = t; setOpaque(false); setPreferredSize(new Dimension(size, size)); setMinimumSize(new Dimension(size, size)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            if (selected) line(g2, rr(1, 1, getWidth() - 3, getHeight() - 3, 24), ACC, 3f);
            double s = Math.min(getWidth(), getHeight()) - 4;
            AvatarArt.drawAt(g2, type, (getWidth() - s) / 2, (getHeight() - s) / 2, s);
            g2.dispose();
        }
    }

    // ===================== AGENCY LOGIN / REGISTER =====================
    static class AuthPanel extends JPanel {
        Avatar chosen = Avatar.DETECTIVE;
        AuthPanel(SarahaSystem system, Runnable onLogin) {
            super(new GridBagLayout());
            Card card = new Card(new BorderLayout(0, 10)); card.setBorder(new EmptyBorder(26, 34, 26, 34)); card.setPreferredSize(new Dimension(480, 610));
            JPanel head = col();
            JLabel title = label("SECRET AGENCY", 28, true, ACC); title.setAlignmentX(0.5f);
            JLabel sub = label("CLASSIFIED  -  AUTHORIZED AGENTS ONLY", 11, true, RED.brighter()); sub.setAlignmentX(0.5f);
            JPanel logo = new JPanel(); logo.setOpaque(false); logo.add(new AvatarPanel(Avatar.DETECTIVE, 84));
            head.add(logo); head.add(title); head.add(sub); head.add(Box.createVerticalStrut(8));
            card.add(head, BorderLayout.NORTH);

            CardLayout cl = new CardLayout(); JPanel forms = new JPanel(cl); forms.setOpaque(false);
            JLabel err = label(" ", 12, false, new Color(0xFF8A7A));

            JPanel login = col();
            JTextField lid = field(); JPasswordField lpw = new JPasswordField(); styleField(lpw); lpw.setAlignmentX(0f);
            Btn loginBtn = new Btn("Enter the Agency", ACC); loginBtn.setAlignmentX(0f);
            JButton toReg = link("New recruit? Create your agent file");
            login.add(label("Agent codename", 12, false, MUTED)); login.add(lid); login.add(Box.createVerticalStrut(10));
            login.add(label("Passcode", 12, false, MUTED)); login.add(lpw); login.add(Box.createVerticalStrut(18));
            login.add(loginBtn); login.add(Box.createVerticalStrut(8)); login.add(toReg);

            JPanel reg = col();
            JTextField rid = field(); JPasswordField rpw = new JPasswordField(); styleField(rpw); rpw.setAlignmentX(0f);
            JPanel tiles = new JPanel(new GridLayout(1, 4, 8, 0)); tiles.setOpaque(false); tiles.setAlignmentX(0f);
            List<AvatarPanel> list = new ArrayList<>();
            for (Avatar a : Avatar.values()) {
                AvatarPanel ap = new AvatarPanel(a, 68); ap.selected = a == chosen; ap.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                ap.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { chosen = a; for (AvatarPanel o : list) { o.selected = o == ap; o.repaint(); } }
                });
                list.add(ap);
                JPanel tile = new JPanel(new BorderLayout(0, 4)); tile.setOpaque(false);
                JLabel nm = label(a.label, 11, false, MUTED); nm.setHorizontalAlignment(SwingConstants.CENTER);
                tile.add(ap); tile.add(nm, BorderLayout.SOUTH); tiles.add(tile);
            }
            Btn regBtn = new Btn("Join the Agency", ACC); regBtn.setAlignmentX(0f);
            JButton toLogin = link("Already an agent? Back to login");
            reg.add(label("Choose a codename", 12, false, MUTED)); reg.add(rid); reg.add(Box.createVerticalStrut(10));
            reg.add(label("Passcode", 12, false, MUTED)); reg.add(rpw); reg.add(Box.createVerticalStrut(12));
            reg.add(label("Pick your agent avatar", 12, false, MUTED)); reg.add(Box.createVerticalStrut(4)); reg.add(tiles);
            reg.add(Box.createVerticalStrut(16)); reg.add(regBtn); reg.add(Box.createVerticalStrut(8)); reg.add(toLogin);

            forms.add(login, "login"); forms.add(reg, "register");
            card.add(forms, BorderLayout.CENTER); card.add(err, BorderLayout.SOUTH); add(card);
            toReg.addActionListener(e -> { err.setText(" "); cl.show(forms, "register"); });
            toLogin.addActionListener(e -> { err.setText(" "); cl.show(forms, "login"); });
            loginBtn.addActionListener(e -> {
                try {
                    system.login(lid.getText(), new String(lpw.getPassword()));
                    err.setText(" ");
                    lid.setText(""); lpw.setText("");
                    onLogin.run();
                } catch (IllegalArgumentException ex) {
                    err.setText(ex.getMessage());
                }
            });
            regBtn.addActionListener(e -> {
                try {
                    system.register(rid.getText(), new String(rpw.getPassword()), chosen);
                    err.setText(" ");
                    rid.setText(""); rpw.setText("");
                    onLogin.run();
                } catch (IllegalArgumentException ex) {
                    err.setText(ex.getMessage());
                }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            g2.setColor(new Color(0x120E0B)); g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setPaint(new RadialGradientPaint(new Point2D.Double(getWidth() / 2.0, 0), (float) (getHeight() * 0.95), new float[]{0f, 1f},
                    new Color[]{new Color(255, 205, 120, 120), new Color(0, 0, 0, 0)}));
            g2.fillRect(0, 0, getWidth(), getHeight()); g2.dispose();
        }
    }

    // ===================== THE DESK =====================
    static class DeskPanel extends JPanel {
        record Prop(String id, String label, double x, double y, double w, double h) {
            Rectangle r(int W, int H) { return new Rectangle((int) (x * W), (int) (y * H), (int) (w * W), (int) (h * H)); }
        }
        final Prop[] props = {
                new Prop("cork", "Corkboard: Pinned Favorites", .06, .035, .40, .26),
                new Prop("tray", "Outbox Tray: Sent Messages", .64, .35, .24, .17),
                new Prop("book", "Suspect Notebook: Contacts", .04, .42, .21, .42),
                new Prop("type", "Typewriter: Send a Secret", .29, .45, .31, .42),
                new Prop("folders", "TOP SECRET Folders: Inbox", .62, .56, .19, .30),
                new Prop("shred", "Shredder: Undo Last Sent", .83, .60, .14, .34),
                new Prop("badge", "Clock out (logout)", .04, .88, .22, .09)};

        final SarahaSystem system; final String userId; final Avatar myAvatar; final Runnable onLogout;
        final Timer loopTimer;

        final JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) { g.setColor(new Color(8, 5, 3, 205)); g.fillRect(0, 0, getWidth(), getHeight()); }
        };
        BufferedImage bg; Prop hover; double tick, sendT = -1, shredT = -1, burnT = -1;
        String toastText = ""; int toastLife;
        final double[][] motes = new double[50][5];

        DeskPanel(SarahaSystem system, Runnable onLogout) {
            super(new BorderLayout());
            this.system = system;
            this.userId = system.getCurrentUser().getId();
            this.myAvatar = system.getCurrentUser().getAvatar();
            this.onLogout = onLogout;
            Random rd = new Random(11);
            for (double[] m : motes) { m[0] = rd.nextDouble(); m[1] = rd.nextDouble(); m[2] = (rd.nextDouble() - .5) * .0004; m[3] = .0002 + rd.nextDouble() * .0006; m[4] = rd.nextDouble() * 6; }
            overlay.setOpaque(false); overlay.setVisible(false);
            overlay.addMouseListener(new MouseAdapter() {}); overlay.addMouseMotionListener(new MouseMotionAdapter() {});
            add(overlay);
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    Prop h = hit(e.getPoint());
                    if (h != hover) { hover = h; setCursor(h == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
                }
                @Override public void mouseClicked(MouseEvent e) { Prop h = hit(e.getPoint()); if (h != null && !busy()) activate(h.id()); }
            };
            addMouseListener(ma); addMouseMotionListener(ma);
            loopTimer = new Timer(33, e -> tickAll());
            loopTimer.start();
            toast("Welcome to the desk, Agent " + userId + "!");
        }

        Prop hit(Point p) {
            for (int i = props.length - 1; i >= 0; i--) if (props[i].r(getWidth(), getHeight()).contains(p)) return props[i];
            return null;
        }
        Rectangle rect(String id) { for (Prop p : props) if (p.id().equals(id)) return p.r(getWidth(), getHeight()); return new Rectangle(); }
        boolean busy() { return sendT >= 0 || shredT >= 0 || burnT >= 0; }
        void toast(String s) { toastText = s; toastLife = 110; }
        boolean isContact(String id) { return system.hasContact(id); }
        Avatar avatarFor(String id) { return system.getAvatarFor(id); }

        // ---------- animation loop ----------
        void tickAll() {
            tick++;
            for (double[] m : motes) {
                m[0] += m[2] + Math.sin(tick * .02 + m[4]) * .0003; m[1] += m[3];
                if (m[1] > 1) { m[1] = 0; } if (m[0] < 0) m[0] += 1; if (m[0] > 1) m[0] -= 1;
            }
            if (sendT >= 0) { sendT += .01; if (sendT >= 1) { sendT = -1; toast("Message sent secretly!"); } }
            if (shredT >= 0) {
                shredT += .011;
                if (shredT >= 1) {
                    shredT = -1;
                    system.undoLastSentMessage();
                    toast("Last message shredded & undone!");
                }
            }
            if (burnT >= 0) {
                burnT += .015;
                if (burnT >= 1) {
                    burnT = -1;
                    system.removeOldestFavorite();
                    toast("Oldest pin burned to ashes!");
                }
            }
            if (toastLife > 0) toastLife--;
            repaint();
        }

        // ---------- actions ----------
        void activate(String id) {
            switch (id) {
                case "type" -> openSend();
                case "shred" -> { if (system.getCurrentUser().getSentMessages().isEmpty()) toast("Nothing left to undo!"); else shredT = 0; }
                case "folders" -> openInbox();
                case "cork" -> openCork();
                case "book" -> open("Suspect Notebook", new Notebook(), 780, 620);
                case "tray" -> openOutbox();
                case "badge" -> {
                    loopTimer.stop();
                    system.logout();
                    onLogout.run();
                }
            }
        }

        void open(String title, JComponent body, int w, int h) {
            overlay.removeAll();
            Card sheet = new Card(new BorderLayout(0, 12)); sheet.setPreferredSize(new Dimension(w, h));
            JPanel bar = new JPanel(new BorderLayout()); bar.setOpaque(false);
            Btn x = new Btn("Close", BTN2); x.addActionListener(e -> overlay.setVisible(false));
            bar.add(label(title, 20, true, ACC), BorderLayout.CENTER); bar.add(x, BorderLayout.EAST);
            sheet.add(bar, BorderLayout.NORTH); sheet.add(body, BorderLayout.CENTER);
            overlay.add(sheet); overlay.setVisible(true); overlay.revalidate(); overlay.repaint();
        }

        JPanel msgCard(Avatar av, String title, String text, String time, JComponent action, Color c, boolean tab) {
            PaperCard p = new PaperCard(c, tab);
            JPanel av0 = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)); av0.setOpaque(false); av0.add(new AvatarPanel(av, 54));
            JPanel mid = col();
            mid.add(label(title, 14, true, DARKRED)); mid.add(Box.createVerticalStrut(3));
            mid.add(label("<html><div style='width:360px'>" + esc(text) + "</div></html>", 14, false, INK)); mid.add(Box.createVerticalStrut(3));
            mid.add(label(time, 11, false, new Color(0x7A6A55)));
            p.add(av0, BorderLayout.WEST); p.add(mid, BorderLayout.CENTER);
            if (action != null) { JPanel east = new JPanel(new GridBagLayout()); east.setOpaque(false); east.add(action); p.add(east, BorderLayout.EAST); }
            p.setAlignmentX(0f); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
            return p;
        }
        void fillList(JPanel list, List<JPanel> cards) {
            list.removeAll();
            for (JPanel c : cards) { list.add(c); list.add(Box.createVerticalStrut(10)); }
            list.revalidate(); list.repaint();
        }

        // 1. Typewriter -> Send
        void openSend() {
            JPanel b = col(); JTextField to = field();
            JTextArea ta = new JTextArea(9, 30); ta.setLineWrap(true); ta.setWrapStyleWord(true);
            ta.setBackground(PAPER); ta.setForeground(INK); ta.setCaretColor(RED); ta.setFont(mono(16)); ta.setBorder(new EmptyBorder(10, 12, 10, 12));
            JScrollPane sp = new JScrollPane(ta); sp.setBorder(new LineBorder(new Color(0x8A7A5E), 1, true)); sp.setAlignmentX(0f);
            JLabel err = label(" ", 12, false, new Color(0xFF8A7A));
            Btn send = new Btn("Seal & Send", RED); send.setAlignmentX(0f);
            b.add(label("Recipient ID", 12, false, MUTED)); b.add(to); b.add(Box.createVerticalStrut(12));
            b.add(label("Type your secret message", 12, false, MUTED)); b.add(sp); b.add(Box.createVerticalStrut(6)); b.add(err);
            b.add(Box.createVerticalStrut(8)); b.add(send);
            send.addActionListener(e -> {
                try {
                    system.sendMessage(to.getText(), ta.getText());
                    overlay.setVisible(false); sendT = 0;
                } catch (IllegalArgumentException ex) {
                    err.setText(ex.getMessage());
                }
            });
            open("Typewriter: Secret Message", b, 640, 570);
        }

        // 2. Folders -> Inbox
        void openInbox() {
            JComboBox<String> filter = new JComboBox<>();
            filter.addItem("All senders");
            for (Map.Entry<String, Integer> c : system.getContactsList()) filter.addItem(c.getKey());
            filter.addItem("Anonymous only");
            filter.setFont(font(Font.PLAIN, 14)); filter.setPreferredSize(new Dimension(220, 36));
            JPanel list = col(); Runnable[] refresh = new Runnable[1];
            refresh[0] = () -> {
                String f = (String) filter.getSelectedItem();
                List<Message> msgs;
                if ("All senders".equals(f)) msgs = system.getReceivedMessages();
                else if ("Anonymous only".equals(f)) msgs = system.getAnonymousReceivedMessages();
                else msgs = system.getReceivedMessagesFrom(f);

                List<JPanel> cards = new ArrayList<>();
                for (Message m : msgs) {
                    boolean known = isContact(m.getSenderId());
                    boolean alreadyFav = system.isFavorite(m);
                    Btn pin = new Btn(alreadyFav ? "Pinned" : "Pin to Board", ACC);
                    if (alreadyFav) pin.setEnabled(false);
                    pin.addActionListener(e -> {
                        if (system.addToFavorites(m)) {
                            pin.setText("Pinned"); pin.setEnabled(false); toast("Pinned to the corkboard!");
                        }
                    });
                    cards.add(msgCard(avatarFor(m.getSenderId()), known ? m.getSenderId() : "Anonymous sender", m.getContent(), m.getTimestamp(), pin, MANILLA, true));
                }
                if (cards.isEmpty()) {
                    list.removeAll();
                    list.add(label("No dossiers match this filter.", 15, false, MUTED));
                    list.revalidate(); list.repaint();
                } else {
                    fillList(list, cards);
                }
            };
            filter.addActionListener(e -> refresh[0].run());
            refresh[0].run();
            JPanel b = new JPanel(new BorderLayout(0, 10)); b.setOpaque(false);
            b.add(row(label("Filter by sender:", 13, false, MUTED), filter), BorderLayout.NORTH); b.add(scroll(list), BorderLayout.CENTER);
            open("TOP SECRET Dossiers", b, 800, 620);
        }

        // 6. Tray -> Outbox
        void openOutbox() {
            JPanel list = col(); List<JPanel> cards = new ArrayList<>();
            for (Message m : system.getSentMessagesLatestFirst()) {
                cards.add(msgCard(avatarFor(m.getReceiverId()), "To: " + m.getReceiverId(), m.getContent(), m.getTimestamp(), null, PAPER, false));
            }
            if (cards.isEmpty()) list.add(label("The outbox is empty.", 15, false, MUTED)); else fillList(list, cards);
            open("Outbox (latest first)", scroll(list), 740, 560);
        }

        // 4. Corkboard -> Favorites
        static class Sticky extends JPanel {
            final Color c;
            Sticky(Color c) { super(new BorderLayout(0, 4)); this.c = c; setOpaque(false); setBorder(new EmptyBorder(24, 12, 12, 12)); setPreferredSize(new Dimension(170, 160)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
                fill(g2, new Rectangle2D.Double(5, 6, getWidth() - 10, getHeight() - 8), new Color(0, 0, 0, 70));
                fill(g2, new Rectangle2D.Double(2, 2, getWidth() - 8, getHeight() - 8), c);
                fill(g2, oval(getWidth() / 2.0 - 8, 4, 16, 16), RED); fill(g2, oval(getWidth() / 2.0 - 4, 7, 5, 5), new Color(255, 255, 255, 150));
                g2.dispose(); super.paintComponent(g);
            }
        }
        void openCork() {
            Color cork = new Color(0xB98B5A);
            JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16)) {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(cork); g.fillRect(0, 0, getWidth(), getHeight());
                    Random rd = new Random(3); g.setColor(new Color(120, 80, 40, 110));
                    for (int i = 0; i < 160; i++) g.fillOval(rd.nextInt(Math.max(1, getWidth())), rd.nextInt(Math.max(1, getHeight())), 3, 3);
                }
            };
            grid.setBorder(new EmptyBorder(22, 22, 22, 22));
            Color[] nc = {new Color(0xFFE680), new Color(0xFF9EC0), new Color(0x9ED8FF), new Color(0xB6F0A0)};
            int i = 0;
            for (Message m : system.getFavoriteMessages()) {
                Sticky s = new Sticky(nc[i++ % 4]);
                String senderLabel = isContact(m.getSenderId()) ? m.getSenderId() : "Anonymous";
                s.add(label("<html><div style='width:130px'>" + esc(m.getContent()) + "</div></html>", 13, false, INK), BorderLayout.CENTER);
                s.add(label(senderLabel + " - " + m.getTimestamp(), 10, false, new Color(0x5A4B3C)), BorderLayout.SOUTH);
                grid.add(s);
            }
            JPanel wrap = new JPanel(new BorderLayout()); wrap.setBackground(cork); wrap.add(grid, BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(wrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            sp.setBorder(new LineBorder(new Color(0x4A2E1A), 6)); sp.getViewport().setBackground(cork);
            Btn burn = new Btn("Burn / Remove Oldest Pin", ORANGE);
            burn.addActionListener(e -> {
                if (system.getFavoriteMessages().isEmpty()) { toast("No pins left to burn!"); overlay.setVisible(false); return; }
                overlay.setVisible(false); burnT = 0;
            });
            JPanel b = new JPanel(new BorderLayout(0, 10)); b.setOpaque(false);
            b.add(row(burn), BorderLayout.NORTH); b.add(sp, BorderLayout.CENTER);
            open("Corkboard: Pinned Favorites", b, 700, 560);
        }

        // 5. Notebook -> Contacts (page-flip)
        static class FlipPane extends JPanel {
            double t = -1; Runnable mid;
            FlipPane() { setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); setOpaque(false); setBorder(new EmptyBorder(14, 50, 14, 24)); }
            void flip(Runnable swap) {
                if (t >= 0) { swap.run(); return; }
                mid = swap; t = 0;
                new Timer(25, e -> {
                    t += .08;
                    if (mid != null && t >= .5) { mid.run(); mid = null; }
                    if (t >= 1) { t = -1; ((Timer) e.getSource()).stop(); }
                    repaint();
                }).start();
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
                fill(g2, rr(0, 0, getWidth(), getHeight(), 14), PAPER);
                g2.setColor(new Color(0x9DB7D5)); for (int y = 40; y < getHeight(); y += 28) g2.drawLine(8, y, getWidth() - 8, y);
                g2.setColor(new Color(0xD66A6A)); g2.drawLine(40, 0, 40, getHeight());
                g2.setColor(new Color(0x3B2A1E)); for (int y = 30; y < getHeight() - 20; y += 60) g2.fillOval(14, y, 12, 12);
                g2.dispose();
            }
            @Override public void paint(Graphics g) {
                if (t < 0) { super.paint(g); return; }
                Graphics2D g2 = (Graphics2D) g.create();
                double sx = Math.max(.03, Math.abs(Math.cos(Math.PI * t)));
                g2.scale(sx, 1); super.paint(g2); g2.dispose();
                g.setColor(new Color(0, 0, 0, (int) ((1 - sx) * 120))); g.fillRect(0, 0, (int) (getWidth() * sx), getHeight());
            }
        }
        static class StampView extends JPanel {
            double t = 1;
            StampView() { setOpaque(false); }
            void start() { t = 0; new Timer(20, e -> { t += .07; if (t >= 1) { t = 1; ((Timer) e.getSource()).stop(); } repaint(); }).start(); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
                fill(g2, rr(0, 0, getWidth(), getHeight(), 14), PAPER);
                double s = 1 + (1 - clamp(t)) * 1.8;
                g2.translate(getWidth() / 2.0, getHeight() / 2.0); g2.rotate(Math.toRadians(-12)); g2.scale(s, s);
                g2.setComposite(AlphaComposite.SrcOver.derive((float) clamp(t * 1.5)));
                g2.setFont(new Font("Georgia", Font.BOLD, 54)); FontMetrics fm = g2.getFontMetrics(); int w = fm.stringWidth("NOT FOUND");
                line(g2, rr(-w / 2.0 - 18, -fm.getAscent() + 4, w + 36, fm.getHeight() + 6, 12), RED, 6f);
                line(g2, rr(-w / 2.0 - 10, -fm.getAscent() + 12, w + 20, fm.getHeight() - 10, 8), RED, 2f);
                g2.setColor(RED); g2.drawString("NOT FOUND", -w / 2, fm.getAscent() / 2 + 6);
                g2.dispose();
            }
        }

        class Notebook extends JPanel {
            final int PER = 3; int page = 0;
            final FlipPane pane = new FlipPane(); final StampView stamp = new StampView();
            final CardLayout cl = new CardLayout(); final JPanel center = new JPanel(cl);
            final JLabel pg = label(" ", 13, true, MUTED);
            final JLabel err = label(" ", 12, false, new Color(0xFF8A7A));
            List<Map.Entry<String, Integer>> displayedContacts = system.getContactsList();
            Notebook() {
                super(new BorderLayout(0, 10)); setOpaque(false);
                JTextField search = field(); search.setPreferredSize(new Dimension(170, 36));
                JTextField addId = field(); addId.setPreferredSize(new Dimension(170, 36));
                Btn searchBtn = new Btn("Search", BTN2), addBtn = new Btn("Add Contact", ACC), sortBtn = new Btn("Sort by Most Messages", BTN2);
                JPanel top = col(); top.add(row(search, searchBtn)); top.add(Box.createVerticalStrut(6)); top.add(row(addId, addBtn, sortBtn)); top.add(Box.createVerticalStrut(4)); top.add(err);
                center.setOpaque(false); center.add(pane, "pages"); center.add(stamp, "stamp");
                Btn prev = new Btn("< Prev", BTN2), next = new Btn("Next >", BTN2);
                JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0)); nav.setOpaque(false); nav.add(prev); nav.add(pg); nav.add(next);
                add(top, BorderLayout.NORTH); add(center, BorderLayout.CENTER); add(nav, BorderLayout.SOUTH);
                render();
                prev.addActionListener(e -> { if (page > 0) flipTo(page - 1); });
                next.addActionListener(e -> { if ((page + 1) * PER < displayedContacts.size()) flipTo(page + 1); });
                searchBtn.addActionListener(e -> {
                    err.setText(" ");
                    String q = search.getText().trim();
                    if (!system.hasContact(q)) {
                        cl.show(center, "stamp"); stamp.start();
                        Timer back = new Timer(1800, ev -> cl.show(center, "pages")); back.setRepeats(false); back.start();
                    } else {
                        int idx = 0;
                        for (int i = 0; i < displayedContacts.size(); i++) {
                            if (displayedContacts.get(i).getKey().equals(q)) { idx = i; break; }
                        }
                        cl.show(center, "pages"); flipTo(idx / PER); toast("Suspect found: " + q);
                    }
                });
                addBtn.addActionListener(e -> {
                    String id = addId.getText().trim();
                    try {
                        system.addContact(id);
                        err.setText(" ");
                        displayedContacts = system.getContactsList();
                        addId.setText("");
                        int idx = 0;
                        for (int i = 0; i < displayedContacts.size(); i++) {
                            if (displayedContacts.get(i).getKey().equals(id)) { idx = i; break; }
                        }
                        flipTo(idx / PER);
                        toast(id + " added to the notebook!");
                    } catch (IllegalArgumentException ex) {
                        err.setText(ex.getMessage());
                        toast(ex.getMessage());
                    }
                });
                sortBtn.addActionListener(e -> {
                    err.setText(" ");
                    displayedContacts = system.getContactsSortedByMessageCount();
                    flipTo(0); toast("Sorted by most messages!");
                });
            }
            void flipTo(int p) { cl.show(center, "pages"); pane.flip(() -> { page = p; render(); }); }
            void render() {
                int pages = Math.max(1, (displayedContacts.size() + PER - 1) / PER); page = Math.min(page, pages - 1);
                pane.removeAll();
                for (int i = page * PER; i < Math.min(displayedContacts.size(), (page + 1) * PER); i++) {
                    Map.Entry<String, Integer> c = displayedContacts.get(i);
                    String contactId = c.getKey();
                    int msgCount = c.getValue();
                    Avatar av = avatarFor(contactId);
                    JPanel r = new JPanel(new BorderLayout(14, 0)); r.setOpaque(false);
                    r.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(0xB9A985)), new EmptyBorder(10, 0, 10, 0)));
                    JPanel mid = col(); mid.add(label("@" + contactId, 16, true, INK)); mid.add(label(msgCount + " messages  -  " + av.label, 12, false, new Color(0x7A6A55)));
                    Btn rm = new Btn("Remove", RED); JPanel east = new JPanel(new GridBagLayout()); east.setOpaque(false); east.add(rm);
                    rm.addActionListener(e -> {
                        system.removeContact(contactId);
                        displayedContacts.remove(c);
                        render(); toast(contactId + " removed.");
                    });
                    r.add(new AvatarPanel(av, 56), BorderLayout.WEST); r.add(mid, BorderLayout.CENTER); r.add(east, BorderLayout.EAST);
                    r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86)); r.setAlignmentX(0f); pane.add(r);
                }
                pane.add(Box.createVerticalGlue()); pg.setText("Page " + (page + 1) + " / " + pages);
                pane.revalidate(); pane.repaint();
            }
        }

        // ---------- scene painting ----------
        BufferedImage renderBg(int W, int H) {
            BufferedImage im = new BufferedImage(Math.max(1, W), Math.max(1, H), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = im.createGraphics(); aa(g);
            int dy = (int) (H * .30);
            g.setPaint(new GradientPaint(0, 0, new Color(0x2E2833), 0, dy, new Color(0x1B1820))); g.fillRect(0, 0, W, dy);
            g.setColor(new Color(255, 255, 255, 10)); for (int x = 0; x < W; x += 36) g.fillRect(x, 0, 14, dy);   // wallpaper stripes
            g.setPaint(new GradientPaint(0, dy, new Color(0x5E3B22), 0, H, new Color(0x34200F))); g.fillRect(0, dy, W, H - dy);
            Random rd = new Random(5);
            for (int i = 0; i < 90; i++) {
                double y0 = dy + 6 + i * (H - dy) / 90.0, ph = rd.nextDouble() * 6;
                Path2D.Double p = new Path2D.Double(); p.moveTo(0, y0);
                for (int x = 0; x <= W; x += 40) p.lineTo(x, y0 + Math.sin(x * .008 + ph) * 3);
                line(g, p, rd.nextBoolean() ? new Color(0, 0, 0, 45) : new Color(255, 190, 130, 14), 1.4f);
            }
            g.setPaint(new GradientPaint(0, dy - 6, new Color(0, 0, 0, 160), 0, dy + 26, new Color(0, 0, 0, 0))); g.fillRect(0, dy - 6, W, 32);
            g.setColor(new Color(0xC08A52)); g.fillRect(0, dy - 3, W, 4);
            g.dispose(); return im;
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            int W = getWidth(), H = getHeight();
            if (bg == null || bg.getWidth() != W || bg.getHeight() != H) bg = renderBg(W, H);
            g.drawImage(bg, 0, 0, null);
            for (Prop p : props) {
                Rectangle r = p.r(W, H);
                switch (p.id()) {
                    case "cork" -> cork(g, r); case "tray" -> tray(g, r); case "book" -> book(g, r);
                    case "type" -> typewriter(g, r); case "folders" -> folders(g, r); case "shred" -> shredder(g, r); case "badge" -> badge(g, r);
                }
            }
            drawSend(g, W, H);
            light(g, W, H); dust(g, W, H);
            if (hover != null && !busy()) hoverLabel(g, hover.r(W, H), hover.label());
            g.dispose();
        }
        @Override protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            if (toastLife <= 0) return;
            Graphics2D g2 = (Graphics2D) g.create(); aa(g2);
            g2.setFont(font(Font.BOLD, 16)); FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(toastText) + 44, x = (getWidth() - w) / 2, y = getHeight() - 84;
            g2.setComposite(AlphaComposite.SrcOver.derive((float) Math.min(1, toastLife / 20.0)));
            fill(g2, rr(x, y, w, 38, 20), ACC); g2.setColor(INK); g2.drawString(toastText, x + 22, y + 25); g2.dispose();
        }

        void hoverLabel(Graphics2D g, Rectangle r, String text) {
            line(g, rr(r.x - 6, r.y - 6, r.width + 12, r.height + 12, 18), new Color(255, 214, 120, (int) (110 + 60 * Math.sin(tick * .15))), 3f);
            g.setFont(font(Font.BOLD, 13)); FontMetrics fm = g.getFontMetrics(); int w = fm.stringWidth(text) + 26;
            int x = (int) r.getCenterX() - w / 2, y = r.y + r.height + 10;
            fill(g, rr(x, y, w, 26, 14), new Color(20, 14, 8, 230)); line(g, rr(x, y, w, 26, 14), ACC, 1.2f);
            g.setColor(ACC); g.drawString(text, x + 13, y + 18);
        }

        void light(Graphics2D g, int W, int H) {
            double cx = W * .5;
            Path2D.Double cone = new Path2D.Double();
            cone.moveTo(cx - W * .05, 0); cone.lineTo(cx + W * .05, 0); cone.lineTo(cx + W * .45, H); cone.lineTo(cx - W * .45, H); cone.closePath();
            g.setPaint(new LinearGradientPaint(0, 0, 0, H, new float[]{0f, 1f}, new Color[]{new Color(255, 220, 150, 70), new Color(255, 200, 120, 16)}));
            g.fill(cone);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, H * .62), (float) (Math.max(W, H) * .75), new float[]{.35f, 1f},
                    new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 225)}));
            g.fillRect(0, 0, W, H);
            fill(g, rr(cx - W * .05, -10, W * .1, 20, 16), new Color(0xFFE9B0));
        }
        void dust(Graphics2D g, int W, int H) {
            for (double[] m : motes) {
                double x = m[0] * W, y = m[1] * H, half = W * .05 + W * .40 * (y / H);
                if (Math.abs(x - W * .5) > half) continue;
                int a = (int) (40 + 70 * Math.abs(Math.sin(m[4] + tick * .05)));
                fill(g, oval(x, y, 2.6, 2.6), new Color(255, 232, 180, a));
            }
        }

        // ---------- props ----------
        void shadow(Graphics2D g, Rectangle r) { fill(g, rr(r.x + 8, r.y + 10, r.width, r.height, 20), new Color(0, 0, 0, 90)); }

        void cork(Graphics2D g, Rectangle r) {
            fill(g, rr(r.x - 8, r.y - 8, r.width + 16, r.height + 16, 10), new Color(0x4A2E1A));
            fill(g, new Rectangle(r.x, r.y, r.width, r.height), new Color(0xB98B5A));
            Random rd = new Random(7); g.setColor(new Color(120, 80, 40, 110));
            for (int i = 0; i < 80; i++) g.fillOval(r.x + rd.nextInt(Math.max(1, r.width)), r.y + rd.nextInt(Math.max(1, r.height)), 3, 3);
            Color[] nc = {new Color(0xFFE680), new Color(0xFF9EC0), new Color(0x9ED8FF), new Color(0xB6F0A0)};
            double cw = r.width / 3.0, ch = r.height / 2.0;
            for (int i = 0; i < Math.min(6, system.getFavoriteMessages().size()); i++) {
                Graphics2D n = (Graphics2D) g.create();
                double cx = r.x + cw * (i % 3) + cw / 2, cy = r.y + ch * (i / 3) + ch / 2, nw = cw * .74, nh = ch * .72;
                n.rotate(Math.toRadians((i * 37 % 11) - 5), cx, cy);
                fill(n, new Rectangle2D.Double(cx - nw / 2 + 3, cy - nh / 2 + 4, nw, nh), new Color(0, 0, 0, 60));
                fill(n, new Rectangle2D.Double(cx - nw / 2, cy - nh / 2, nw, nh), nc[i % 4]);
                n.setColor(new Color(0, 0, 0, 70));
                for (int k = 0; k < 3; k++) n.fillRect((int) (cx - nw / 2 + 6), (int) (cy - nh / 2 + 14 + k * 9), (int) (nw - 12 - k * 8), 2);
                fill(n, oval(cx - 5, cy - nh / 2 + 2, 10, 10), RED);
                if (i == 0 && burnT >= 0) {   // burning animation on the oldest pin
                    double bh = nh * burnT;
                    fill(n, new Rectangle2D.Double(cx - nw / 2, cy + nh / 2 - bh, nw, bh), new Color(25, 18, 12, 230));
                    for (int k = 0; k < 6; k++) {
                        double fx = cx - nw / 2 + nw * (k + .5) / 6, fh = (nh * .35 + 8) * (.7 + .3 * Math.sin(tick * .6 + k * 1.7));
                        double base = cy + nh / 2 - bh;
                        Path2D.Double f = new Path2D.Double(); f.moveTo(fx - 8, base + 4); f.quadTo(fx - 3, base - fh * .5, fx, base - fh); f.quadTo(fx + 3, base - fh * .5, fx + 8, base + 4); f.closePath();
                        fill(n, f, new Color(255, 120, 30, 230));
                        Path2D.Double f2 = new Path2D.Double(); f2.moveTo(fx - 4, base + 4); f2.quadTo(fx, base - fh * .4, fx, base - fh * .6); f2.quadTo(fx + 1, base - fh * .3, fx + 4, base + 4); f2.closePath();
                        fill(n, f2, new Color(255, 225, 90, 235));
                    }
                }
                n.dispose();
            }
        }

        void tray(Graphics2D g, Rectangle r) {
            shadow(g, r);
            fill(g, rr(r.x, r.y + r.height * .25, r.width, r.height * .75, 14), new Color(0x3B3F46));
            fill(g, rr(r.x + 6, r.y + r.height * .3, r.width - 12, r.height * .55, 10), new Color(0x24272C));
            for (int k = 0; k < Math.min(4, system.getCurrentUser().getSentMessages().size()); k++) {
                Graphics2D p = (Graphics2D) g.create(); p.rotate(Math.toRadians(k * 3 - 4), r.getCenterX(), r.getCenterY());
                fill(p, rr(r.x + 16 + k * 5, r.y + 4 + (3 - k) * 3, r.width - 40, r.height * .6, 4), k % 2 == 0 ? PAPER : new Color(0xE6DCC3));
                p.setColor(new Color(0, 0, 0, 50)); p.fillRect(r.x + 28 + k * 5, r.y + 18 + (3 - k) * 3, r.width - 70, 2); p.dispose();
            }
            fill(g, rr(r.x, r.y + r.height * .55, r.width, r.height * .45, 14), new Color(0x4A4F57));
            g.setFont(new Font("Georgia", Font.BOLD, Math.max(12, r.height / 6))); g.setColor(ACC);
            g.drawString("OUTBOX", r.x + (r.width - g.getFontMetrics().stringWidth("OUTBOX")) / 2, r.y + (int) (r.height * .84));
        }

        void book(Graphics2D g, Rectangle r) {
            shadow(g, r);
            fill(g, rr(r.x, r.y, r.width, r.height, 16), new Color(0x4B2E1E));
            fill(g, rr(r.x, r.y, r.width * .09, r.height, 12), new Color(0x2E1B10));
            Graphics2D s = (Graphics2D) g.create(); s.setColor(new Color(232, 176, 74, 150));
            s.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 5}, 0));
            s.draw(rr(r.x + r.width * .14, r.y + 10, r.width * .8, r.height - 20, 8)); s.dispose();
            fill(g, new Rectangle2D.Double(r.x + r.width * .78, r.y, r.width * .1, r.height), new Color(0x2E1B10));
            fill(g, rr(r.x + r.width * .76, r.y + r.height * .46, r.width * .14, r.height * .08, 4), ACC);
            g.setFont(new Font("Georgia", Font.BOLD, Math.max(12, r.width / 8))); g.setColor(ACC);
            String t = "SUSPECTS"; g.drawString(t, r.x + (int) (r.width * .12) + (int) ((r.width * .62 - g.getFontMetrics().stringWidth(t)) / 2), r.y + r.height / 3);
            double cx = r.x + r.width * .43, cy = r.y + r.height * .62;
            line(g, oval(cx - 22, cy - 22, 44, 44), ACC, 4f); line(g, new Line2D.Double(cx + 16, cy + 16, cx + 36, cy + 38), ACC, 6f);
        }

        void typewriter(Graphics2D g, Rectangle r) {
            double bx = r.x, bw = r.width * .72, by = r.y + r.height * .32, bh = r.height * .62;
            fill(g, rr(bx + 8, by + 10, bw, bh, 22), new Color(0, 0, 0, 100));
            Graphics2D p = (Graphics2D) g.create(); p.rotate(Math.toRadians(-2), bx + bw / 2, by);
            fill(p, new Rectangle2D.Double(bx + bw * .2, r.y, bw * .55, r.height * .52), PAPER);
            p.setColor(new Color(0, 0, 0, 80)); for (int k = 0; k < 5; k++) p.fillRect((int) (bx + bw * .26), r.y + 12 + k * 11, (int) (bw * .4 - k * 6), 2);
            p.dispose();
            fill(g, rr(bx, by, bw, bh, 22), new Color(0x262A30)); line(g, rr(bx, by, bw, bh, 22), new Color(0x4A505A), 2f);
            fill(g, rr(bx - 8, by - 8, bw + 16, 16, 8), new Color(0x15171B));
            fill(g, oval(bx - 14, by - 10, 20, 20), ACC); fill(g, oval(bx + bw - 6, by - 10, 20, 20), ACC);
            double kd = bh * .13;
            for (int row = 0; row < 3; row++) for (int c = 0; c < 8 - row; c++) {
                double kx = bx + bw * .08 + c * (bw * .84 / 8) + row * 8, ky = by + bh * .26 + row * bh * .2;
                fill(g, oval(kx, ky, kd, kd), PAPER); line(g, oval(kx, ky, kd, kd), new Color(0x555B66), 2f);
            }
            fill(g, rr(bx + bw * .22, by + bh * .84, bw * .56, bh * .1, 8), PAPER);
            if (sendT < 0) envelope(g, r.x + r.width * .84, r.y + r.height * .64, r.width * .34, r.height * .22, -.2, 1, 1);
        }

        void folders(Graphics2D g, Rectangle r) {
            Color[] cs = {new Color(0xCFAA6C), new Color(0xD9B77E), new Color(0xE2C28E)};
            for (int k = 0; k < 3; k++) {
                Graphics2D f = (Graphics2D) g.create(); f.rotate(Math.toRadians((k - 1) * 5), r.getCenterX(), r.getCenterY());
                double x = r.x + k * 4, y = r.y + k * 8, w = r.width * .92, h = r.height * .8;
                fill(f, rr(x + 6, y + 8, w, h, 10), new Color(0, 0, 0, 80));
                fill(f, rr(x, y, w * .4, 24, 8), cs[k].darker()); fill(f, rr(x, y + 10, w, h - 10, 10), cs[k]);
                if (k == 2) {
                    f.rotate(Math.toRadians(-10), x + w / 2, y + h / 2);
                    f.setFont(new Font("Georgia", Font.BOLD, Math.max(12, r.width / 9))); FontMetrics fm = f.getFontMetrics(); int tw = fm.stringWidth("TOP SECRET");
                    line(f, rr(x + w / 2 - tw / 2.0 - 8, y + h / 2 - 20, tw + 16, 34, 6), RED, 3f);
                    f.setColor(RED); f.drawString("TOP SECRET", (int) (x + w / 2 - tw / 2.0), (int) (y + h / 2 + 4));
                }
                f.dispose();
            }
            fill(g, oval(r.x + r.width * .8, r.y - 8, 28, 28), RED);
            g.setFont(font(Font.BOLD, 14)); g.setColor(Color.WHITE); String n = String.valueOf(system.getCurrentUser().getReceivedMessages().size());
            g.drawString(n, (int) (r.x + r.width * .8 + 14 - g.getFontMetrics().stringWidth(n) / 2.0), r.y + 12);
        }

        void shredder(Graphics2D g0, Rectangle r) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            if (shredT >= 0) g.translate(Math.sin(tick * 2.2) * 1.5, 0);
            double hy = r.y + r.height * .08, hh = r.height * .26, slotY = hy + hh * .42;
            double binTop = hy + hh - 4, binH = r.y + r.height - binTop;
            fill(g, rr(r.x + 8, r.y + 10, r.width, r.height, 16), new Color(0, 0, 0, 90));
            fill(g, rr(r.x + r.width * .05, binTop, r.width * .9, binH, 12), new Color(0x30343A));
            fill(g, rr(r.x + r.width * .1, binTop + 8, r.width * .8, binH - 16, 8), new Color(0x1B1E22));
            Graphics2D c = (Graphics2D) g.create();   // paper strips live inside the bin
            c.clip(new Rectangle2D.Double(r.x + r.width * .1, binTop + 8, r.width * .8, binH - 16));
            double pw = r.width * .7, ph = r.height * .55, px = r.x + (r.width - pw) / 2, len = r.height * .14, sw = pw / 12;
            Random rd = new Random(5);
            for (int i = 0; i < 14; i++) {   // heap from earlier shredding
                Graphics2D s = (Graphics2D) c.create(); double sx = r.x + r.width * .15 + rd.nextDouble() * r.width * .6, sy = r.y + r.height - 26 - rd.nextDouble() * 14;
                s.rotate(rd.nextDouble() * 2, sx, sy); fill(s, new Rectangle2D.Double(sx, sy, sw * .8, len * .8), new Color(244, 236, 216, 190)); s.dispose();
            }
            if (shredT >= 0) for (int i = 0; i < 12; i++) {
                double fall = clamp((shredT - (.15 + i * .045)) / .35);
                if (fall <= 0) continue;
                double y = binTop + 8 + fall * (binH - len - 22);
                fill(c, new Rectangle2D.Double(px + i * sw, y, sw * .8, len), new Color(244, 236, 216, 230));
            }
            c.dispose();
            fill(g, rr(r.x, hy, r.width, hh, 14), new Color(0x4A4F57)); line(g, rr(r.x, hy, r.width, hh, 14), new Color(0x6A707A), 2f);
            fill(g, rr(r.x + r.width * .1, slotY, r.width * .8, hh * .16, 4), new Color(0x0B0C0E));
            fill(g, oval(r.x + r.width * .82, hy + hh * .72, 9, 9), shredT >= 0 && ((int) (tick / 4)) % 2 == 0 ? new Color(0xFF4B3A) : new Color(0x3DDC84));
            if (shredT >= 0) {   // paper feeding into the slot
                double d = clamp(shredT / .7), top = slotY - 1.3 * ph * (1 - d);
                Graphics2D pc = (Graphics2D) g.create(); pc.clip(new Rectangle2D.Double(r.x - 30, r.y - r.height, r.width + 60, slotY - (r.y - r.height)));
                fill(pc, new Rectangle2D.Double(px, top, pw, ph), PAPER);
                pc.setColor(new Color(0, 0, 0, 70)); for (int k = 0; k < 5; k++) pc.fillRect((int) px + 6, (int) top + 10 + k * 10, (int) pw - 12 - k * 5, 2);
                pc.dispose();
            }
            g.dispose();
        }

        void badge(Graphics2D g, Rectangle r) {
            fill(g, rr(r.x + 4, r.y + 5, r.width, r.height, 12), new Color(0, 0, 0, 90));
            g.setPaint(new GradientPaint(0, r.y, new Color(0xE4C06A), 0, r.y + r.height, new Color(0xA67F2E))); g.fill(rr(r.x, r.y, r.width, r.height, 12));
            AvatarArt.drawAt(g, myAvatar, r.x + 6, r.y + 4, r.height - 8);
            g.setFont(new Font("Georgia", Font.BOLD, Math.max(11, r.height / 3))); g.setColor(INK);
            g.drawString("AGENT @" + userId, r.x + r.height + 4, r.y + r.height / 2 + 5);
        }

        static void envelope(Graphics2D g, double cx, double cy, double w, double h, double ang, double flap, double seal) {
            Graphics2D e = (Graphics2D) g.create(); aa(e); e.translate(cx, cy); e.rotate(ang);
            fill(e, new Rectangle2D.Double(-w / 2 + 4, -h / 2 + 5, w, h), new Color(0, 0, 0, 90));
            fill(e, new Rectangle2D.Double(-w / 2, -h / 2, w, h), new Color(0xEADFC4));
            line(e, new Line2D.Double(-w / 2, h / 2, 0, h * .05), new Color(0xB9A985), 1.5f); line(e, new Line2D.Double(w / 2, h / 2, 0, h * .05), new Color(0xB9A985), 1.5f);
            double apex = -h / 2 + (flap * 2 - 1) * h * .55;
            Path2D.Double t = new Path2D.Double(); t.moveTo(-w / 2, -h / 2); t.lineTo(w / 2, -h / 2); t.lineTo(0, apex); t.closePath();
            fill(e, t, new Color(0xDDD0AE)); line(e, t, new Color(0xB9A985), 1.5f);
            if (seal > .01) {
                double rad = h * .2 * seal;
                fill(e, oval(-rad, apex - rad, rad * 2, rad * 2), RED); line(e, oval(-rad * .65, apex - rad * .65, rad * 1.3, rad * 1.3), new Color(0xE05A4F), 1.5f);
            }
            e.dispose();
        }

        void drawSend(Graphics2D g, int W, int H) {   // seal with red wax, then fly off the desk
            if (sendT < 0) return;
            Rectangle r = rect("type"); double p = sendT, w = r.width * .52, h = r.height * .34;
            double sx = r.x + r.width * .62, sy = r.y + r.height * .55, x = sx, y = sy, ang = -.2, sc = 1, seal = 0, flap = Math.min(1, p / .25);
            if (p > .25) { double u = Math.min(1, (p - .25) / .2); seal = easeOutBack(u); sc = 1 + .15 * Math.sin(Math.PI * u); }
            if (p > .45) {
                double u = (p - .45) / .55, e = u * u;
                x = sx + (W + 150 - sx) * e; y = sy + (-150 - sy) * e - Math.sin(u * Math.PI) * 60; ang = -.2 - u * 1.2; sc = 1 - .4 * u;
                for (int k = 1; k <= 6; k++) {
                    double uu = Math.max(0, u - k * .04), ee = uu * uu;
                    fill(g, oval(sx + (W + 150 - sx) * ee - 4, sy + (-150 - sy) * ee - Math.sin(uu * Math.PI) * 60 - 4, 8 - k, 8 - k), new Color(255, 200, 100, 170 - k * 24));
                }
            }
            envelope(g, x, y, w * sc, h * sc, ang, flap, seal);
        }
    }

    // ===================== WINDOW =====================
    final SarahaSystem system = new SarahaSystem();
    final CardLayout root = new CardLayout();
    final JPanel rootPanel = new JPanel(root);
    DeskPanel desk;

    SarahaDetectiveDesk() {
        super("Modified Saraha - The Detective's Desk");
        FileManager.loadAll(system);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1280, 800); setMinimumSize(new Dimension(1100, 720)); setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                FileManager.saveAll(system);
            }
        });
        rootPanel.add(new AuthPanel(system, this::openDesk), "auth"); setContentPane(rootPanel);
    }
    void openDesk() {
        if (desk != null) rootPanel.remove(desk);
        desk = new DeskPanel(system, () -> root.show(rootPanel, "auth"));
        rootPanel.add(desk, "desk"); root.show(rootPanel, "desk");
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        UIManager.put("ScrollBar.thumb", BTN2); UIManager.put("ScrollBar.track", PANEL);
        UIManager.put("ScrollBar.thumbShadow", BTN2); UIManager.put("ScrollBar.thumbHighlight", BTN2);
        UIManager.put("ComboBox.background", FIELD); UIManager.put("ComboBox.foreground", TXT);
        UIManager.put("ComboBox.selectionBackground", ACC); UIManager.put("ComboBox.selectionForeground", INK);
        SwingUtilities.invokeLater(() -> new SarahaDetectiveDesk().setVisible(true));
    }
}
