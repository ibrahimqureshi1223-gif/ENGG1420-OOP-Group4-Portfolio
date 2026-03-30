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
}
