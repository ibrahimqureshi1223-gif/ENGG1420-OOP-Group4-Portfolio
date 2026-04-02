package modules.booking;

import modules.event.*;
import modules.user.*;
import modules.waitlist.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BookingManager handles all booking operations and enforces the booking rules
 * defined in the project requirements. It acts as the service layer between
 * the UI and the data model (Booking, Event, User, Waitlist).
 *
 * Booking Rules Enforced:
 * - A user cannot book the same event twice (duplicate prevention)
 * - If an event has available capacity, booking status = Confirmed
 * - If an event is full, booking status = Waitlisted
 * - Booking limits per user type: Student (3), Staff (5), Guest (1)
 * - Cancelling a confirmed booking promotes the first waitlisted user
 */
public class BookingManager {

    // ArrayList to store all bookings in the system
    private ArrayList<Booking> bookings;

    // ArrayList of registered users (passed in from the main system)
    private ArrayList<User> users;

    // EventHandler to look up events by ID
    private EventHandler eventHandler;

    // ArrayList to store waitlists for each event
    private ArrayList<Waitlist> waitlists;

    // Auto-incrementing counter used to generate unique booking IDs
    private int nextBookingId;

    /**
     * Constructor - initializes the BookingManager with existing users and events.
     * @param users - list of all registered users in the system
     * @param eventHandler - the event handler containing all events
     */
    public BookingManager(ArrayList<User> users, EventHandler eventHandler) {
        this.users = users;
        this.eventHandler = eventHandler;
        this.bookings = new ArrayList<>();
        this.waitlists = new ArrayList<>();
        this.nextBookingId = 1;
    }

    /**
     * Books an event for a user while enforcing all booking rules.
     * Returns the created Booking object, or null if the booking is rejected.
     *
     * @param userId - the ID of the user making the booking
     * @param eventId - the ID of the event being booked
     * @return Booking object (Confirmed or Waitlisted), or null if rejected
     */
    public Booking bookEvent(String userId, String eventId) {

        // Look up the user and event objects by their IDs
        User user = findUser(userId);
        Event event = eventHandler.findEvent(eventId);

        // If either the user or event doesn't exist, reject the booking
        if (user == null || event == null) {
            return null;
        }

        // Cannot book a cancelled event - must be active
        if (!event.statusActive()) {
            return null;
        }

        // RULE: Duplicate booking prevention
        // Check if this user already has a non-cancelled booking for this event
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)
                    && b.getBookingStatusInt() != 2) {
                return null; // Block the duplicate
            }
        }

        // RULE: User type booking limits
        // Count how many confirmed bookings this user already has
        int maxBookings = getMaxBookings(user);
        int confirmedCount = 0;
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getBookingStatusInt() == 0) {
                confirmedCount++;
            }
        }

        // Generate a unique booking ID and timestamp
        String bookingId = "B" + String.format("%04d", nextBookingId++);
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        // Count how many confirmed bookings exist for this event (to check capacity)
        int eventConfirmed = 0;
        for (Booking b : bookings) {
            if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == 0) {
                eventConfirmed++;
            }
        }

        Booking booking;

        // RULE: Capacity check - Confirmed vs Waitlisted
        if (eventConfirmed < event.getCapacity()) {
            // Event has space available

            // But first check if user has reached their max confirmed bookings
            if (confirmedCount >= maxBookings) {
                return null; // User is at their booking limit
            }

            // Create a Confirmed booking (status = 0)
            booking = new Booking(bookingId, userId, eventId, createdAt, 0);
        } else {
            // Event is full - add to waitlist

            // Create a Waitlisted booking (status = 1)
            booking = new Booking(bookingId, userId, eventId, createdAt, 1);

            // Add to the event's waitlist queue (FIFO order)
            Waitlist wl = findOrCreateWaitlist(event);
            wl.addToWaitlist(booking);
        }

        // Add the booking to the master list and return it
        bookings.add(booking);
        return booking;
    }

    /**
     * Cancels a booking and handles waitlist promotion if needed.
     * If the cancelled booking was Confirmed, the first waitlisted user
     * is automatically promoted to Confirmed (FIFO order).
     *
     * @param bookingId - the ID of the booking to cancel
     * @return true if cancellation was successful, false otherwise
     */
    public boolean cancelBooking(String bookingId) {

        // Find the booking by ID
        Booking booking = findBooking(bookingId);

        // Cannot cancel if booking doesn't exist or is already cancelled
        if (booking == null || booking.getBookingStatusInt() == 2) {
            return false;
        }

        // Remember if this was a confirmed booking before we cancel it
        boolean wasConfirmed = booking.getBookingStatusInt() == 0;
        String eventId = booking.getEventId();

        // Set the booking status to Cancelled (status = 2)
        booking.setBookingStatus(2);

        // RULE: Waitlist promotion
        // If a confirmed booking was cancelled, promote the first waitlisted user
        if (wasConfirmed) {
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                // promoteFirst() removes the first person from the waitlist
                // and sets their booking status to Confirmed
                wl.promoteFirst();
            }
        } else {
            // If a waitlisted booking was cancelled, just remove it from the waitlist
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                wl.removeFromWaitlist();
            }
        }

        return true;
    }

    /**
     * Searches for a booking by its ID.
     * Uses linear search through the bookings ArrayList.
     *
     * @param bookingId - the booking ID to search for
     * @return the Booking object if found, null otherwise
     */
    public Booking findBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) {
                return b;
            }
        }
        return null;
    }

    // Getter for the bookings list
    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    // Getter for the waitlists list
    public ArrayList<Waitlist> getWaitlists() {
        return waitlists;
    }

    /**
     * Helper method to find a user by their ID.
     * Searches through the users ArrayList using linear search.
     */
    private User findUser(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Returns the maximum number of confirmed bookings allowed for a user
     * based on their type (polymorphism - getUserType() is overridden in each subclass).
     * Student = 3, Staff = 5, Guest = 1
     */
    private int getMaxBookings(User user) {
        switch (user.getUserType()) {
            case "Student": return 3;
            case "Staff": return 5;
            case "Guest": return 1;
            default: return 1;
        }
    }

    /**
     * Helper method to find the waitlist for a specific event.
     * Returns null if no waitlist exists for that event yet.
     */
    private Waitlist findWaitlist(String eventId) {
        for (Waitlist wl : waitlists) {
            if (wl.getEvent().getEventId().equals(eventId)) {
                return wl;
            }
        }
        return null;
    }

    /**
     * Finds the waitlist for an event, or creates a new one if it doesn't exist.
     * This is used when a booking needs to be waitlisted for the first time.
     */
    private Waitlist findOrCreateWaitlist(Event event) {
        Waitlist wl = findWaitlist(event.getEventId());
        if (wl == null) {
            wl = new Waitlist(event);
            waitlists.add(wl);
        }
        return wl;
    }
}
