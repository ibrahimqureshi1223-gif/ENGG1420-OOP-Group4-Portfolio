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

    @Test
    public void testBookingUnderCapacity() {
        // if event has room booking should be confirmed
        Booking booking = manager.bookEvent("U001", "E101");

        assertNotNull("Booking should be created", booking);
        assertEquals("Booking should be Confirmed", 0, booking.getBookingStatusInt());
        assertEquals("Booking status string should say Confirmed", "Confirmed", booking.getBookingStatus());
    }

    @Test
    public void testBookingWhenFullGoesToWaitlist() {
        // if event is full next booking should go to waitlist
        // fill the event first
        manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");

        // this one should go to waitlist
        Booking waitlisted = manager.bookEvent("U003", "E101");

        assertNotNull("Waitlisted booking should be created", waitlisted);
        assertEquals("Booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());
        assertEquals("Booking status string should say Waitlisted", "Waitlisted", waitlisted.getBookingStatus());
    }

    @Test
    public void testCancelConfirmedPromotesWaitlisted() {
        // cancelling a confirmed booking should promote first waitlisted
        // make 2 confirmed and 1 waitlisted
        Booking b1 = manager.bookEvent("U001", "E101");
        manager.bookEvent("U002", "E101");
        Booking waitlisted = manager.bookEvent("U003", "E101");

        assertEquals("Before cancel: waitlisted booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());

        // cancel first confirmed booking
        boolean cancelled = manager.cancelBooking(b1.getBookingId());

        assertTrue("Cancel should succeed", cancelled);
        assertEquals("Cancelled booking should be Cancelled", 2, b1.getBookingStatusInt());
        assertEquals("Waitlisted booking should now be Confirmed", 0, waitlisted.getBookingStatusInt());
    }

    @Test
    public void testDuplicateBookingBlocked() {
        // same user should not be able to book same event twice
        Booking first = manager.bookEvent("U001", "E101");
        assertNotNull("First booking should succeed", first);

        Booking duplicate = manager.bookEvent("U001", "E101");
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
