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
        // make basic users and one test event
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

    // TEST 1: Booking with available capacity should be Confirmed
    // Event E101 has capacity 2, only 1 user is booking so there is room
    // Expected result: booking status = 0 (Confirmed)
    @Test
    public void testBookingUnderCapacity() {
        // book U001 into E101 — event has 2 spots and 0 are taken so there is space
        Booking booking = manager.bookEvent("U001", "E101");

        // check that the booking was actually created (not null)
        assertNotNull("Booking should be created", booking);
        // check that status int is 0 which means Confirmed
        assertEquals("Booking should be Confirmed", 0, booking.getBookingStatusInt());
        // also check the string version returns "Confirmed"
        assertEquals("Booking status string should say Confirmed", "Confirmed", booking.getBookingStatus());
    }

    // TEST 2: Booking when event is full should go to Waitlist
    // Fill up E101 (capacity 2) with 2 users, then a 3rd tries to book
    // Expected result: 3rd booking status = 1 (Waitlisted)
    @Test
    public void testBookingWhenFullGoesToWaitlist() {
        // fill the event to max capacity (2 spots)
        manager.bookEvent("U001", "E101"); // takes spot 1
        manager.bookEvent("U002", "E101"); // takes spot 2, event is now full

        // U003 tries to book but event is full — should be waitlisted
        Booking waitlisted = manager.bookEvent("U003", "E101");

        // check booking was created (not null — it still gets created, just as waitlisted)
        assertNotNull("Waitlisted booking should be created", waitlisted);
        // check status int is 1 which means Waitlisted
        assertEquals("Booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());
        // also check the string version returns "Waitlisted"
        assertEquals("Booking status string should say Waitlisted", "Waitlisted", waitlisted.getBookingStatus());
    }

    // TEST 3: Cancelling a confirmed booking should promote the first waitlisted user
    // Fill event, waitlist U003, then cancel U001's confirmed booking
    // Expected result: U003 goes from Waitlisted (1) to Confirmed (0)
    @Test
    public void testCancelConfirmedPromotesWaitlisted() {
        // set up: 2 confirmed bookings and 1 waitlisted
        Booking b1 = manager.bookEvent("U001", "E101");       // confirmed (spot 1)
        manager.bookEvent("U002", "E101");                      // confirmed (spot 2)
        Booking waitlisted = manager.bookEvent("U003", "E101"); // waitlisted (event full)

        // verify U003 is waitlisted before we cancel anything
        assertEquals("Before cancel: waitlisted booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());

        // cancel U001's confirmed booking — this should free up a spot
        boolean cancelled = manager.cancelBooking(b1.getBookingId());

        // check the cancellation worked
        assertTrue("Cancel should succeed", cancelled);
        // check U001's booking is now Cancelled (status 2)
        assertEquals("Cancelled booking should be Cancelled", 2, b1.getBookingStatusInt());
        // check U003 got promoted from Waitlisted to Confirmed automatically
        assertEquals("Waitlisted booking should now be Confirmed", 0, waitlisted.getBookingStatusInt());
    }

    // TEST 4: Same user booking the same event twice should be blocked
    // U001 books E101 once (success), then tries again (should return null)
    // Expected result: second booking returns null (duplicate blocked)
    @Test
    public void testDuplicateBookingBlocked() {
        // first booking should work fine
        Booking first = manager.bookEvent("U001", "E101");
        assertNotNull("First booking should succeed", first);

        // second booking for SAME user + SAME event should be rejected
        Booking duplicate = manager.bookEvent("U001", "E101");
        // null means the booking was blocked
        assertNull("Duplicate booking should be blocked (null)", duplicate);
    }

    @Test
    public void testCancelEventCancelsAllBookings() {
        // cancelling event should cancel all bookings for that event
        Booking confirmed = manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");
        Booking waitlisted = manager.bookEvent("U003", "E101");

        boolean cancelled = eventHandler.eventHandlerCancel("E101");

        assertTrue("Event cancel should succeed", cancelled);
        assertEquals("Confirmed booking should be Cancelled", 2, confirmed.getBookingStatusInt());
        assertEquals("Waitlisted booking should be Cancelled", 2, waitlisted.getBookingStatusInt());
    }

    @Test
    public void testRebuildWaitlistFromSavedBookings() {
        // saved waitlisted bookings should rebuild in the right order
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

        // /error trapping make sure old confirmed booking can be cancelled
        boolean cancelled = localManager.cancelBooking("B0001");

        assertTrue("Cancel should succeed", cancelled);
        assertEquals("First waitlisted booking should be promoted first", 0, firstWaitlisted.getBookingStatusInt());
        assertEquals("Second waitlisted booking should stay waitlisted", 1, secondWaitlisted.getBookingStatusInt());
    }
}
