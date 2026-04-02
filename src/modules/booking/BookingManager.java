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

    // constructor, sets up the BookingManager when the app starts
    public BookingManager(ArrayList<User> users, EventHandler eventHandler) {
        this.users = users;
        this.eventHandler = eventHandler;
        this.bookings = eventHandler.getAllBookings();
        this.waitlists = new ArrayList<>();
        this.nextBookingId = bookings.size() + 1;

        // rebuild waitlists from saved booking data
        // when the app loads, bookings with status 1 (waitlisted) need to be
        // put back into their event's waitlist queue in the correct order
        rebuildWaitlists();
    }

    // main method for creating a new booking
    // checks all the rules: user exists, event exists, not already booked,
    // user type limits, and event capacity
    // if event has space -> booking is CONFIRMED (status 0)
    // if event is FULL -> booking goes to WAITLIST (status 1)
    public Booking bookEvent(String userId, String eventId) {
        User user = findUser(userId);
        Event event = eventHandler.findEvent(eventId);

        if (user == null || event == null) {
            return null;
        }

        // event must be active, cancelled events can't be booked
        if (!event.statusActive()) {
            return null;
        }

        // duplicate check: same user + same event (non-cancelled)
        // status 2 means cancelled, so we skip those
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)
                    && b.getBookingStatusInt() != 2) {
                return null; // already booked this event!
            }
        }

        // user limit check: different user types have different limits
        // students = 3 max, staff = 5 max, guests = 1 max
        int maxBookings = getMaxBookings(user);
        int confirmedCount = 0;
        // count how many confirmed bookings this user already has
        // status 0 means confirmed
        for (Booking b : bookings) {
            if (b.getUserId().equals(userId) && b.getBookingStatusInt() == 0) {
                confirmedCount++;
            }
        }

        // create unique booking ID using the counter
        // format is B followed by 4 digits (B0001, B0002, etc.)
        String bookingId = "B" + String.format("%04d", nextBookingId++);
        
        // get current date and time for booking timestamp
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        // capacity check: count how many confirmed bookings this event already has
        // status 0 means confirmed
        int eventConfirmed = 0;
        for (Booking b : bookings) {
            if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == 0) {
                eventConfirmed++;
            }
        }

        Booking booking;

        // if event has available capacity, confirm the booking
        if (eventConfirmed < event.getCapacity()) {
            // but first check if user is at their booking limit
            if (confirmedCount >= maxBookings) {
                return null; // user already has max confirmed bookings
            }
            // create confirmed booking (status 0 = confirmed)
            booking = new Booking(bookingId, userId, eventId, createdAt, 0);
        } else {
            // event is FULL - add to waitlist instead
            // create waitlisted booking (status 1 = waitlisted)
            booking = new Booking(bookingId, userId, eventId, createdAt, 1);
            
            // find or create the waitlist for this event
            Waitlist wl = findOrCreateWaitlist(event);
            
            // add this booking to the waitlist queue
            // they go to the back of the line (first come, first served)
            wl.addToWaitlist(booking);
        }

        bookings.add(booking);
        return booking;
    }

    // cancels a booking and handles the waitlist if needed
    // if we cancel a CONFIRMED booking:
    //   - the first person on waitlist gets promoted to confirmed
    //   - this fills the now-empty spot
    // if we cancel a WAITLISTED booking:
    //   - just remove that one person from waitlist
    //   - other waitlisted people stay in line
    public boolean cancelBooking(String bookingId) {
        Booking booking = findBooking(bookingId);
        
        // can't cancel if booking doesn't exist or is already cancelled (status 2)
        if (booking == null || booking.getBookingStatusInt() == 2) {
            return false;
        }

        // remember if this was a confirmed booking before we cancel it
        // status 0 means confirmed
        boolean wasConfirmed = booking.getBookingStatusInt() == 0;
        String eventId = booking.getEventId();

        // set booking status to 2 (cancelled)
        booking.setBookingStatus(2);

        // if it was a confirmed booking, we need to promote someone from waitlist
        if (wasConfirmed) {
            // find the waitlist for this event
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                // promote the first person in line to confirmed!
                // this is the core waitlist behavior
                wl.promoteFirst();
            }
        } else {
            // it was a waitlisted booking - just remove that one person
            // don't promote anyone because no confirmed spot opened up
            Waitlist wl = findWaitlist(eventId);
            if (wl != null) {
                // remove only this specific booking from the waitlist queue
                wl.removeSpecificBooking(booking.getBookingId());
            }
        }

        return true;
    }

    // looks up a booking by its ID
    public Booking findBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) {
                return b;
            }
        }
        return null;
    }

    // returns the list of all bookings
    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    // returns the list of all waitlists
    // used by Main.java to connect waitlists to EventHandler
    public ArrayList<Waitlist> getWaitlists() {
        return waitlists;
    }

    // looks up a user by their ID
    private User findUser(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    // returns max bookings allowed for a user type
    // students: 3, staff: 5, guests: 1
    private int getMaxBookings(User user) {
        switch (user.getUserType()) {
            case "Student": return 3;
            case "Staff": return 5;
            case "Guest": return 1;
            default: return 1;
        }
    }

    // finds the waitlist for a specific event
    // searches through our waitlists list to find one matching the event ID
    private Waitlist findWaitlist(String eventId) {
        for (Waitlist wl : waitlists) {
            if (wl.getEvent().getEventId().equals(eventId)) {
                return wl;
            }
        }
        return null;
    }

    // finds existing waitlist for an event, or creates a new one if it doesn't exist
    private Waitlist findOrCreateWaitlist(Event event) {
        // first try to find an existing waitlist
        Waitlist wl = findWaitlist(event.getEventId());
        if (wl == null) {
            // no waitlist exists yet - create a new one for this event
            wl = new Waitlist(event);
            waitlists.add(wl);
        }
        return wl;
    }

    // this is CRITICAL for file persistence!
    // when app loads from saved CSV files, we have bookings with status 1 (waitlisted)
    // but waitlist objects don't exist yet
    // this method rebuilds all waitlists by finding waitlisted bookings
    // and putting them back in the right order (oldest first)
    private void rebuildWaitlists() {
        // first, collect all waitlisted bookings (status = 1)
        ArrayList<Booking> waitlistedBookings = new ArrayList<Booking>();

        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            if (booking.getBookingStatusInt() == 1) {
                waitlistedBookings.add(booking);
            }
        }

        // sort by booking time so waitlist order is oldest first (FCFS)
        // using bubble sort to arrange by createdAt timestamp
        for (int i = 0; i < waitlistedBookings.size(); i++) {
            for (int j = 0; j < waitlistedBookings.size() - 1; j++) {
                String t1 = waitlistedBookings.get(j).getCreatedAt();
                String t2 = waitlistedBookings.get(j + 1).getCreatedAt();

                // if t1 is later than t2, swap them (we want oldest first)
                if (t1.compareTo(t2) > 0) {
                    Booking temp = waitlistedBookings.get(j);
                    waitlistedBookings.set(j, waitlistedBookings.get(j + 1));
                    waitlistedBookings.set(j + 1, temp);
                }
            }
        }

        // now add each waitlisted booking to its event's waitlist in order
        for (int i = 0; i < waitlistedBookings.size(); i++) {
            Booking booking = waitlistedBookings.get(i);
            Event event = eventHandler.findEvent(booking.getEventId());

            // only add to waitlist if event exists and is still active
            if (event != null && event.statusActive()) {
                Waitlist wl = findOrCreateWaitlist(event);
                wl.addToWaitlist(booking);
            }
        }
    }
}
