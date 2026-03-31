package modules.booking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import modules.event.*;
import modules.user.*;
import modules.waitlist.*;

public class BookingManager {
    private ArrayList<Booking> bookings;
    private ArrayList<User> users;
    private EventHandler eventHandler;
    private ArrayList<Waitlist> waitlists;
    private int nextBookingId;

    public BookingManager(ArrayList<User> users, EventHandler eventHandler) {
        // use the same lists already loaded in the program
        this.users = eventHandler.getAllUsers();
        this.eventHandler = eventHandler;
        this.bookings = eventHandler.getAllBookings();
        this.waitlists = new ArrayList<>();
        this.nextBookingId = bookings.size() + 1;
    }

    public Booking bookEvent(String userId, String eventId) {
        User user = findUser(userId);
        Event event = eventHandler.findEvent(eventId);

        if (user == null || event == null) {
            return null;
        }

        // Event must be active
        if (!event.statusActive()) {
            return null;
        }

        // Duplicate booking check: same user + same event (non-cancelled)
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)
                    && b.getBookingStatusInt() != 2) {
                return null;
            }
        }

        // Check user type booking limits (confirmed bookings only)
        int maxBookings = getMaxBookings(user);
        int confirmedCount = 0;
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getBookingStatusInt() == 0) {
                confirmedCount++;
            }
        }

        String bookingId = "B" + String.format("%04d", nextBookingId++);
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        // Count confirmed bookings for this event to check capacity
        int eventConfirmed = 0;
        for (Booking b : bookings) {
            if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == 0) {
                eventConfirmed++;
            }
        }

        Booking booking;

        if (eventConfirmed < event.getCapacity()) {
            // Has capacity — but check if user is at their confirmed limit
            if (confirmedCount >= maxBookings) {
                return null; // user at max confirmed bookings
            }
            booking = new Booking(bookingId, userId, eventId, createdAt, 0); // Confirmed
        } else {
            // Event full — waitlist
            booking = new Booking(bookingId, userId, eventId, createdAt, 1); // Waitlisted
            Waitlist wl = findOrCreateWaitlist(event);
            wl.addToWaitlist(booking);
        }

        bookings.add(booking);
        return booking;
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking == null || booking.getBookingStatusInt() == 2) {
            return false;
        }

        boolean wasConfirmed = booking.getBookingStatusInt() == 0;
        String eventId = booking.getEventId();

        booking.setBookingStatus(2); // Cancelled

        // If it was confirmed, promote first waitlisted
        if (wasConfirmed) {
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                wl.promoteFirst();
            }
        } else {
            // Was waitlisted — remove just this one booking from waitlist
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                wl.removeSpecificBooking(booking.getBookingId());
            }
        }

        return true;
    }

    public Booking findBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    public ArrayList<Waitlist> getWaitlists() {
        return waitlists;
    }

    private User findUser(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    private int getMaxBookings(User user) {
        switch (user.getUserType()) {
            case "Student": return 3;
            case "Staff": return 5;
            case "Guest": return 1;
            default: return 1;
        }
    }

    private Waitlist findWaitlist(String eventId) {
        for (Waitlist wl : waitlists) {
            if (wl.getEvent().getEventId().equals(eventId)) {
                return wl;
            }
        }
        return null;
    }

    private Waitlist findOrCreateWaitlist(Event event) {
        Waitlist wl = findWaitlist(event.getEventId());
        if (wl == null) {
            wl = new Waitlist(event);
            waitlists.add(wl);
        }
        return wl;
    }
}
