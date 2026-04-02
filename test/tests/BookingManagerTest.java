package tests;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import modules.booking.*;
import modules.event.*;
import modules.user.*;
import modules.waitlist.*;
import java.util.*;

/**
 * JUnit test suite for BookingManager (Phase 2 - Section 4.2).
 * Tests the 4 core booking/waitlist rules required by the project:
 *
 * 1. Booking under capacity -> Confirmed
 * 2. Booking when full -> Waitlisted
 * 3. Cancel confirmed -> waitlist promotion
 * 4. Duplicate booking -> blocked
 *
 * Uses a Workshop event with capacity 2 so it's easy to fill up and test edge cases.
 */
public class BookingManagerTest {

    private ArrayList<User> users;
    private EventHandler eventHandler;
    private BookingManager manager;

    /**
     * setUp() runs before each test method.
     * Creates fresh test data so each test starts from a clean state.
     * - 3 Student users (U001, U002, U003)
     * - 1 Workshop event with capacity 2 (E101)
     * - A new BookingManager instance
     */
    @Before
    public void setUp() {
        // Create a list of test users (all Students for simplicity)
        users = new ArrayList<>();
        users.add(new Student("U001", "Alice", "alice@uoguelph.ca"));
        users.add(new Student("U002", "Bob", "bob@uoguelph.ca"));
        users.add(new Student("U003", "Charlie", "charlie@uoguelph.ca"));

        // Create an event handler and add a Workshop with capacity 2
        eventHandler = new EventHandler();
        Event workshop = new Workshop("E101", "Intro to Git", "2026-02-12T14:30",
                "Library 101", 2, true, "Version Control");
        eventHandler.addEvent(workshop);

        // Create the BookingManager with our test users and events
        manager = new BookingManager(users, eventHandler);
    }

    /**
     * Test 1: Booking under capacity -> Confirmed
     *
     * When an event has available seats (capacity not full),
     * a new booking should have status Confirmed (0).
     */
    @Test
    public void testBookingUnderCapacity() {
        // Book U001 into E101 (event has 2 spots, 0 taken = space available)
        Booking booking = manager.bookEvent("U001", "E101");

        // Verify the booking was created successfully
        assertNotNull("Booking should be created", booking);

        // Verify the status is Confirmed (int 0 = Confirmed)
        assertEquals("Booking should be Confirmed", 0, booking.getBookingStatusInt());
        assertEquals("Booking status string should say Confirmed", "Confirmed", booking.getBookingStatus());
    }

    /**
     * Test 2: Booking when full -> Waitlisted
     *
     * When the event is at full capacity, the next booking
     * should be automatically placed on the waitlist (status = Waitlisted).
     */
    @Test
    public void testBookingWhenFullGoesToWaitlist() {
        // Fill up the event to full capacity (2 spots)
        manager.bookEvent("U001", "E101"); // Spot 1 taken
        manager.bookEvent("U002", "E101"); // Spot 2 taken - event is now full

        // Third user tries to book - should be waitlisted since event is full
        Booking waitlisted = manager.bookEvent("U003", "E101");

        // Verify the booking was created but as Waitlisted
        assertNotNull("Waitlisted booking should be created", waitlisted);

        // Verify the status is Waitlisted (int 1 = Waitlisted)
        assertEquals("Booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());
        assertEquals("Booking status string should say Waitlisted", "Waitlisted", waitlisted.getBookingStatus());
    }

    /**
     * Test 3: Cancel confirmed booking -> first waitlisted gets promoted
     *
     * When a confirmed booking is cancelled, the first person on the
     * waitlist should be automatically promoted to Confirmed (FIFO order).
     * This tests the automatic promotion feature of the waitlist system.
     */
    @Test
    public void testCancelConfirmedPromotesWaitlisted() {
        // Set up: fill event and have one user on the waitlist
        Booking b1 = manager.bookEvent("U001", "E101");       // Confirmed (spot 1)
        manager.bookEvent("U002", "E101");                      // Confirmed (spot 2)
        Booking waitlisted = manager.bookEvent("U003", "E101"); // Waitlisted (event full)

        // Verify U003 is currently waitlisted before we cancel
        assertEquals("Before cancel: waitlisted booking should be Waitlisted", 1, waitlisted.getBookingStatusInt());

        // Cancel U001's confirmed booking - this should trigger promotion
        boolean cancelled = manager.cancelBooking(b1.getBookingId());

        // Verify the cancellation worked
        assertTrue("Cancel should succeed", cancelled);

        // Verify U001's booking is now Cancelled (status = 2)
        assertEquals("Cancelled booking should be Cancelled", 2, b1.getBookingStatusInt());

        // Verify U003 was automatically promoted from Waitlisted to Confirmed
        assertEquals("Waitlisted booking should now be Confirmed", 0, waitlisted.getBookingStatusInt());
    }

    /**
     * Test 4: Duplicate booking for same user/event -> blocked
     *
     * A user should not be able to book the same event twice.
     * The second booking attempt should return null (rejected).
     */
    @Test
    public void testDuplicateBookingBlocked() {
        // First booking for U001 on E101 should succeed
        Booking first = manager.bookEvent("U001", "E101");
        assertNotNull("First booking should succeed", first);

        // Second booking for the SAME user on the SAME event should be blocked
        Booking duplicate = manager.bookEvent("U001", "E101");
        assertNull("Duplicate booking should be blocked (null)", duplicate);
    }
}
