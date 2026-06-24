// ============================================================
// Interface: Bookable
// Demonstrates: INTERFACE (Abstraction via Interface)
// Any class that can be booked must implement this contract.
// ============================================================
public interface Bookable {

    boolean checkAvailability(String date, String time);
    void    setAvailable(boolean status);
    String  getRoomSummary();
    double  getPricePerHour();
}
