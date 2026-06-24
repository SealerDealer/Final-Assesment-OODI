// ============================================================
// Abstract Class: Room
// Demonstrates: ABSTRACTION - abstract class with abstract method
// Demonstrates: ENCAPSULATION - private fields
// Demonstrates: INTERFACE IMPLEMENTATION - implements Bookable
// ============================================================
public abstract class Room implements Bookable {

    // --- Encapsulated Fields ---
    private String  roomID;
    private String  roomName;
    private int     capacity;
    private String  location;
    private boolean isAvailable;
    private double  pricePerHour;
    private String  roomType; // "STANDARD", "CONFERENCE", "EXECUTIVE"

    // --- Constructor ---
    public Room(String roomID, String roomName, int capacity,
                String location, double pricePerHour, String roomType) {
        this.roomID       = roomID;
        this.roomName     = roomName;
        this.capacity     = capacity;
        this.location     = location;
        this.isAvailable  = true;
        this.pricePerHour = pricePerHour;
        this.roomType     = roomType;
    }

    // --- Abstract method: subclasses describe their amenities ---
    public abstract String getAmenitiesList();
    public abstract String getRoomTypeLabel();

    // --- Bookable Interface Implementations ---
    @Override
    public boolean checkAvailability(String date, String time) {
        return isAvailable;
    }

    @Override
    public void setAvailable(boolean status) {
        this.isAvailable = status;
    }

    @Override
    public double getPricePerHour() {
        return pricePerHour;
    }

    @Override
    public String getRoomSummary() {
        return String.format("%-6s | %-20s | Cap: %-3d | %-10s | RM%.2f/hr | %s",
                roomID, roomName, capacity, location,
                pricePerHour, isAvailable ? "AVAILABLE" : "BOOKED");
    }

    // --- Getters ---
    public String  getRoomID()      { return roomID; }
    public String  getRoomName()    { return roomName; }
    public int     getCapacity()    { return capacity; }
    public String  getLocation()    { return location; }
    public boolean isAvailable()    { return isAvailable; }
    public String  getRoomType()    { return roomType; }

    // --- Setters ---
    public void setRoomName(String roomName)      { this.roomName = roomName; }
    public void setCapacity(int capacity)         { this.capacity = capacity; }
    public void setLocation(String location)      { this.location = location; }
    public void setPricePerHour(double price)     { this.pricePerHour = price; }

    // --- Display full details ---
    public void displayRoomDetails() {
        System.out.println("  +-----------------------------------------+");
        System.out.printf ("  | Room ID   : %-28s|%n", roomID);
        System.out.printf ("  | Name      : %-28s|%n", roomName);
        System.out.printf ("  | Type      : %-28s|%n", getRoomTypeLabel());
        System.out.printf ("  | Capacity  : %-28s|%n", capacity + " persons");
        System.out.printf ("  | Location  : %-28s|%n", location);
        System.out.printf ("  | Price     : %-28s|%n", String.format("RM %.2f/hour", pricePerHour));
        System.out.printf ("  | Amenities : %-28s|%n", getAmenitiesList());
        System.out.printf ("  | Status    : %-28s|%n", isAvailable ? "AVAILABLE" : "BOOKED");
        System.out.println("  +-----------------------------------------+");
    }

    @Override
    public String toString() {
        return getRoomSummary();
    }
}
