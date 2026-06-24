// ============================================================
// Class: StandardRoom
// Demonstrates: INHERITANCE - extends abstract Room
// Demonstrates: POLYMORPHISM - overrides abstract methods
// ============================================================
public class StandardRoom extends Room {

    private boolean hasWhiteboard;
    private boolean hasTV;

    public StandardRoom(String roomID, String roomName, int capacity,
                        String location, double pricePerHour,
                        boolean hasWhiteboard, boolean hasTV) {
        super(roomID, roomName, capacity, location, pricePerHour, "STANDARD");
        this.hasWhiteboard = hasWhiteboard;
        this.hasTV         = hasTV;
    }

    @Override
    public String getAmenitiesList() {
        StringBuilder sb = new StringBuilder();
        if (hasWhiteboard) sb.append("Whiteboard ");
        if (hasTV)         sb.append("TV ");
        return sb.length() > 0 ? sb.toString().trim() : "Basic";
    }

    @Override
    public String getRoomTypeLabel() {
        return "Standard Meeting Room";
    }

    public boolean hasWhiteboard() { return hasWhiteboard; }
    public boolean hasTV()         { return hasTV; }
}
