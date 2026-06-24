// ============================================================
// Class: Main
// Entry point of the Meeting Room Booking System CLI
// Demonstrates: Full CLI with Input/Output Stream
// ============================================================
import java.util.Scanner;

public class Main {

    private static BookingSystem system  = new BookingSystem();
    private static Scanner       scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        if (DataManager.saveFilesExist()) {
            System.out.println("  [DataManager] Loading saved data...");
            DataManager.loadAll(system);
        } else {
            System.out.println("  [DataManager] No save files found. Using default data.");
        }
        boolean running = true;
        while (running) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": handleLogin();    break;
                case "2": handleRegister(); break;
                case "0":
                    DataManager.saveAll(system);
                    System.out.println("\n  Thank you for using Meeting Room Booking System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n  [!] Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    // =========================================================
    // MAIN MENU
    // =========================================================
    private static void showMainMenu() {
        System.out.println("\n=========================================");
        System.out.println("  MEETING ROOM BOOKING SYSTEM");
        System.out.println("  Universiti Malaysia Pahang Al-Sultan Abdullah");
        System.out.println("=========================================");
        System.out.println("  [1] Login");
        System.out.println("  [2] Register");
        System.out.println("  [0] Exit");
        System.out.println("=========================================");
        System.out.print("  Enter choice: ");
    }

    // =========================================================
    // REGISTER
    // =========================================================
    private static void handleRegister() {
        System.out.println("\n--- REGISTER NEW ACCOUNT ---");
        System.out.print("  Full Name : ");
        String name = scanner.nextLine().trim();
        System.out.print("  Username  : ");
        String username = scanner.nextLine().trim();
        System.out.print("  Password  : ");
        String password = scanner.nextLine().trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("[ERROR] Name, username, and password are required.");
            return;
        }

        boolean success = system.registerCustomer(name, username, password);
        if (success) {
            System.out.println("\n  [SUCCESS] Account registered! You can now log in.");
        }
    }

    // =========================================================
    // LOGIN
    // =========================================================
    private static void handleLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("  Username : ");
        String username = scanner.nextLine().trim();
        System.out.print("  Password : ");
        String password = scanner.nextLine().trim();

        User user = system.loginUser(username, password);
        if (user == null) {
            System.out.println("\n  [ERROR] Invalid username or password.");
            return;
        }

        System.out.printf("%n  [SUCCESS] Welcome, %s! Role: %s%n", user.getName(), user.getRole());

        // Polymorphism: displayDashboard() called on abstract User reference
        if (user instanceof Administrator) {
            adminMenu((Administrator) user);
        } else if (user instanceof Customer) {
            customerMenu((Customer) user);
        }

        system.logoutUser();
        System.out.println("\n  You have been logged out.");
    }

    // =========================================================
    // CUSTOMER MENU
    // =========================================================
    private static void customerMenu(Customer customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            customer.displayDashboard(); // Polymorphic call
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": searchRooms();                break;
                case "2": bookRoom(customer);           break;
                case "3": viewMyBookings(customer);     break;
                case "4": cancelMyBooking(customer);    break;
                case "0": loggedIn = false;             break;
                default:  System.out.println("\n  [!] Invalid option.");
            }
        }
    }

    // =========================================================
    // ADMIN MENU
    // =========================================================
    private static void adminMenu(Administrator admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            admin.displayDashboard(); // Polymorphic call
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": configureRoom(admin);         break;
                case "2": system.displayAllBookings();  break;
                case "3": overrideBooking(admin);       break;
                case "4": system.generateReport();      break;
                case "0": loggedIn = false;             break;
                default:  System.out.println("\n  [!] Invalid option.");
            }
        }
    }

    // =========================================================
    // SEARCH ROOMS (FR-01)
    // =========================================================
    private static void searchRooms() {
        System.out.println("\n--- SEARCH ROOMS ---");
        System.out.print("  Date (DD-MM-YYYY)      : ");
        String date = scanner.nextLine().trim();
        System.out.print("  Start Time (HH:MM)     : ");
        String time = scanner.nextLine().trim();
        System.out.print("  Number of Attendees    : ");
        String capStr = scanner.nextLine().trim();

        if (!isValidDate(date)) {
            System.out.println("[ERROR] Invalid date format. Please use DD-MM-YYYY (e.g. 25-12-2025).");
            return;
        }

        if (!time.matches("\\d{1,2}:\\d{2}")) {
            System.out.println("[ERROR] Invalid time format. Please use HH:MM (e.g. 09:00).");
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capStr);
            if (capacity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid capacity input. Enter a positive number.");
            return;
        }

        Room[] results = system.searchRooms(date, time, capacity);
        if (results.length == 0) {
            System.out.println("\n  [!] No rooms available for the selected criteria. Please try different dates or times.");
        } else {
            System.out.printf("%n  Found %d available room(s):%n", results.length);
            for (Room r : results) {
                r.displayRoomDetails();
            }
        }
    }

    // =========================================================
    // BOOK ROOM (FR-02, FR-03, FR-04)
    // =========================================================
    private static void bookRoom(Customer customer) {
        System.out.println("\n--- BOOK A ROOM ---");

        // Show available rooms first
        system.displayAllRooms();

        System.out.print("\n  Enter Room ID to book : ");
        String roomID = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Date (DD-MM-YYYY)     : ");
        String date = scanner.nextLine().trim();
        System.out.print("  Start Time (HH:MM)    : ");
        String startTime = scanner.nextLine().trim();
        System.out.print("  End Time   (HH:MM)    : ");
        String endTime = scanner.nextLine().trim();

        // Validate date format
        if (!isValidDate(date)) {
            System.out.println("[ERROR] Invalid date format. Please use DD-MM-YYYY (e.g. 25-12-2025).");
            return;
        }

        // Validate time format
        if (!startTime.matches("\\d{1,2}:\\d{2}") || !endTime.matches("\\d{1,2}:\\d{2}")) {
            System.out.println("[ERROR] Invalid time format. Please use HH:MM (e.g. 09:00).");
            return;
        }

        // Show confirmation summary
        Room room = system.findRoomByID(roomID);
        if (room == null) {
            System.out.println("[ERROR] Room not found.");
            return;
        }
        double hours = Booking.parseHours(startTime, endTime);
        if (hours <= 0) {
            System.out.println("[ERROR] End time must be after start time.");
            return;
        }
        if (hours > Booking.MAX_BOOKING_HOURS) {
            System.out.printf("[ERROR] Duration %.1f hrs exceeds the maximum of %d hours.%n",
                    hours, Booking.MAX_BOOKING_HOURS);
            return;
        }
        System.out.println("\n  --- BOOKING SUMMARY ---");
        System.out.printf("  Room       : %s (%s)%n", room.getRoomName(), room.getRoomTypeLabel());
        System.out.printf("  Date       : %s%n", date);
        System.out.printf("  Time       : %s - %s (%.1f hr)%n", startTime, endTime, hours);
        System.out.printf("  Total Cost : RM %.2f%n", room.getPricePerHour() * hours);
        System.out.print("\n  Confirm booking? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("  [!] Booking cancelled.");
            return;
        }

        Booking booking = system.createBooking(customer, roomID, date, startTime, endTime);
        if (booking != null) {
            System.out.println("\n  [SUCCESS] Booking Successful!");
            booking.displayBookingDetails();
        }
    }

    // =========================================================
    // VIEW MY BOOKINGS
    // =========================================================
    private static void viewMyBookings(Customer customer) {
        Booking[] myBookings = system.getBookingsByUser(customer);
        System.out.println("\n--- MY BOOKINGS ---");
        if (myBookings.length == 0) {
            System.out.println("  You have no active or past bookings.");
            return;
        }
        for (Booking b : myBookings) {
            b.displayBookingDetails();
        }
    }

    // =========================================================
    // CANCEL BOOKING
    // =========================================================
    private static void cancelMyBooking(Customer customer) {
        viewMyBookings(customer);
        System.out.print("\n  Enter Booking ID to cancel: ");
        String bookingID = scanner.nextLine().trim().toUpperCase();

        System.out.print("  Are you sure you want to cancel? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("  [!] Cancellation aborted.");
            return;
        }

        boolean result = system.cancelBooking(bookingID, customer);
        if (result) {
            System.out.println("  [SUCCESS] Your booking has been successfully cancelled.");
        }
    }

    // =========================================================
    // CONFIGURE ROOM (ADMIN)
    // =========================================================
    private static void configureRoom(Administrator admin) {
        System.out.println("\n--- CONFIGURE ROOM ---");
        System.out.println("  [1] Add New Room");
        System.out.println("  [2] Remove Room");
        System.out.println("  [3] View All Rooms");
        System.out.print("  Enter choice: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1": addNewRoom(); break;
            case "2": removeRoom(); break;
            case "3": system.displayAllRooms(); break;
            default:  System.out.println("  [!] Invalid option.");
        }
    }

    private static void addNewRoom() {
        System.out.println("\n  --- ADD NEW ROOM ---");
        System.out.println("  Room Types: [1] Standard  [2] Conference  [3] Executive");
        System.out.print("  Select type: ");
        String typeChoice = scanner.nextLine().trim();

        System.out.print("  Room ID    : ");
        String id = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Room Name  : ");
        String name = scanner.nextLine().trim();
        System.out.print("  Capacity   : ");
        int cap = 0;
        try { cap = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("[ERROR] Invalid capacity."); return; }
        System.out.print("  Location   : ");
        String loc = scanner.nextLine().trim();
        System.out.print("  Price/Hour : ");
        double price = 0;
        try { price = Double.parseDouble(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("[ERROR] Invalid price."); return; }

        if (id.isEmpty() || name.isEmpty() || loc.isEmpty()) {
            System.out.println("[ERROR] Please fill in all mandatory fields.");
            return;
        }

        Room newRoom = null;
        switch (typeChoice) {
            case "1": newRoom = new StandardRoom(id, name, cap, loc, price, true, false);    break;
            case "2": newRoom = new ConferenceRoom(id, name, cap, loc, price, true, false, true); break;
            case "3": newRoom = new ExecutiveRoom(id, name, cap, loc, price, true, false, false); break;
            default:  System.out.println("[ERROR] Invalid room type."); return;
        }

        boolean added = system.addRoom(newRoom);
        if (added) System.out.println("  [SUCCESS] Room configuration updated successfully.");
    }

    private static void removeRoom() {
        system.displayAllRooms();
        System.out.print("\n  Enter Room ID to remove: ");
        String id = scanner.nextLine().trim().toUpperCase();
        boolean removed = system.removeRoom(id);
        System.out.println(removed ? "  [SUCCESS] Room removed." : "  [ERROR] Room ID not found.");
    }

    // =========================================================
    // OVERRIDE BOOKING (ADMIN)
    // =========================================================
    private static void overrideBooking(Administrator admin) {
        system.displayAllBookings();
        System.out.print("\n  Enter Booking ID to override: ");
        String bookingID = scanner.nextLine().trim().toUpperCase();

        Booking b = system.findBookingByID(bookingID);
        if (b == null || !b.isActive()) {
            System.out.println("  [ERROR] Active booking not found.");
            return;
        }

        System.out.print("  Enter reason for override (mandatory): ");
        String reason = scanner.nextLine().trim();
        if (reason.isEmpty()) {
            System.out.println("  [ERROR] An override reason must be provided to notify the affected user.");
            return;
        }

        system.overrideBooking(bookingID, admin, reason);
        System.out.println("  [SUCCESS] Booking overridden successfully.");
    }

    // =========================================================
    // INPUT VALIDATION HELPERS
    // =========================================================
    private static boolean isValidDate(String date) {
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
    // BANNER
    // =========================================================
    private static void printBanner() {
        System.out.println("=========================================");
        System.out.println("     MEETING ROOM BOOKING SYSTEM");
        System.out.println("     DRC1213 - Object-Oriented Design");
        System.out.println("     & Implementation");
        System.out.println("     Universiti Malaysia Pahang");
        System.out.println("     Al-Sultan Abdullah");
        System.out.println("=========================================");
        System.out.println("  Team Members:");
        System.out.println("  RC25071 - Adriel Chong Shen Khai");
        System.out.println("  RC25293 - Muhammad Atiqullah");
        System.out.println("  RC25314 - Muhammad Arish Akmar");
        System.out.println("  RC25250 - Wan Muhammad Adam");
        System.out.println("=========================================");
    }
}