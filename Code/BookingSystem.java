// ============================================================
// Class: BookingSystem
// Demonstrates: ARRAY STORAGE - Room[] and Booking[] arrays
// Demonstrates: AGGREGATION - contains arrays of Rooms, Users, Bookings
// Demonstrates: ENCAPSULATION - private arrays with controlled access
// Demonstrates: REPORTABLE INTERFACE IMPLEMENTATION
// ============================================================
public class BookingSystem implements Reportable {

    // --- Constants ---
    public static final int MAX_ROOMS    = 20;
    public static final int MAX_BOOKINGS = 100;
    public static final int MAX_USERS    = 50;

    // --- Encapsulated Array Storage ---
    private Room[]    rooms;
    private Booking[] bookings;
    private User[]    users;
    private int       roomCount;
    private int       bookingCount;
    private int       userCount;

    // --- Currently logged-in user ---
    private User currentUser;

    // --- Constructor ---
    public BookingSystem() {
        rooms        = new Room[MAX_ROOMS];
        bookings     = new Booking[MAX_BOOKINGS];
        users        = new User[MAX_USERS];
        roomCount    = 0;
        bookingCount = 0;
        userCount    = 0;
        currentUser  = null;
        initializeData();
    }

    // =========================================================
    // INITIALIZATION: Seed rooms and default admin/users
    // =========================================================
    private void initializeData() {
        // Add default rooms
        addRoom(new StandardRoom("R001", "Focus Room A",    4,  "Level 1", 30.00, true,  false));
        addRoom(new StandardRoom("R002", "Focus Room B",    4,  "Level 1", 30.00, false, true));
        addRoom(new ConferenceRoom("R003","Boardroom Alpha", 12, "Level 2", 80.00, true,  true,  true));
        addRoom(new ConferenceRoom("R004","Seminar Hall",   20, "Level 3", 100.00,true,  false, true));
        addRoom(new ExecutiveRoom("R005", "Executive Suite",8,  "Level 4", 150.00,true,  true,  true));

        // Add default admin
        addUser(new Administrator("A001", "Admin System", "admin", "admin123", "ADM2025"));

        // Add sample customer
        addUser(new Customer("C001", "Ahmad Faris", "ahmad", "pass123"));
    }

    // =========================================================
    // USER MANAGEMENT
    // =========================================================
    public boolean addUser(User user) {
        if (userCount >= MAX_USERS) {
            System.out.println("[ERROR] Maximum user limit reached.");
            return false;
        }
        users[userCount++] = user;
        return true;
    }

    public User loginUser(String username, String password) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username) &&
                users[i].getPassword().equals(password)) {
                currentUser = users[i];
                return users[i];
            }
        }
        return null;
    }

    public boolean registerCustomer(String name, String username, String password) {
        // Check duplicate username
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username)) {
                System.out.println("[ERROR] Username already exists.");
                return false;
            }
        }
        String id = String.format("C%03d", userCount + 1);
        Customer c = new Customer(id, name, username, password);
        return addUser(c);
    }

    public void logoutUser() {
        currentUser = null;
    }

    public User getCurrentUser() { return currentUser; }

    // =========================================================
    // ROOM MANAGEMENT
    // =========================================================
    public boolean addRoom(Room room) {
        if (roomCount >= MAX_ROOMS) {
            System.out.println("[ERROR] Maximum room limit reached.");
            return false;
        }
        rooms[roomCount++] = room;
        return true;
    }

    public boolean removeRoom(String roomID) {
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getRoomID().equals(roomID)) {
                // Shift array left
                for (int j = i; j < roomCount - 1; j++) {
                    rooms[j] = rooms[j + 1];
                }
                rooms[--roomCount] = null;
                return true;
            }
        }
        return false;
    }

    public Room findRoomByID(String roomID) {
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getRoomID().equalsIgnoreCase(roomID)) {
                return rooms[i];
            }
        }
        return null;
    }

    // FR-01: Search rooms by date, time, and required capacity
    public Room[] searchRooms(String date, String time, int requiredCapacity) {
        Room[] results    = new Room[MAX_ROOMS];
        int    count      = 0;
        for (int i = 0; i < roomCount; i++) {
            Room r = rooms[i];
            if (r.checkAvailability(date, time) && r.getCapacity() >= requiredCapacity) {
                results[count++] = r;
            }
        }
        // Return trimmed array
        Room[] trimmed = new Room[count];
        for (int i = 0; i < count; i++) trimmed[i] = results[i];
        return trimmed;
    }

    public void displayAllRooms() {
        System.out.println("\n  === ALL ROOMS ===");
        System.out.printf("  %-6s | %-20s | %-4s | %-10s | %-10s | %-8s%n",
                "ID", "Name", "Cap", "Location", "Price/hr", "Status");
        System.out.println("  " + "-".repeat(72));
        for (int i = 0; i < roomCount; i++) {
            System.out.println("  " + rooms[i].getRoomSummary());
        }
        if (roomCount == 0) System.out.println("  No rooms configured.");
    }

    // =========================================================
    // BOOKING MANAGEMENT
    // =========================================================

    // FR-02 + FR-03: Create booking with all validations
    public Booking createBooking(User user, String roomID, String date,
                                 String startTime, String endTime) {
        // Validate room exists
        Room room = findRoomByID(roomID);
        if (room == null) {
            System.out.println("[ERROR] Room not found.");
            return null;
        }

        // FR-01: Check availability
        if (!room.checkAvailability(date, startTime)) {
            System.out.println("[ERROR] Room is not available for the selected slot.");
            return null;
        }

        // FR-02: Check max booking duration
        double hours = Booking.parseHours(startTime, endTime);
        if (hours <= 0) {
            System.out.println("[ERROR] End time must be after start time.");
            return null;
        }
        if (hours > Booking.MAX_BOOKING_HOURS) {
            System.out.printf("[ERROR] Booking duration %.1f hrs exceeds maximum of %d hours.%n",
                    hours, Booking.MAX_BOOKING_HOURS);
            return null;
        }

        if (bookingCount >= MAX_BOOKINGS) {
            System.out.println("[ERROR] Booking limit reached.");
            return null;
        }

        // FR-03: Create Booking object (FR-04 handled inside constructor)
        Booking b = new Booking(user, room, date, startTime, endTime);
        bookings[bookingCount++] = b;

        if (user instanceof Customer) {
            ((Customer) user).incrementBookings();
        }

        return b;
    }

    // Cancel booking by booking ID (customer)
    public boolean cancelBooking(String bookingID, User requestingUser) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getBookingID().equals(bookingID)) {
                if (!bookings[i].getUser().getUserID().equals(requestingUser.getUserID())) {
                    System.out.println("[ERROR] You can only cancel your own bookings.");
                    return false;
                }
                if (!bookings[i].isActive()) {
                    System.out.println("[!] Booking is already cancelled.");
                    return false;
                }
                bookings[i].cancelBooking();
                return true;
            }
        }
        System.out.println("[ERROR] Booking ID not found.");
        return false;
    }

    // Admin override
    public boolean overrideBooking(String bookingID, Administrator admin, String reason) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getBookingID().equals(bookingID) && bookings[i].isActive()) {
                bookings[i].overrideBooking(reason);
                admin.logOverride();
                System.out.printf("[SYSTEM] Booking %s overridden. Customer %s has been notified.%n",
                        bookingID, bookings[i].getUser().getName());
                return true;
            }
        }
        System.out.println("[ERROR] Active booking not found.");
        return false;
    }

    // Get all bookings for a specific user
    public Booking[] getBookingsByUser(User user) {
        Booking[] result = new Booking[bookingCount];
        int count = 0;
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getUser().getUserID().equals(user.getUserID())) {
                result[count++] = bookings[i];
            }
        }
        Booking[] trimmed = new Booking[count];
        for (int i = 0; i < count; i++) trimmed[i] = result[i];
        return trimmed;
    }

    public void displayAllBookings() {
        System.out.println("\n  === ALL BOOKINGS ===");
        if (bookingCount == 0) {
            System.out.println("  No bookings found.");
            return;
        }
        for (int i = 0; i < bookingCount; i++) {
            System.out.println("  " + bookings[i].toString());
        }
    }

    // Find booking by ID
    public Booking findBookingByID(String bookingID) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].getBookingID().equals(bookingID)) return bookings[i];
        }
        return null;
    }

    // =========================================================
    // REPORTABLE INTERFACE IMPLEMENTATION
    // =========================================================
    @Override
    public void generateReport() {
        System.out.println("\n  ==========================================");
        System.out.println("      MEETING ROOM BOOKING SYSTEM REPORT");
        System.out.println("  ==========================================");
        System.out.printf ("  Total Rooms    : %d%n", roomCount);
        System.out.printf ("  Total Users    : %d%n", userCount);
        System.out.printf ("  Total Bookings : %d%n", bookingCount);

        int activeCount    = 0;
        int cancelledCount = 0;
        double totalRev    = 0;

        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isActive()) {
                activeCount++;
                totalRev += bookings[i].getTotalPrice();
            } else {
                cancelledCount++;
            }
        }

        System.out.printf ("  Active Bookings    : %d%n", activeCount);
        System.out.printf ("  Cancelled Bookings : %d%n", cancelledCount);
        System.out.printf ("  Total Revenue      : RM %.2f%n", totalRev);
        System.out.println("\n  --- Room Utilization ---");
        for (int i = 0; i < roomCount; i++) {
            int timesBooked = 0;
            for (int j = 0; j < bookingCount; j++) {
                if (bookings[j].getRoom().getRoomID().equals(rooms[i].getRoomID())) {
                    timesBooked++;
                }
            }
            System.out.printf("  %-20s : %d booking(s) | Status: %s%n",
                    rooms[i].getRoomName(), timesBooked,
                    rooms[i].isAvailable() ? "AVAILABLE" : "BOOKED");
        }
        System.out.println("  ==========================================");
    }

    @Override
    public String getReportSummary() {
        return String.format("BookingSystem Report: %d rooms, %d bookings", roomCount, bookingCount);
    }

    // Used by DataManager to restore a Booking object loaded from file
    public boolean addBookingDirect(Booking booking) {
        if (bookingCount >= MAX_BOOKINGS) {
            System.out.println("[ERROR] Booking limit reached during load.");
            return false;
        }
        bookings[bookingCount++] = booking;
        return true;
    }

    // Expose raw arrays for admin (read-only via count)
    public int getRoomCount()    { return roomCount; }
    public int getBookingCount() { return bookingCount; }
    public int getUserCount()    { return userCount; }
    public Room    getRoomAt(int i)    { return rooms[i]; }
    public Booking getBookingAt(int i) { return bookings[i]; }
    public User    getUserAt(int i)    { return users[i]; }
}