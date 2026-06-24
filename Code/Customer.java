// ============================================================
// Class: Customer
// Demonstrates: INHERITANCE - extends abstract class User
// Demonstrates: POLYMORPHISM - overrides abstract methods
// ============================================================
public class Customer extends User {

    // --- Additional Customer-specific Encapsulated Fields ---
    private int totalBookings;

    // --- Constructor ---
    public Customer(String userID, String name, String username, String password) {
        super(userID, name, username, password, "CUSTOMER");
        this.totalBookings = 0;
    }

    // --- Polymorphic Overrides ---
    @Override
    public void displayDashboard() {
        System.out.println("\n=========================================");
        System.out.println("     CUSTOMER DASHBOARD");
        System.out.println("=========================================");
        System.out.printf("  Welcome, %s!%n", getName());
        System.out.println("  [1] Search Rooms");
        System.out.println("  [2] Book a Room");
        System.out.println("  [3] View My Bookings");
        System.out.println("  [4] Cancel a Booking");
        System.out.println("  [0] Logout");
        System.out.println("=========================================");
        System.out.print("  Enter choice: ");
    }

    @Override
    public String getRoleDescription() {
        return "Customer - Can search rooms, make and cancel bookings.";
    }

    // --- Customer-specific methods ---
    public void incrementBookings() { this.totalBookings++; }
    public void decrementBookings() { if (this.totalBookings > 0) this.totalBookings--; }

    // --- Getters & Setters ---
    public int getTotalBookings() { return totalBookings; }

    @Override
    public String toString() {
        return String.format("Customer[%s | %s | Bookings: %d]",
                getUserID(), getName(), totalBookings);
    }
}
