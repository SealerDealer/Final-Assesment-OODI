// ============================================================
// Class: Administrator
// Demonstrates: INHERITANCE - extends abstract class User
// Demonstrates: POLYMORPHISM - overrides abstract methods
// ============================================================
public class Administrator extends User {

    // --- Additional Admin-specific Encapsulated Fields ---
    private String adminCode;
    private int    overridesPerformed;

    // --- Constructor ---
    public Administrator(String userID, String name, String username,
                         String password, String adminCode) {
        super(userID, name, username, password, "ADMIN");
        this.adminCode          = adminCode;
        this.overridesPerformed = 0;
    }

    // --- Polymorphic Overrides ---
    @Override
    public void displayDashboard() {
        System.out.println("\n=========================================");
        System.out.println("     ADMINISTRATOR DASHBOARD");
        System.out.println("=========================================");
        System.out.printf("  Welcome, Admin %s!%n", getName());
        System.out.println("  [1] Configure Room (Add/Edit/Remove)");
        System.out.println("  [2] View All Bookings");
        System.out.println("  [3] Override a Booking");
        System.out.println("  [4] Generate Report");
        System.out.println("  [0] Logout");
        System.out.println("=========================================");
        System.out.print("  Enter choice: ");
    }

    @Override
    public String getRoleDescription() {
        return "Administrator - Can configure rooms, override bookings, and generate reports.";
    }

    // --- Admin-specific methods ---
    public void logOverride() { this.overridesPerformed++; }

    // --- Getters ---
    public String getAdminCode()         { return adminCode; }
    public int    getOverridesPerformed(){ return overridesPerformed; }

    @Override
    public String toString() {
        return String.format("Admin[%s | %s | Overrides: %d]",
                getUserID(), getName(), overridesPerformed);
    }
}
