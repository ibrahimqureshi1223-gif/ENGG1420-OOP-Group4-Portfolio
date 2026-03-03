package modules.waitlist;
import modules.booking.Booking;
import modules.event.Event;
import java.util.*;

import java.util.*;
import modules.booking.*;
import modules.event.*;

public class Waitlist {
    private Event event;
    private Queue<Booking> waitlistQueue;

    public Waitlist(Event event) {
        this.event = event;
        this.waitlistQueue = new LinkedList<>();  // Initialize empty queue
    }

    public Waitlist(Event event, Queue<Booking> waitlistQueue) {
        this.event = event;
        this.waitlistQueue = waitlistQueue;
    }

    public void addToWaitlist(Booking booking) {
        booking.setBookingStatus(1);
        waitlistQueue.add(booking);
    }

    public void viewWaitlist() {
        int i = 1;
        System.out.println("For event " + event.getEventId());
        for (Booking item : waitlistQueue) {
            System.out.println("User: " + item.getUserId() +
                    " Position: " + i + " Booking Time: " + item.getCreatedAt());
            i++;
        }
    }

    public void removeFromWaitlist() {
        Queue<Booking> newWaitlist = new LinkedList<>();

        for (Booking booking : waitlistQueue) {
            if (booking.getBookingStatusInt() != 2) {
                newWaitlist.add(booking);
            }
        }

        waitlistQueue = newWaitlist;
    }

    public void promoteFirst() {
        Booking promoted = waitlistQueue.poll();
        if (promoted != null) {
            promoted.setBookingStatus(0);
        }
    }

    public void validateWaitlist() {
        Queue<Booking> validQueue = new LinkedList<>();

        for (Booking booking : waitlistQueue) {
            if (booking.getBookingStatusInt() != 2) {
                boolean duplicate = false;
                for (Booking b : validQueue) {
                    if (b.getUserId().equals(booking.getUserId())) {
                        duplicate = true;
                        System.out.println("Removed duplicate: " + booking.getUserId());
                        break;
                    }
                }
                if (!duplicate) {
                    validQueue.add(booking);
                }
            }
        }

        waitlistQueue = validQueue;
    }
}
