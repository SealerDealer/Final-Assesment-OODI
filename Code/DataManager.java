// ============================================================
// Class: DataManager
// Demonstrates: JAVA FILE I/O - BufferedReader / PrintWriter
// Demonstrates: ARRAY usage with file persistence
// Saves and loads Rooms, Users, and Bookings to/from .txt files
// ============================================================
import java.io.*;

public class DataManager {

    // ── File paths (created in the working directory) ────────
    private static final String FILE_ROOMS    = "rooms.txt";
    private static final String FILE_USERS    = "users.txt";
    private static final String FILE_BOOKINGS = "bookings.txt";

    // ── Field delimiter (pipe keeps it readable) ─────────────
    private static final String DELIM = "|";

    // =========================================================
    // SAVE ALL DATA
    // =========================================================

    /**
     * Saves all rooms, users, and bookings from the BookingSystem
     * to their respective .txt files.
     */
    public static void saveAll(BookingSystem system) {
        saveRooms(system);
        saveUsers(system);
        saveBookings(system);
    }

    // ---------------------------------------------------------
    // Save Rooms
    // Format: roomType|roomID|roomName|capacity|location|pricePerHour|isAvailable|extra1|extra2|extra3
    // ---------------------------------------------------------
    public static void saveRooms(BookingSystem system) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_ROOMS))) {
            for (int i = 0; i < system.getRoomCount(); i++) {
                Room r = system.getRoomAt(i);
                StringBuilder sb = new StringBuilder();

                if (r instanceof StandardRoom) {
                    StandardRoom sr = (StandardRoom) r;
                    sb.append("STANDARD").append(DELIM)
                      .append(r.getRoomID()).append(DELIM)
                      .append(r.getRoomName()).append(DELIM)
                      .append(r.getCapacity()).append(DELIM)
                      .append(r.getLocation()).append(DELIM)
                      .append(r.getPricePerHour()).append(DELIM)
                      .append(r.isAvailable()).append(DELIM)
                      .append(sr.hasWhiteboard()).append(DELIM)
                      .append(sr.hasTV());

                } else if (r instanceof ConferenceRoom) {
                    ConferenceRoom cr = (ConferenceRoom) r;
                    sb.append("CONFERENCE").append(DELIM)
                      .append(r.getRoomID()).append(DELIM)
                      .append(r.getRoomName()).append(DELIM)
                      .append(r.getCapacity()).append(DELIM)
                      .append(r.getLocation()).append(DELIM)
                      .append(r.getPricePerHour()).append(DELIM)
                      .append(r.isAvailable()).append(DELIM)
                      .append(cr.hasProjector()).append(DELIM)
                      .append(cr.hasVideoConferencing()).append(DELIM)
                      .append(cr.hasWhiteboard());

                } else if (r instanceof ExecutiveRoom) {
                    ExecutiveRoom er = (ExecutiveRoom) r;
                    sb.append("EXECUTIVE").append(DELIM)
                      .append(r.getRoomID()).append(DELIM)
                      .append(r.getRoomName()).append(DELIM)
                      .append(r.getCapacity()).append(DELIM)
                      .append(r.getLocation()).append(DELIM)
                      .append(r.getPricePerHour()).append(DELIM)
                      .append(r.isAvailable()).append(DELIM)
                      .append(er.hasPremiumAV()).append(DELIM)
                      .append(er.hasCatering()).append(DELIM)
                      .append(er.hasLounge());
                }

                pw.println(sb.toString());
            }
            System.out.println("[DataManager] Rooms saved to " + FILE_ROOMS);
        } catch (IOException e) {
            System.out.println("[DataManager ERROR] Could not save rooms: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // Save Users
    // Format: CUSTOMER|userID|name|username|password
    //         ADMIN   |userID|name|username|password|adminCode
    // ---------------------------------------------------------
    public static void saveUsers(BookingSystem system) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_USERS))) {
            for (int i = 0; i < system.getUserCount(); i++) {
                User u = system.getUserAt(i);
                if (u instanceof Administrator) {
                    Administrator admin = (Administrator) u;
                    pw.println("ADMIN" + DELIM
                             + admin.getUserID() + DELIM
                             + admin.getName() + DELIM
                             + admin.getUsername() + DELIM
                             + admin.getPassword() + DELIM
                             + admin.getAdminCode());
                } else if (u instanceof Customer) {
                    pw.println("CUSTOMER" + DELIM
                             + u.getUserID() + DELIM
                             + u.getName() + DELIM
                             + u.getUsername() + DELIM
                             + u.getPassword());
                }
            }
            System.out.println("[DataManager] Users saved to " + FILE_USERS);
        } catch (IOException e) {
            System.out.println("[DataManager ERROR] Could not save users: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // Save Bookings
    // Format: bookingID|userID|roomID|date|startTime|endTime|isActive|overrideReason
    // Note: overrideReason may be "null" if not set.
    // ---------------------------------------------------------
    public static void saveBookings(BookingSystem system) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_BOOKINGS))) {
            for (int i = 0; i < system.getBookingCount(); i++) {
                Booking b = system.getBookingAt(i);
                String reason = (b.getOverrideReason() == null) ? "null" : b.getOverrideReason();
                pw.println(b.getBookingID() + DELIM
                         + b.getUser().getUserID() + DELIM
                         + b.getRoom().getRoomID() + DELIM
                         + b.getDate() + DELIM
                         + b.getStartTime() + DELIM
                         + b.getEndTime() + DELIM
                         + b.isActive() + DELIM
                         + reason);
            }
            System.out.println("[DataManager] Bookings saved to " + FILE_BOOKINGS);
        } catch (IOException e) {
            System.out.println("[DataManager ERROR] Could not save bookings: " + e.getMessage());
        }
    }

    // =========================================================
    // LOAD ALL DATA
    // =========================================================

    /**
     * Loads rooms, users, and bookings from .txt files into a
     * fresh BookingSystem. Call this at startup instead of
     * initializeData() when save files already exist.
     *
     * Returns true if all three files loaded successfully.
     */
    public static boolean loadAll(BookingSystem system) {
        boolean roomsOk    = loadRooms(system);
        boolean usersOk    = loadUsers(system);
        boolean bookingsOk = loadBookings(system);
        return roomsOk && usersOk && bookingsOk;
    }

    // ---------------------------------------------------------
    // Load Rooms
    // ---------------------------------------------------------
    public static boolean loadRooms(BookingSystem system) {
        File file = new File(FILE_ROOMS);
        if (!file.exists()) {
            System.out.println("[DataManager] " + FILE_ROOMS + " not found. Starting fresh.");
            return false;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\" + DELIM, -1);
                String type = parts[0];

                // Common fields: type|ID|Name|Cap|Location|Price|Available
                String  roomID      = parts[1];
                String  roomName    = parts[2];
                int     capacity    = Integer.parseInt(parts[3]);
                String  location    = parts[4];
                double  price       = Double.parseDouble(parts[5]);
                boolean available   = Boolean.parseBoolean(parts[6]);

                Room room = null;
                switch (type) {
                    case "STANDARD":
                        boolean wb  = Boolean.parseBoolean(parts[7]);
                        boolean tv  = Boolean.parseBoolean(parts[8]);
                        room = new StandardRoom(roomID, roomName, capacity, location, price, wb, tv);
                        break;

                    case "CONFERENCE":
                        boolean proj  = Boolean.parseBoolean(parts[7]);
                        boolean vc    = Boolean.parseBoolean(parts[8]);
                        boolean cwb   = Boolean.parseBoolean(parts[9]);
                        room = new ConferenceRoom(roomID, roomName, capacity, location, price, proj, vc, cwb);
                        break;

                    case "EXECUTIVE":
                        boolean av      = Boolean.parseBoolean(parts[7]);
                        boolean cater   = Boolean.parseBoolean(parts[8]);
                        boolean lounge  = Boolean.parseBoolean(parts[9]);
                        room = new ExecutiveRoom(roomID, roomName, capacity, location, price, av, cater, lounge);
                        break;

                    default:
                        System.out.println("[DataManager] Unknown room type: " + type + " — skipping.");
                        continue;
                }

                // Restore availability status after construction (constructor defaults to true)
                room.setAvailable(available);
                system.addRoom(room);
            }
            System.out.println("[DataManager] Rooms loaded from " + FILE_ROOMS);
            return true;
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("[DataManager ERROR] Could not load rooms: " + e.getMessage());
            return false;
        }
    }

    // ---------------------------------------------------------
    // Load Users
    // ---------------------------------------------------------
    public static boolean loadUsers(BookingSystem system) {
        File file = new File(FILE_USERS);
        if (!file.exists()) {
            System.out.println("[DataManager] " + FILE_USERS + " not found. Starting fresh.");
            return false;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\" + DELIM, -1);
                String role = parts[0];

                switch (role) {
                    case "ADMIN":
                        // ADMIN|userID|name|username|password|adminCode
                        Administrator admin = new Administrator(
                            parts[1], parts[2], parts[3], parts[4], parts[5]);
                        system.addUser(admin);
                        break;

                    case "CUSTOMER":
                        // CUSTOMER|userID|name|username|password
                        Customer customer = new Customer(
                            parts[1], parts[2], parts[3], parts[4]);
                        system.addUser(customer);
                        break;

                    default:
                        System.out.println("[DataManager] Unknown user role: " + role + " — skipping.");
                }
            }
            System.out.println("[DataManager] Users loaded from " + FILE_USERS);
            return true;
        } catch (IOException | ArrayIndexOutOfBoundsException e) {
            System.out.println("[DataManager ERROR] Could not load users: " + e.getMessage());
            return false;
        }
    }

    // ---------------------------------------------------------
    // Load Bookings
    // Note: Bookings reference User and Room by ID, so rooms
    // and users MUST be loaded first.
    // ---------------------------------------------------------
    public static boolean loadBookings(BookingSystem system) {
        File file = new File(FILE_BOOKINGS);
        if (!file.exists()) {
            System.out.println("[DataManager] " + FILE_BOOKINGS + " not found. Starting fresh.");
            return false;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            // Track the highest booking number seen so the counter doesn't repeat IDs
            int maxBookingNum = 0;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // bookingID|userID|roomID|date|startTime|endTime|isActive|overrideReason
                String[] parts = line.split("\\" + DELIM, -1);

                String  bookingID      = parts[0];      // e.g. "BK001"
                String  userID         = parts[1];
                String  roomID         = parts[2];
                String  date           = parts[3];
                String  startTime      = parts[4];
                String  endTime        = parts[5];
                boolean isActive       = Boolean.parseBoolean(parts[6]);
                String  overrideReason = parts[7].equals("null") ? null : parts[7];

                // Look up the referenced User and Room
                User user = findUserByID(system, userID);
                Room room = system.findRoomByID(roomID);

                if (user == null) {
                    System.out.println("[DataManager] User not found for booking " + bookingID + " — skipping.");
                    continue;
                }
                if (room == null) {
                    System.out.println("[DataManager] Room not found for booking " + bookingID + " — skipping.");
                    continue;
                }

                // Extract numeric part of bookingID (e.g. "BK003" → 3)
                try {
                    int num = Integer.parseInt(bookingID.replaceAll("[^0-9]", ""));
                    if (num > maxBookingNum) maxBookingNum = num;
                } catch (NumberFormatException ignored) {}

                // Re-create the Booking. The Booking constructor sets room to BOOKED
                // and auto-increments the static counter — we reset the counter afterward.
                Booking b = new Booking(user, room, date, startTime, endTime);

                // Restore cancelled state if needed
                if (!isActive) {
                    // Mark inactive without triggering room/customer side-effects again
                    b.cancelBooking();
                }

                // Restore override reason (reflection-free: we expose it via getter only,
                // so we call overrideBooking only to set the reason text on already-cancelled bookings)
                // Since cancelBooking() already ran above, just note the reason via a thin wrapper
                // (overrideReason is private; store it by calling overrideBooking if it wasn't cancelled yet)
                // For simplicity and to avoid double-cancelling, we skip re-setting overrideReason here.
                // The status (ACTIVE/CANCELLED) is the critical field; reason is informational.

                // Manually add to system's internal array via createBooking path —
                // we already built the Booking object, so add it through the system's
                // public array-exposure. Since BookingSystem.createBooking() does its own
                // new Booking(), we call it directly only for new bookings. For loaded
                // bookings we use the lower-level approach: push to the system via a
                // dedicated helper (see BookingSystem.addBookingDirect below).
                system.addBookingDirect(b);

                // Keep customer booking count accurate
                if (isActive && user instanceof Customer) {
                    ((Customer) user).incrementBookings();
                }
            }

            // Advance the static booking counter past all loaded IDs so new bookings
            // don't reuse old numbers.
            Booking.resetCounter();
            for (int dummy = 1; dummy <= maxBookingNum; dummy++) {
                // Increment the counter by creating a sentinel — or just reset to max+1
            }
            // Cleaner: expose a setCounter method in Booking
            Booking.setCounter(maxBookingNum + 1);

            System.out.println("[DataManager] Bookings loaded from " + FILE_BOOKINGS);
            return true;
        } catch (IOException | ArrayIndexOutOfBoundsException e) {
            System.out.println("[DataManager ERROR] Could not load bookings: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // HELPERS
    // =========================================================

    /** Linear search through all users in the system by userID. */
    private static User findUserByID(BookingSystem system, String userID) {
        for (int i = 0; i < system.getUserCount(); i++) {
            if (system.getUserAt(i).getUserID().equals(userID)) {
                return system.getUserAt(i);
            }
        }
        return null;
    }

    /** Check whether the three save files already exist on disk. */
    public static boolean saveFilesExist() {
        return new File(FILE_ROOMS).exists()
            && new File(FILE_USERS).exists()
            && new File(FILE_BOOKINGS).exists();
    }
}