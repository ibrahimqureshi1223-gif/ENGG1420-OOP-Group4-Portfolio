package modules.booking;

import modules.event.*;
import modules.user.*;
import modules.waitlist.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BookingManager {
    private ArrayList<Booking> bookings;
    private ArrayList<User> users;
    private EventHandler eventHandler;
    private ArrayList<Waitlist> waitlists;
    private int nextBookingId;

    public BookingManager(ArrayList<User> users, EventHandler eventHandler) {
        this.users = users;
        this.eventHandler = eventHandler;
        this.bookings = new ArrayList<>();
        this.waitlists = new ArrayList<>();
        this.nextBookingId = 1;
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
