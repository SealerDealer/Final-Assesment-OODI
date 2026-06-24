// ============================================================
// Class: MainGUI
// GUI Entry Point - Meeting Room Booking System
// Demonstrates: GUI Swing with Event-Driven Programming
// Mirrors CLI exactly: same features, same logic, same data
// ============================================================
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainGUI {

    // ─── Shared system state (same as CLI) ───────────────────
    private static BookingSystem system = new BookingSystem();
    private static User          currentUser = null;

    // ─── Look & Feel colours ─────────────────────────────────
    private static final Color C_BG        = new Color(245, 247, 250);
    private static final Color C_SIDEBAR   = new Color(30,  41,  59);
    private static final Color C_ACCENT    = new Color(59, 130, 246);
    private static final Color C_ACCENT2   = new Color(16, 185, 129);
    private static final Color C_DANGER    = new Color(239, 68,  68);
    private static final Color C_TEXT      = new Color(15,  23,  42);
    private static final Color C_SUBTEXT   = new Color(100, 116, 139);
    private static final Color C_WHITE     = Color.WHITE;
    private static final Color C_ROW_ALT   = new Color(241, 245, 249);
    private static final Font  F_TITLE     = new Font("SansSerif", Font.BOLD,  20);
    private static final Font  F_LABEL     = new Font("SansSerif", Font.BOLD,  13);
    private static final Font  F_BODY      = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font  F_SMALL     = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font  F_MONO      = new Font("Monospaced",Font.PLAIN, 12);

    // ─── Main window ─────────────────────────────────────────
    private JFrame frame;

    // ─── Card layout panels ──────────────────────────────────
    private JPanel      cards;
    private CardLayout  cardLayout;

    // ── Panel names ──────────────────────────────────────────
    private static final String CARD_LOGIN    = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_CUSTOMER = "CUSTOMER";
    private static final String CARD_ADMIN    = "ADMIN";

    // ─────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().init());
    }

    // ─────────────────────────────────────────────────────────
    private void init() {
        if (DataManager.saveFilesExist()) {
            DataManager.loadAll(system);
        }
        frame = new JFrame("Meeting Room Booking System – DRC1213");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DataManager.saveAll(system);
                frame.dispose();
            }
        });
        frame.setSize(960, 680);
        frame.setMinimumSize(new Dimension(820, 580));
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards      = new JPanel(cardLayout);

        cards.add(buildLoginPanel(),    CARD_LOGIN);
        cards.add(buildRegisterPanel(), CARD_REGISTER);
        cards.add(buildCustomerPanel(), CARD_CUSTOMER);
        cards.add(buildAdminPanel(),    CARD_ADMIN);

        frame.setContentPane(cards);
        frame.setVisible(true);
        showCard(CARD_LOGIN);
    }

    private void showCard(String name) { cardLayout.show(cards, name); }

    // =========================================================
    // HELPERS
    // =========================================================
    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(C_WHITE);
        b.setFont(F_LABEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private JTextField makeField() {
        JTextField f = new JTextField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203,213,225)),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        return f;
    }

    private JPasswordField makePassField() {
        JPasswordField f = new JPasswordField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203,213,225)),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        return f;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_LABEL);
        l.setForeground(C_TEXT);
        return l;
    }

    private JLabel makeSubLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_SMALL);
        l.setForeground(C_SUBTEXT);
        return l;
    }

    private JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0,0));
        p.setBackground(C_BG);
        JLabel t = new JLabel(title);
        t.setFont(F_TITLE);
        t.setForeground(C_TEXT);
        t.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));
        p.add(t, BorderLayout.NORTH);
        return p;
    }

    private void showInfo(String msg)    { JOptionPane.showMessageDialog(frame, msg, "Info",    JOptionPane.INFORMATION_MESSAGE); }
    private void showError(String msg)   { JOptionPane.showMessageDialog(frame, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private boolean confirm(String msg)  { return JOptionPane.showConfirmDialog(frame, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION; }

    private boolean isValidDate(String date) {
        if (date == null || !date.matches("\\d{2}-\\d{2}-\\d{4}")) return false;
        String[] parts = date.split("-");
        int day   = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year  = Integer.parseInt(parts[2]);
        if (month < 1 || month > 12) return false;
        if (day   < 1 || day   > 31) return false;
        if (year  < 2020)            return false;
        return true;
    }

    // =========================================================
    // LOGIN PANEL
    // =========================================================
    private JPanel buildLoginPanel() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(C_BG);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(C_WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(40,50,40,50)));
        box.setMaximumSize(new Dimension(420, 999));

        // Banner label
        JLabel banner = new JLabel("<html><center>" +
            "<b>MEETING ROOM BOOKING SYSTEM</b><br>" +
            "<font color='#64748b'>DRC1213 – Object-Oriented Design & Implementation<br>" +
            "Universiti Malaysia Pahang Al-Sultan Abdullah</font>" +
            "</center></html>");
        banner.setFont(F_BODY);
        banner.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(banner);
        box.add(Box.createVerticalStrut(24));

        JLabel title = new JLabel("Login");
        title.setFont(F_TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(20));

        JTextField userField = makeField();
        JPasswordField passField = makePassField();
        userField.setMaximumSize(new Dimension(999, 36));
        passField.setMaximumSize(new Dimension(999, 36));

        box.add(makeLabel("Username")); box.add(Box.createVerticalStrut(4));
        box.add(userField);             box.add(Box.createVerticalStrut(12));
        box.add(makeLabel("Password")); box.add(Box.createVerticalStrut(4));
        box.add(passField);             box.add(Box.createVerticalStrut(20));

        JButton loginBtn = makeBtn("Login", C_ACCENT);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(999, 38));
        box.add(loginBtn);
        box.add(Box.createVerticalStrut(12));

        JLabel regLink = new JLabel("<html><center>No account? <a href='#'>Register here</a></center></html>");
        regLink.setFont(F_BODY);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(regLink);

        // ── Events ──────────────────────────────────────────
        ActionListener doLogin = e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            User user = system.loginUser(username, password);
            if (user == null) {
                showError("Invalid username or password.");
                return;
            }
            currentUser = user;
            userField.setText(""); passField.setText("");
            if (user instanceof Administrator) {
                refreshAdminPanel(); showCard(CARD_ADMIN);
            } else {
                refreshCustomerPanel(); showCard(CARD_CUSTOMER);
            }
        };
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);

        regLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showCard(CARD_REGISTER); }
        });

        root.add(box);
        return root;
    }

    // =========================================================
    // REGISTER PANEL
    // =========================================================
    private JPanel buildRegisterPanel() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(C_BG);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(C_WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(40,50,40,50)));

        JLabel title = new JLabel("Register New Account");
        title.setFont(F_TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(20));

        JTextField nameField = makeField();
        JTextField userField = makeField();
        JPasswordField passField = makePassField();
        nameField.setMaximumSize(new Dimension(999, 36));
        userField.setMaximumSize(new Dimension(999, 36));
        passField.setMaximumSize(new Dimension(999, 36));

        box.add(makeLabel("Full Name")); box.add(Box.createVerticalStrut(4));
        box.add(nameField);              box.add(Box.createVerticalStrut(12));
        box.add(makeLabel("Username"));  box.add(Box.createVerticalStrut(4));
        box.add(userField);              box.add(Box.createVerticalStrut(12));
        box.add(makeLabel("Password"));  box.add(Box.createVerticalStrut(4));
        box.add(passField);              box.add(Box.createVerticalStrut(20));

        JButton regBtn = makeBtn("Register", C_ACCENT2);
        regBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(999, 38));
        box.add(regBtn);
        box.add(Box.createVerticalStrut(12));

        JLabel backLink = new JLabel("<html><center><a href='#'>Back to Login</a></center></html>");
        backLink.setFont(F_BODY);
        backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(backLink);

        regBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                showError("Name, username, and password are required.");
                return;
            }
            boolean ok = system.registerCustomer(name, user, pass);
            if (ok) {
                showInfo("Account registered! You can now log in.");
                nameField.setText(""); userField.setText(""); passField.setText("");
                showCard(CARD_LOGIN);
            } else {
                showError("Username already exists.");
            }
        });

        backLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showCard(CARD_LOGIN); }
        });

        root.add(box);
        return root;
    }

    // =========================================================
    // CUSTOMER PANEL  (sidebar + content area)
    // =========================================================
    // Sub-panel names for customer
    private static final String CUST_SEARCH  = "Search Rooms";
    private static final String CUST_BOOK    = "Book a Room";
    private static final String CUST_VIEW    = "My Bookings";
    private static final String CUST_CANCEL  = "Cancel a Booking";

    private JPanel   custContent;
    private CardLayout custCards;
    private JLabel   custWelcome;

    // Search fields (persistent refs so we can refresh)
    private JTextField cSearchDate, cSearchTime, cSearchCap;
    private JPanel     cSearchResults;

    // Book fields
    private JComboBox<String> cBookRoomCombo;
    private JTextField cBookDate, cBookStart, cBookEnd;
    private JLabel     cBookSummary;

    // View/cancel
    private JPanel cViewPanel;
    private JPanel cCancelPanel;
    private JTextField cCancelID;

    private JPanel buildCustomerPanel() {
        JPanel root = new JPanel(new BorderLayout());

        // ── Sidebar ────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24,0,24,0));

        custWelcome = new JLabel("Welcome!");
        custWelcome.setFont(F_LABEL);
        custWelcome.setForeground(C_WHITE);
        custWelcome.setBorder(BorderFactory.createEmptyBorder(0,20,20,0));
        sidebar.add(custWelcome);

        String[] menus = {CUST_SEARCH, CUST_BOOK, CUST_VIEW, CUST_CANCEL};
        for (String m : menus) sidebar.add(sidebarBtn(m));

        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = makeBtn("Logout", C_DANGER);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(200, 38));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8,20,8,20));
        sidebar.add(logoutBtn);
        logoutBtn.addActionListener(e -> { system.logoutUser(); currentUser = null; showCard(CARD_LOGIN); });

        // ── Content area ───────────────────────────────────
        custCards   = new CardLayout();
        custContent = new JPanel(custCards);
        custContent.setBackground(C_BG);

        custContent.add(buildCustSearch(),  CUST_SEARCH);
        custContent.add(buildCustBook(),    CUST_BOOK);
        custContent.add(buildCustView(),    CUST_VIEW);
        custContent.add(buildCustCancel(),  CUST_CANCEL);

        // Sidebar button navigation
        for (Component c : sidebar.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                String name = b.getText();
                if (java.util.Arrays.asList(menus).contains(name)) {
                    b.addActionListener(e -> {
                        custCards.show(custContent, name);
                        if (name.equals(CUST_BOOK))   refreshBookCombo();
                        if (name.equals(CUST_VIEW))   refreshViewPanel();
                        if (name.equals(CUST_CANCEL)) refreshCancelPanel();
                    });
                }
            }
        }

        root.add(sidebar,      BorderLayout.WEST);
        root.add(custContent,  BorderLayout.CENTER);
        return root;
    }

    private JButton sidebarBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(C_SIDEBAR);
        b.setForeground(C_WHITE);
        b.setFont(F_BODY);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));
        b.setMaximumSize(new Dimension(200, 40));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(51,65,85)); }
            public void mouseExited(MouseEvent e)  { b.setBackground(C_SIDEBAR); }
        });
        return b;
    }

    private void refreshCustomerPanel() {
        if (currentUser != null)
            custWelcome.setText("Welcome, " + currentUser.getName() + "!");
        custCards.show(custContent, CUST_SEARCH);
    }

    // ── Search Rooms (FR-01) ──────────────────────────────
    private JPanel buildCustSearch() {
        JPanel p = new JPanel(new BorderLayout(0,16));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(C_WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(20,20,20,20)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4,4,4,4);
        gc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Search Rooms");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        gc.gridx=0; gc.gridy=0; gc.gridwidth=4; top.add(heading, gc);
        gc.gridwidth=1;

        cSearchDate = makeField(); cSearchDate.setPreferredSize(new Dimension(130,32));
        cSearchTime = makeField(); cSearchTime.setPreferredSize(new Dimension(100,32));
        cSearchCap  = makeField(); cSearchCap.setPreferredSize(new Dimension(80,32));

        gc.gridy=1; gc.gridx=0; top.add(makeLabel("Date (DD-MM-YYYY)"), gc);
        gc.gridx=1; top.add(cSearchDate, gc);
        gc.gridx=2; top.add(makeLabel("Start Time (HH:MM)"), gc);
        gc.gridx=3; top.add(cSearchTime, gc);

        gc.gridy=2; gc.gridx=0; top.add(makeLabel("No. of Attendees"), gc);
        gc.gridx=1; top.add(cSearchCap, gc);

        JButton searchBtn = makeBtn("Search", C_ACCENT);
        searchBtn.setPreferredSize(new Dimension(100,32));
        gc.gridx=3; gc.gridy=2; top.add(searchBtn, gc);

        cSearchResults = new JPanel();
        cSearchResults.setLayout(new BoxLayout(cSearchResults, BoxLayout.Y_AXIS));
        cSearchResults.setBackground(C_BG);
        JScrollPane scroll = new JScrollPane(cSearchResults);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        searchBtn.addActionListener(e -> {
            String date = cSearchDate.getText().trim();
            String time = cSearchTime.getText().trim();
            String capS = cSearchCap.getText().trim();
            if (!isValidDate(date)) { showError("Invalid date format. Use DD-MM-YYYY (e.g. 25-12-2025)."); return; }
            if (!time.matches("\\d{1,2}:\\d{2}")) { showError("Invalid time format. Use HH:MM (e.g. 09:00)."); return; }
            int cap;
            try { cap = Integer.parseInt(capS); if (cap <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException ex) { showError("Invalid capacity. Enter a positive number."); return; }
            Room[] results = system.searchRooms(date, time, cap);
            cSearchResults.removeAll();
            if (results.length == 0) {
                JLabel none = new JLabel("No rooms available for the selected criteria.");
                none.setFont(F_BODY); none.setForeground(C_SUBTEXT);
                none.setBorder(BorderFactory.createEmptyBorder(12,4,4,4));
                cSearchResults.add(none);
            } else {
                for (Room r : results) cSearchResults.add(roomCard(r));
            }
            cSearchResults.revalidate(); cSearchResults.repaint();
        });

        p.add(top,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel roomCard(Room r) {
        JPanel c = new JPanel(new GridLayout(0,2,4,2));
        c.setBackground(C_WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(12,14,12,14)));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        String[][] rows = {
            {"Room ID", r.getRoomID()},
            {"Name",    r.getRoomName()},
            {"Type",    r.getRoomTypeLabel()},
            {"Capacity",r.getCapacity() + " persons"},
            {"Location",r.getLocation()},
            {"Price",   String.format("RM %.2f/hour", r.getPricePerHour())},
            {"Amenities",r.getAmenitiesList()},
            {"Status",  r.isAvailable() ? "AVAILABLE" : "BOOKED"}
        };
        for (String[] row : rows) {
            JLabel k = new JLabel(row[0]); k.setFont(F_LABEL); k.setForeground(C_SUBTEXT);
            JLabel v = new JLabel(row[1]); v.setFont(F_BODY);  v.setForeground(C_TEXT);
            c.add(k); c.add(v);
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        wrap.add(c);
        return wrap;
    }

    // ── Book a Room ──────────────────────────────────────
    private JPanel buildCustBook() {
        JPanel p = new JPanel(new BorderLayout(0,16));
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(20,20,20,20)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,4,6,4);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Book a Room");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        gc.gridx=0; gc.gridy=0; gc.gridwidth=2; form.add(heading, gc); gc.gridwidth=1;

        cBookRoomCombo = new JComboBox<>();
        cBookRoomCombo.setFont(F_BODY);
        cBookRoomCombo.setPreferredSize(new Dimension(280, 32));

        cBookDate  = makeField(); cBookDate.setPreferredSize(new Dimension(140,32));
        cBookStart = makeField(); cBookStart.setPreferredSize(new Dimension(100,32));
        cBookEnd   = makeField(); cBookEnd.setPreferredSize(new Dimension(100,32));

        gc.gridy=1; gc.gridx=0; form.add(makeLabel("Select Room"), gc);
        gc.gridx=1; form.add(cBookRoomCombo, gc);
        gc.gridy=2; gc.gridx=0; form.add(makeLabel("Date (DD-MM-YYYY)"), gc);
        gc.gridx=1; form.add(cBookDate, gc);
        gc.gridy=3; gc.gridx=0; form.add(makeLabel("Start Time (HH:MM)"), gc);
        gc.gridx=1; form.add(cBookStart, gc);
        gc.gridy=4; gc.gridx=0; form.add(makeLabel("End Time (HH:MM)"), gc);
        gc.gridx=1; form.add(cBookEnd, gc);

        cBookSummary = new JLabel(" ");
        cBookSummary.setFont(F_MONO);
        cBookSummary.setForeground(C_TEXT);
        gc.gridy=5; gc.gridx=0; gc.gridwidth=2;
        form.add(cBookSummary, gc); gc.gridwidth=1;

        JButton bookBtn = makeBtn("Confirm Booking", C_ACCENT2);
        bookBtn.setPreferredSize(new Dimension(180,36));
        gc.gridy=6; gc.gridx=0; gc.gridwidth=2;
        form.add(bookBtn, gc);

        // Summary preview on field change
        ActionListener preview = e -> updateBookSummary();
        cBookRoomCombo.addActionListener(preview);
        cBookDate.addActionListener(preview);
        cBookStart.addActionListener(preview);
        cBookEnd.addActionListener(preview);

        bookBtn.addActionListener(e -> doBookRoom());

        p.add(form, BorderLayout.NORTH);
        return p;
    }

    private void refreshBookCombo() {
        cBookRoomCombo.removeAllItems();
        for (int i = 0; i < system.getRoomCount(); i++) {
            Room r = system.getRoomAt(i);
            cBookRoomCombo.addItem(r.getRoomID() + " – " + r.getRoomName() +
                (r.isAvailable() ? " [AVAILABLE]" : " [BOOKED]"));
        }
    }

    private String selectedRoomID() {
        Object sel = cBookRoomCombo.getSelectedItem();
        if (sel == null) return null;
        return sel.toString().split(" – ")[0].trim();
    }

    private void updateBookSummary() {
        String rid   = selectedRoomID();
        String start = cBookStart.getText().trim();
        String end   = cBookEnd.getText().trim();
        if (rid == null || start.isEmpty() || end.isEmpty()) { cBookSummary.setText(" "); return; }
        Room r = system.findRoomByID(rid);
        if (r == null) { cBookSummary.setText(" "); return; }
        double hours = Booking.parseHours(start, end);
        if (hours <= 0) { cBookSummary.setText("End time must be after start time."); return; }
        cBookSummary.setText(String.format(
            "<html>Room: %s | Time: %s-%s (%.1f hr) | Total: RM %.2f</html>",
            r.getRoomName(), start, end, hours, r.getPricePerHour() * hours));
    }

    private void doBookRoom() {
        String rid   = selectedRoomID();
        String date  = cBookDate.getText().trim();
        String start = cBookStart.getText().trim();
        String end   = cBookEnd.getText().trim();

        if (rid == null)            { showError("Please select a room."); return; }
        if (!isValidDate(date))     { showError("Invalid date format. Use DD-MM-YYYY."); return; }
        if (!start.matches("\\d{1,2}:\\d{2}")) { showError("Invalid start time. Use HH:MM."); return; }
        if (!end.matches("\\d{1,2}:\\d{2}"))   { showError("Invalid end time. Use HH:MM."); return; }

        Room r = system.findRoomByID(rid);
        if (r == null) { showError("Room not found."); return; }
        if (!r.isAvailable()) { showError("Room is not available for the selected slot."); return; }

        double hours = Booking.parseHours(start, end);
        if (hours <= 0) { showError("End time must be after start time."); return; }
        if (hours > Booking.MAX_BOOKING_HOURS) {
            showError(String.format("Duration %.1f hrs exceeds maximum of %d hours.", hours, Booking.MAX_BOOKING_HOURS));
            return;
        }

        String summary = String.format(
            "Room    : %s (%s)\nDate    : %s\nTime    : %s - %s (%.1f hr)\nTotal   : RM %.2f\n\nConfirm booking?",
            r.getRoomName(), r.getRoomTypeLabel(), date, start, end, hours, r.getPricePerHour() * hours);
        if (!confirm(summary)) { return; }

        Booking b = system.createBooking(currentUser, rid, date, start, end);
        if (b != null) {
            showInfo("Booking Successful!\n\n" + formatBooking(b));
            refreshBookCombo();
            cBookSummary.setText(" ");
        }
    }

    // ── My Bookings ──────────────────────────────────────
    private JPanel buildCustView() {
        cViewPanel = new JPanel();
        cViewPanel.setLayout(new BoxLayout(cViewPanel, BoxLayout.Y_AXIS));
        cViewPanel.setBackground(C_BG);

        JScrollPane scroll = new JScrollPane(cViewPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(C_BG);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(C_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("My Bookings");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));

        wrapper.add(heading, BorderLayout.NORTH);
        wrapper.add(scroll,  BorderLayout.CENTER);
        return wrapper;
    }

    private void refreshViewPanel() {
        cViewPanel.removeAll();
        if (currentUser == null) return;
        Booking[] bks = system.getBookingsByUser(currentUser);
        if (bks.length == 0) {
            JLabel none = new JLabel("You have no active or past bookings.");
            none.setFont(F_BODY); none.setForeground(C_SUBTEXT);
            cViewPanel.add(none);
        } else {
            for (Booking b : bks) cViewPanel.add(bookingCard(b));
        }
        cViewPanel.revalidate(); cViewPanel.repaint();
    }

    private JPanel bookingCard(Booking b) {
        JPanel c = new JPanel(new GridLayout(0,2,4,2));
        c.setBackground(C_WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(12,14,12,14)));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        String[][] rows = {
            {"Booking ID",  b.getBookingID()},
            {"Customer",    b.getUser().getName()},
            {"Room",        b.getRoom().getRoomName()},
            {"Date",        b.getDate()},
            {"Time",        b.getStartTime() + " – " + b.getEndTime()},
            {"Duration",    b.getTotalHours() + " hour(s)"},
            {"Total Price", String.format("RM %.2f", b.getTotalPrice())},
            {"Status",      b.isActive() ? "ACTIVE" : "CANCELLED"},
            {"Booked At",   b.getCheckInDate()}
        };
        for (String[] row : rows) {
            JLabel k = new JLabel(row[0]); k.setFont(F_LABEL); k.setForeground(C_SUBTEXT);
            JLabel v = new JLabel(row[1]); v.setFont(F_BODY);  v.setForeground(C_TEXT);
            c.add(k); c.add(v);
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(C_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        wrap.add(c);
        return wrap;
    }

    // ── Cancel a Booking ──────────────────────────────────
    private JPanel buildCustCancel() {
        JPanel outer = new JPanel(new BorderLayout(0,16));
        outer.setBackground(C_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("Cancel a Booking");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));
        outer.add(heading, BorderLayout.NORTH);

        JPanel inner = new JPanel(new BorderLayout(0,16));
        inner.setBackground(C_BG);

        cCancelPanel = new JPanel();
        cCancelPanel.setLayout(new BoxLayout(cCancelPanel, BoxLayout.Y_AXIS));
        cCancelPanel.setBackground(C_BG);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        form.setBackground(C_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(16,16,16,16)));
        cCancelID = makeField(); cCancelID.setPreferredSize(new Dimension(160,32));
        JButton cancelBtn = makeBtn("Cancel Booking", C_DANGER);
        form.add(makeLabel("Booking ID:"));
        form.add(cCancelID);
        form.add(cancelBtn);

        cancelBtn.addActionListener(e -> {
            String bid = cCancelID.getText().trim().toUpperCase();
            if (bid.isEmpty()) { showError("Please enter a Booking ID."); return; }
            if (!confirm("Are you sure you want to cancel booking " + bid + "?")) return;
            boolean ok = system.cancelBooking(bid, currentUser);
            if (ok) {
                showInfo("Booking cancelled successfully.");
                cCancelID.setText("");
                refreshCancelPanel();
            }
        });

        JScrollPane scroll = new JScrollPane(cCancelPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        inner.add(form,   BorderLayout.NORTH);
        inner.add(scroll, BorderLayout.CENTER);
        outer.add(inner, BorderLayout.CENTER);
        return outer;
    }

    private void refreshCancelPanel() {
        cCancelPanel.removeAll();
        if (currentUser == null) return;
        Booking[] bks = system.getBookingsByUser(currentUser);
        for (Booking b : bks) cCancelPanel.add(bookingCard(b));
        if (bks.length == 0) {
            JLabel none = new JLabel("You have no bookings.");
            none.setFont(F_BODY); none.setForeground(C_SUBTEXT);
            cCancelPanel.add(none);
        }
        cCancelPanel.revalidate(); cCancelPanel.repaint();
    }

    // =========================================================
    // ADMIN PANEL
    // =========================================================
    private static final String ADM_ROOMS    = "Configure Room";
    private static final String ADM_BOOKINGS = "View All Bookings";
    private static final String ADM_OVERRIDE = "Override a Booking";
    private static final String ADM_REPORT   = "Generate Report";

    private JPanel    admContent;
    private CardLayout admCards;
    private JLabel    admWelcome;
    private JPanel    admRoomsPanel;
    private JPanel    admBookPanel;
    private JTextArea admReportArea;
    private JTextField admOverrideID, admOverrideReason;

    private JPanel buildAdminPanel() {
        JPanel root = new JPanel(new BorderLayout());

        // ── Sidebar ────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24,0,24,0));

        admWelcome = new JLabel("Admin");
        admWelcome.setFont(F_LABEL);
        admWelcome.setForeground(C_WHITE);
        admWelcome.setBorder(BorderFactory.createEmptyBorder(0,20,20,0));
        sidebar.add(admWelcome);

        String[] menus = {ADM_ROOMS, ADM_BOOKINGS, ADM_OVERRIDE, ADM_REPORT};
        for (String m : menus) sidebar.add(sidebarBtn(m));

        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = makeBtn("Logout", C_DANGER);
        logoutBtn.setMaximumSize(new Dimension(210,38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8,20,8,20));
        sidebar.add(logoutBtn);
        logoutBtn.addActionListener(e -> { system.logoutUser(); currentUser = null; showCard(CARD_LOGIN); });

        // ── Content ────────────────────────────────────────
        admCards   = new CardLayout();
        admContent = new JPanel(admCards);
        admContent.setBackground(C_BG);

        admContent.add(buildAdmRooms(),    ADM_ROOMS);
        admContent.add(buildAdmBookings(), ADM_BOOKINGS);
        admContent.add(buildAdmOverride(), ADM_OVERRIDE);
        admContent.add(buildAdmReport(),   ADM_REPORT);

        for (Component c : sidebar.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                String name = b.getText();
                if (java.util.Arrays.asList(menus).contains(name)) {
                    b.addActionListener(e -> {
                        admCards.show(admContent, name);
                        if (name.equals(ADM_ROOMS))    refreshAdmRooms();
                        if (name.equals(ADM_BOOKINGS)) refreshAdmBookings();
                        if (name.equals(ADM_OVERRIDE)) refreshAdmOverride();
                        if (name.equals(ADM_REPORT))   refreshAdmReport();
                    });
                }
            }
        }

        root.add(sidebar,     BorderLayout.WEST);
        root.add(admContent,  BorderLayout.CENTER);
        return root;
    }

    private void refreshAdminPanel() {
        if (currentUser != null)
            admWelcome.setText("Admin: " + currentUser.getName());
        admCards.show(admContent, ADM_ROOMS);
        refreshAdmRooms();
    }

    // ── Configure Room: Add / Remove / View ──────────────
    private JTextField aRoomID, aRoomName, aRoomCap, aRoomLoc, aRoomPrice;
    private JComboBox<String> aRoomType;
    private JTextField aRemoveID;

    private JPanel buildAdmRooms() {
        JPanel outer = new JPanel(new BorderLayout(0,16));
        outer.setBackground(C_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("Configure Room");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        outer.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(F_BODY);

        // ── Tab 1: Add Room ─────────────────────────────
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBackground(C_WHITE);
        addPanel.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(5,4,5,4);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        aRoomType  = new JComboBox<>(new String[]{"Standard","Conference","Executive"});
        aRoomID    = makeField(); aRoomID.setPreferredSize(new Dimension(160,32));
        aRoomName  = makeField(); aRoomName.setPreferredSize(new Dimension(200,32));
        aRoomCap   = makeField(); aRoomCap.setPreferredSize(new Dimension(80,32));
        aRoomLoc   = makeField(); aRoomLoc.setPreferredSize(new Dimension(160,32));
        aRoomPrice = makeField(); aRoomPrice.setPreferredSize(new Dimension(100,32));

        Object[][] aRows = {
            {"Room Type", aRoomType},
            {"Room ID",   aRoomID},
            {"Room Name", aRoomName},
            {"Capacity",  aRoomCap},
            {"Location",  aRoomLoc},
            {"Price/Hour",aRoomPrice}
        };
        for (int i = 0; i < aRows.length; i++) {
            gc.gridy=i; gc.gridx=0; addPanel.add(new JLabel(aRows[i][0].toString()), gc);
            gc.gridx=1; addPanel.add((Component)aRows[i][1], gc);
        }
        JButton addBtn = makeBtn("Add Room", C_ACCENT2);
        addBtn.setPreferredSize(new Dimension(130,34));
        gc.gridy=aRows.length; gc.gridx=1; addPanel.add(addBtn, gc);

        addBtn.addActionListener(e -> doAddRoom());

        // ── Tab 2: Remove Room ──────────────────────────
        JPanel removePanel = new JPanel(new BorderLayout(0,12));
        removePanel.setBackground(C_BG);
        removePanel.setBorder(BorderFactory.createEmptyBorder(16,0,16,0));

        JPanel removeForm = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        removeForm.setBackground(C_WHITE);
        removeForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(12,12,12,12)));
        aRemoveID = makeField(); aRemoveID.setPreferredSize(new Dimension(140,32));
        JButton removeBtn = makeBtn("Remove Room", C_DANGER);
        removeForm.add(makeLabel("Room ID:")); removeForm.add(aRemoveID); removeForm.add(removeBtn);

        admRoomsPanel = new JPanel();
        admRoomsPanel.setLayout(new BoxLayout(admRoomsPanel, BoxLayout.Y_AXIS));
        admRoomsPanel.setBackground(C_BG);

        removeBtn.addActionListener(e -> {
            String id = aRemoveID.getText().trim().toUpperCase();
            if (id.isEmpty()) { showError("Enter a Room ID."); return; }
            if (!confirm("Remove room " + id + "?")) return;
            boolean ok = system.removeRoom(id);
            if (ok) { showInfo("Room removed."); aRemoveID.setText(""); refreshAdmRooms(); }
            else    { showError("Room ID not found."); }
        });

        JScrollPane removeScroll = new JScrollPane(admRoomsPanel);
        removeScroll.setBorder(BorderFactory.createEmptyBorder());
        removePanel.add(removeForm,   BorderLayout.NORTH);
        removePanel.add(removeScroll, BorderLayout.CENTER);

        // ── Tab 3: View All Rooms ───────────────────────
        JPanel viewPanel = new JPanel(new BorderLayout());
        viewPanel.setBackground(C_BG);
        JPanel vRooms = new JPanel();
        vRooms.setLayout(new BoxLayout(vRooms, BoxLayout.Y_AXIS));
        vRooms.setBackground(C_BG);
        JScrollPane vScroll = new JScrollPane(vRooms);
        vScroll.setBorder(BorderFactory.createEmptyBorder());
        viewPanel.add(vScroll, BorderLayout.CENTER);

        tabs.addTab("Add Room",    addPanel);
        tabs.addTab("Remove Room", removePanel);
        tabs.addTab("View All Rooms", viewPanel);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) refreshAdmRooms();
            if (tabs.getSelectedIndex() == 2) {
                vRooms.removeAll();
                for (int i = 0; i < system.getRoomCount(); i++)
                    vRooms.add(roomCard(system.getRoomAt(i)));
                vRooms.revalidate(); vRooms.repaint();
            }
        });

        outer.add(tabs, BorderLayout.CENTER);
        return outer;
    }

    private void doAddRoom() {
        String type  = aRoomType.getSelectedItem().toString();
        String id    = aRoomID.getText().trim().toUpperCase();
        String name  = aRoomName.getText().trim();
        String capS  = aRoomCap.getText().trim();
        String loc   = aRoomLoc.getText().trim();
        String priceS= aRoomPrice.getText().trim();
        if (id.isEmpty() || name.isEmpty() || loc.isEmpty()) { showError("Please fill in all mandatory fields."); return; }
        int cap; double price;
        try { cap   = Integer.parseInt(capS); } catch (NumberFormatException e) { showError("Invalid capacity."); return; }
        try { price = Double.parseDouble(priceS); } catch (NumberFormatException e) { showError("Invalid price."); return; }

        Room r = null;
        switch (type) {
            case "Standard":   r = new StandardRoom(id, name, cap, loc, price, true, false);    break;
            case "Conference": r = new ConferenceRoom(id, name, cap, loc, price, true, false, true); break;
            case "Executive":  r = new ExecutiveRoom(id, name, cap, loc, price, true, false, false); break;
        }
        if (system.addRoom(r)) {
            showInfo("Room configuration updated successfully.");
            aRoomID.setText(""); aRoomName.setText(""); aRoomCap.setText(""); aRoomLoc.setText(""); aRoomPrice.setText("");
        }
    }

    private void refreshAdmRooms() {
        if (admRoomsPanel == null) return;
        admRoomsPanel.removeAll();
        for (int i = 0; i < system.getRoomCount(); i++)
            admRoomsPanel.add(roomCard(system.getRoomAt(i)));
        admRoomsPanel.revalidate(); admRoomsPanel.repaint();
    }

    // ── View All Bookings ─────────────────────────────────
    private JPanel buildAdmBookings() {
        JPanel outer = new JPanel(new BorderLayout(0,12));
        outer.setBackground(C_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("All Bookings");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        outer.add(heading, BorderLayout.NORTH);

        admBookPanel = new JPanel();
        admBookPanel.setLayout(new BoxLayout(admBookPanel, BoxLayout.Y_AXIS));
        admBookPanel.setBackground(C_BG);
        JScrollPane scroll = new JScrollPane(admBookPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    private void refreshAdmBookings() {
        if (admBookPanel == null) return;
        admBookPanel.removeAll();
        if (system.getBookingCount() == 0) {
            JLabel none = new JLabel("No bookings found.");
            none.setFont(F_BODY); none.setForeground(C_SUBTEXT);
            admBookPanel.add(none);
        } else {
            for (int i = 0; i < system.getBookingCount(); i++)
                admBookPanel.add(bookingCard(system.getBookingAt(i)));
        }
        admBookPanel.revalidate(); admBookPanel.repaint();
    }

    // ── Override a Booking ────────────────────────────────
    private JPanel overrideBookPanel;

    private JPanel buildAdmOverride() {
        JPanel outer = new JPanel(new BorderLayout(0,16));
        outer.setBackground(C_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("Override a Booking");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
        outer.add(heading, BorderLayout.NORTH);

        JPanel inner = new JPanel(new BorderLayout(0,12));
        inner.setBackground(C_BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240)),
            BorderFactory.createEmptyBorder(16,16,16,16)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5,4,5,4); gc.anchor = GridBagConstraints.WEST; gc.fill = GridBagConstraints.HORIZONTAL;

        admOverrideID     = makeField(); admOverrideID.setPreferredSize(new Dimension(160,32));
        admOverrideReason = makeField(); admOverrideReason.setPreferredSize(new Dimension(300,32));

        gc.gridy=0; gc.gridx=0; form.add(makeLabel("Booking ID"), gc);
        gc.gridx=1; form.add(admOverrideID, gc);
        gc.gridy=1; gc.gridx=0; form.add(makeLabel("Reason (mandatory)"), gc);
        gc.gridx=1; form.add(admOverrideReason, gc);

        JButton overrideBtn = makeBtn("Override Booking", C_DANGER);
        gc.gridy=2; gc.gridx=1; form.add(overrideBtn, gc);

        overrideBtn.addActionListener(e -> {
            String bid    = admOverrideID.getText().trim().toUpperCase();
            String reason = admOverrideReason.getText().trim();
            if (bid.isEmpty())    { showError("Enter a Booking ID."); return; }
            if (reason.isEmpty()) { showError("An override reason must be provided to notify the affected user."); return; }
            Booking b = system.findBookingByID(bid);
            if (b == null || !b.isActive()) { showError("Active booking not found."); return; }
            boolean ok = system.overrideBooking(bid, (Administrator) currentUser, reason);
            if (ok) {
                showInfo("Booking overridden successfully.\nCustomer " + b.getUser().getName() + " has been notified.");
                admOverrideID.setText(""); admOverrideReason.setText("");
                refreshAdmOverride();
            }
        });

        overrideBookPanel = new JPanel();
        overrideBookPanel.setLayout(new BoxLayout(overrideBookPanel, BoxLayout.Y_AXIS));
        overrideBookPanel.setBackground(C_BG);
        JScrollPane scroll = new JScrollPane(overrideBookPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        inner.add(form,   BorderLayout.NORTH);
        inner.add(scroll, BorderLayout.CENTER);
        outer.add(inner, BorderLayout.CENTER);
        return outer;
    }

    private void refreshAdmOverride() {
        if (overrideBookPanel == null) return;
        overrideBookPanel.removeAll();
        for (int i = 0; i < system.getBookingCount(); i++) {
            Booking b = system.getBookingAt(i);
            if (b.isActive()) overrideBookPanel.add(bookingCard(b));
        }
        overrideBookPanel.revalidate(); overrideBookPanel.repaint();
    }

    // ── Generate Report ───────────────────────────────────
    private JPanel buildAdmReport() {
        JPanel outer = new JPanel(new BorderLayout(0,12));
        outer.setBackground(C_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JLabel heading = new JLabel("Generate Report");
        heading.setFont(F_TITLE); heading.setForeground(C_TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));

        admReportArea = new JTextArea();
        admReportArea.setFont(F_MONO);
        admReportArea.setEditable(false);
        admReportArea.setBackground(new Color(30,41,59));
        admReportArea.setForeground(new Color(134,239,172));
        admReportArea.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));

        JScrollPane scroll = new JScrollPane(admReportArea);

        outer.add(heading, BorderLayout.NORTH);
        outer.add(scroll,  BorderLayout.CENTER);
        return outer;
    }

    private void refreshAdmReport() {
        // Redirect System.out to the textarea
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream old = System.out;
        System.setOut(new java.io.PrintStream(baos));
        system.generateReport();
        System.setOut(old);
        admReportArea.setText(baos.toString());
        admReportArea.setCaretPosition(0);
    }

    // ── Utility ───────────────────────────────────────────
    private String formatBooking(Booking b) {
        return String.format(
            "Booking ID  : %s\nCustomer    : %s\nRoom        : %s\nDate        : %s\nTime        : %s – %s\nDuration    : %.1f hr(s)\nTotal Price : RM %.2f\nStatus      : %s\nBooked At   : %s",
            b.getBookingID(), b.getUser().getName(), b.getRoom().getRoomName(),
            b.getDate(), b.getStartTime(), b.getEndTime(),
            b.getTotalHours(), b.getTotalPrice(),
            b.isActive() ? "ACTIVE" : "CANCELLED",
            b.getCheckInDate());
    }
}