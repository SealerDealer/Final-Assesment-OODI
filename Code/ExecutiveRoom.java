// ============================================================
// Class: ExecutiveRoom
// Demonstrates: INHERITANCE - extends abstract Room
// Demonstrates: POLYMORPHISM - overrides abstract methods
// ============================================================
public class ExecutiveRoom extends Room {

    private boolean hasPremiumAV;
    private boolean hasCatering;
    private boolean hasLounge;

    public ExecutiveRoom(String roomID, String roomName, int capacity,
                         String location, double pricePerHour,
                         boolean hasPremiumAV, boolean hasCatering, boolean hasLounge) {
        super(roomID, roomName, capacity, location, pricePerHour, "EXECUTIVE");
        this.hasPremiumAV = hasPremiumAV;
        this.hasCatering  = hasCatering;
        this.hasLounge    = hasLounge;
    }

    @Override
    public String getAmenitiesList() {
        StringBuilder sb = new StringBuilder();
        if (hasPremiumAV) sb.append("PremiumAV ");
        if (hasCatering)  sb.append("Catering ");
        if (hasLounge)    sb.append("Lounge ");
        return sb.length() > 0 ? sb.toString().trim() : "Premium";
    }

    @Override
    public String getRoomTypeLabel() {
        return "Executive Suite";
    }

    public boolean hasPremiumAV() { return hasPremiumAV; }
    public boolean hasCatering()  { return hasCatering; }
    public boolean hasLounge()    { return hasLounge; }
}
