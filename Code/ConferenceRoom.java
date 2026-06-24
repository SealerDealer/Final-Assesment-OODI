// ============================================================
// Class: ConferenceRoom
// Demonstrates: INHERITANCE - extends abstract Room
// Demonstrates: POLYMORPHISM - overrides abstract methods
// ============================================================
public class ConferenceRoom extends Room {

    private boolean hasProjector;
    private boolean hasVideoConferencing;
    private boolean hasWhiteboard;

    public ConferenceRoom(String roomID, String roomName, int capacity,
                          String location, double pricePerHour,
                          boolean hasProjector, boolean hasVideoConferencing,
                          boolean hasWhiteboard) {
        super(roomID, roomName, capacity, location, pricePerHour, "CONFERENCE");
        this.hasProjector         = hasProjector;
        this.hasVideoConferencing = hasVideoConferencing;
        this.hasWhiteboard        = hasWhiteboard;
    }

    @Override
    public String getAmenitiesList() {
        StringBuilder sb = new StringBuilder();
        if (hasProjector)         sb.append("Projector ");
        if (hasVideoConferencing) sb.append("VideoConf ");
        if (hasWhiteboard)        sb.append("Whiteboard ");
        return sb.length() > 0 ? sb.toString().trim() : "Standard";
    }

    @Override
    public String getRoomTypeLabel() {
        return "Conference Room";
    }

    public boolean hasProjector()         { return hasProjector; }
    public boolean hasVideoConferencing() { return hasVideoConferencing; }
    public boolean hasWhiteboard()        { return hasWhiteboard; }
}
