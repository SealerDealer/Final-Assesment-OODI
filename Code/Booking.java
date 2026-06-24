// ============================================================
// Class: Booking
// Demonstrates: ENCAPSULATION - all fields private
// Demonstrates: ASSOCIATION - linked to User and Room objects
// Demonstrates: COMPOSITION - Booking cannot exist without Room & User
// ============================================================
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {

    // --- Constants ---
    public static final int    MAX_BOOKING_HOURS = 4;
    private static int         bookingCounter    = 1;

    // --- Encapsulated Fields ---
    private String        bookingID;
    private User          user;         // Association with User
    private Room          room;         // Association with Room (Composition)
    private String        date;
    private String        startTime;
    private String        endTime;
    private double        totalHours;
    private double        totalPrice;
    private boolean       isActive;
    private String        checkInDate;
    private String        overrideReason; // set if admin overrides

    // --- Constructor ---
    public Booking(User user, Room room, String date, String startTime, String endTime) {
        this.bookingID     = String.format("BK%03d", bookingCounter++);
        this.user          = user;
        this.room          = room;
        this.date          = date;
        this.startTime     = startTime;
        this.endTime       = endTime;
        this.totalHours    = parseHours(startTime, endTime);
        this.totalPrice    = room.getPricePerHour() * totalHours;
        this.isActive      = true;
        this.checkInDate   = LocalDateTime.now()
                                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        this.overrideReason = null;

        // FR-04: update room availability immediately
        room.setAvailable(false);
    }

    // --- Parse hours from HH:MM format. Returns -1 on bad input. ---
    public static double parseHours(String start, String end) {
        if (start == null || end == null
                || !start.matches("\\d{1,2}:\\d{2}")
                || !end.matches("\\d{1,2}:\\d{2}")) {
            return -1;
        }
        String[] sParts = start.split(":");
        String[] eParts = end.split(":");
        int startMins = Integer.parseInt(sParts[0]) * 60 + Integer.parseInt(sParts[1]);
        int endMins   = Integer.parseInt(eParts[0]) * 60 + Integer.parseInt(eParts[1]);
        return (endMins - startMins) / 60.0;
    }

    // --- Cancel booking (restores room availability) ---
    public void cancelBooking() {
        this.isActive = false;
        room.setAvailable(true);
        if (user instanceof Customer) {
            ((Customer) user).decrementBookings();
        }
    }

    // --- Admin override ---
    public void overrideBooking(String reason) {
        this.overrideReason = reason;
        cancelBooking();
        if (user instanceof Administrator) {
            ((Administrator) user).logOverride();
        }
    }

    // --- Display booking details ---
    public void displayBookingDetails() {
        System.out.println("  +------------------------------------------+");
        System.out.printf ("  | Booking ID  : %-27s|%n", bookingID);
        System.out.printf ("  | Customer    : %-27s|%n", user.getName());
        System.out.printf ("  | Room        : %-27s|%n", room.getRoomName());
        System.out.printf ("  | Date        : %-27s|%n", date);
        System.out.printf ("  | Time        : %-27s|%n", startTime + " - " + endTime);
        System.out.printf ("  | Duration    : %-27s|%n", totalHours + " hour(s)");
        System.out.printf ("  | Total Price : %-27s|%n", String.format("RM %.2f", totalPrice));
        System.out.printf ("  | Status      : %-27s|%n", isActive ? "ACTIVE" : "CANCELLED");
        System.out.printf ("  | Booked At   : %-27s|%n", checkInDate);
        if (overrideReason != null) {
            System.out.printf("  | Override    : %-27s|%n", overrideReason);
        }
        System.out.println("  +------------------------------------------+");
    }

    // --- Getters ---
    public String  getBookingID()      { return bookingID; }
    public User    getUser()           { return user; }
    public Room    getRoom()           { return room; }
    public String  getDate()           { return date; }
    public String  getStartTime()      { return startTime; }
    public String  getEndTime()        { return endTime; }
    public double  getTotalHours()     { return totalHours; }
    public double  getTotalPrice()     { return totalPrice; }
    public boolean isActive()          { return isActive; }
    public String  getCheckInDate()    { return checkInDate; }
    public String  getOverrideReason() { return overrideReason; }

    public static void resetCounter()        { bookingCounter = 1; }
    public static void setCounter(int value) { bookingCounter = value; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s %s-%s | RM%.2f | %s",
                bookingID, user.getName(), room.getRoomName(),
                date, startTime, endTime, totalPrice,
                isActive ? "ACTIVE" : "CANCELLED");
    }
}