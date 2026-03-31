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
        eventHandler.setWaitlists(manager.getWaitlists());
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

    /**
     * Test 5: Cancel event -> all related bookings become cancelled
     */
    @Test
    public void testCancelEventCancelsAllBookings() {
        Booking confirmed = manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");
        Booking waitlisted = manager.bookEvent("U003", "E101");

        boolean cancelled = eventHandler.eventHandlerCancel("E101");

        assertTrue("Event cancel should succeed", cancelled);
        assertEquals("Confirmed booking should be Cancelled", 2, confirmed.getBookingStatusInt());
        assertEquals("Waitlisted booking should be Cancelled", 2, waitlisted.getBookingStatusInt());
    }

    /**
     * Test 6: Existing waitlisted bookings rebuild in correct order
     */
    @Test
    public void testRebuildWaitlistFromSavedBookings() {
        ArrayList<User> localUsers = new ArrayList<User>();
        localUsers.add(new Student("U010", "Dan", "dan@uoguelph.ca"));
        localUsers.add(new Student("U011", "Emma", "emma@uoguelph.ca"));
        localUsers.add(new Student("U012", "Faye", "faye@uoguelph.ca"));

        EventHandler localHandler = new EventHandler();
        localHandler.addUser(localUsers.get(0));
        localHandler.addUser(localUsers.get(1));
        localHandler.addUser(localUsers.get(2));

        Event event = new Workshop("E200", "Saved Event", "2026-04-01T10:00",
                "Room 100", 1, true, "Testing");
        localHandler.addEvent(event);

        Booking confirmed = new Booking("B0001", "U010", "E200", "2026-04-01T09:00", 0);
        Booking firstWaitlisted = new Booking("B0002", "U011", "E200", "2026-04-01T09:05", 1);
        Booking secondWaitlisted = new Booking("B0003", "U012", "E200", "2026-04-01T09:10", 1);

        localHandler.addBooking(confirmed);
        localHandler.addBooking(firstWaitlisted);
        localHandler.addBooking(secondWaitlisted);

        BookingManager localManager = new BookingManager(localUsers, localHandler);

        boolean cancelled = localManager.cancelBooking("B0001");

        assertTrue("Cancel should succeed", cancelled);
        assertEquals("First waitlisted booking should be promoted first", 0, firstWaitlisted.getBookingStatusInt());
        assertEquals("Second waitlisted booking should stay waitlisted", 1, secondWaitlisted.getBookingStatusInt());
    }
}
