package modules.waitlist;

import java.util.LinkedList;
import java.util.Queue;

import modules.booking.Booking;
import modules.event.Event;

public class Waitlist {

    private Event event;
    private Queue<Booking> waitlistQueue;

    public Waitlist(Event event) {
        this.event = event;
        this.waitlistQueue = new LinkedList<>();
    }

    public void addToWaitlist(Booking booking) {
        waitlistQueue.add(booking);
    }

    // Prints each booking in the waitlist (Phase 1 simple console output)
    public void viewWaitlist() {
        for (Booking booking : waitlistQueue) {
            System.out.println(booking); // uses booking.toString()
        }
    }
}
