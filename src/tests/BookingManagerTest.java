package tests;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import modules.booking.*;
import modules.event.*;
import modules.user.*;
import modules.waitlist.*;
import java.util.*;

public class BookingManagerTest {

    private ArrayList<User> users;
    private EventHandler eventHandler;
    private BookingManager manager;

    @Before
    public void setUp() {
        users = new ArrayList<>();
        users.add(new Student("U001", "Alice", "alice@uoguelph.ca"));
        users.add(new Student("U002", "Bob", "bob@uoguelph.ca"));
        users.add(new Student("U003", "Charlie", "charlie@uoguelph.ca"));

        eventHandler = new EventHandler();

        // Event with capacity 2 — easy to fill up for testing
        Event workshop = new Workshop("E101", "Intro to Git", "2026-02-12T14:30",
                "Library 101", 2, true, "Version Control");
        eventHandler.addEvent(workshop);

        manager = new BookingManager(users, eventHandler);
    }

    /**
     * Test 1: Booking under capacity -> Confirmed
     * When an event has available seats, the booking status should be Confirmed (0).
     */
    @Test
    public void testBookingUnderCapacity() {
        Booking booking = manager.bookEvent("U001", "E101");

        assertNotNull("Booking should be created", booking);
        assertEquals("Booking should be Confirmed", 0, booking.getBookingStatusInt());
        assertEquals("Booking status string should say Confirmed", "Confirmed", booking.getBookingStatus());
    }

    /**
     * Test 2: Booking when full -> Waitlisted
     * When the event is at capacity, the next booking should be Waitlisted (1).
     */
    @Test
    public void testBookingWhenFullGoesToWaitlist() {
        // Fill up the event (capacity = 2)
        manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");

        // Third booking should be waitlisted
        Booking waitlisted = manager.bookEvent("U003", "E101");

        assertNotNull("Waitlisted booking should be created", waitlisted);
        assertEquals("Booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());
        assertEquals("Booking status string should say Waitlisted", "Waitlisted", waitlisted.getBookingStatus());
    }

    /**
     * Test 3: Cancel confirmed booking -> first waitlisted gets promoted
     * When a confirmed booking is cancelled, the first person on the waitlist
     * should be automatically promoted to Confirmed.
     */
    @Test
    public void testCancelConfirmedPromotesWaitlisted() {
        // Fill event and waitlist one user
        Booking b1 = manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");
        Booking waitlisted = manager.bookEvent("U003", "E101");

        assertEquals("Before cancel: waitlisted booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());

        // Cancel the first confirmed booking
        boolean cancelled = manager.cancelBooking(b1.getBookingId());

        assertTrue("Cancel should succeed", cancelled);
        assertEquals("Cancelled booking should be Cancelled", 2, b1.getBookingStatusInt());
        assertEquals("Waitlisted booking should now be Confirmed", 0, waitlisted.getBookingStatusInt());
    }

    /**
     * Test 4: Duplicate booking for same user/event -> blocked
     * A user should not be able to book the same event twice.
     */
    @Test
    public void testDuplicateBookingBlocked() {
        Booking first = manager.bookEvent("U001", "E101");
        assertNotNull("First booking should succeed", first);

        Booking duplicate = manager.bookEvent("U001", "E101");
        assertNull("Duplicate booking should be blocked (null)", duplicate);
    }
}
