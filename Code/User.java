// ============================================================
// Abstract Class: User
// Demonstrates: ABSTRACTION - cannot be instantiated directly
// Demonstrates: ENCAPSULATION - private fields with getters/setters
// ============================================================
public abstract class User {

    // --- Encapsulated Fields ---
    private String userID;
    private String name;
    private String username;
    private String password;
    private String role; // "CUSTOMER" or "ADMIN"

    // --- Constructor ---
    public User(String userID, String name, String username, String password, String role) {
        this.userID   = userID;
        this.name     = name;
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // --- Abstract Methods (must be overridden by subclasses) ---
    public abstract void displayDashboard();
    public abstract String getRoleDescription();

    // --- Getters ---
    public String getUserID()   { return userID; }
    public String getName()     { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public String getRole()     { return role; }

    // --- Setters ---
    public void setName(String name)         { this.name = name; }
    public void setPassword(String password) { this.password = password; }

    // --- Concrete shared method ---
    public void displayProfile() {
        System.out.println("=========================================");
        System.out.println("  User Profile");
        System.out.println("=========================================");
        System.out.printf("  ID       : %s%n", userID);
        System.out.printf("  Name     : %s%n", name);
        System.out.printf("  Username : %s%n", username);
        System.out.printf("  Role     : %s%n", role);
        System.out.println("=========================================");
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", role, name, username);
    }
}
