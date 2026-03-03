package modules.waitlist;
import java.util.*;
import modules.booking.*;
import modules.event.*;

public class Waitlist {
    private Event event;
    private ArrayList<Booking> waitlistQueue;

    private String lastPromotionMessage; // for the UI pop up

    public Waitlist(Event event) {
        this.event = event;
        this.waitlistQueue = new ArrayList<Booking>(); // Initialize empty queue
        this.lastPromotionMessage = "";
    }

    public Waitlist(Event event, ArrayList<Booking> waitlistQueue) {
        this.event = event;
        this.waitlistQueue = waitlistQueue;
        this.lastPromotionMessage = "";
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
        ArrayList<Booking> newWaitlist = new ArrayList<Booking>();

        for (Booking booking : waitlistQueue) {
            if (booking.getBookingStatusInt() != 2) {
                newWaitlist.add(booking);
            }
        }

        waitlistQueue = newWaitlist;
    }

    public void promoteFirst() {
        Booking promoted = waitlistQueue.removeFirst();
        if (promoted != null) {
            promoted.setBookingStatus(0);
            lastPromotionMessage = "Promoted " + promoted.getUserId() + " for event " + event.getEventId();
        }
    }

    // added this method so that UI read messages
    public String getLastPromotionMessage() {
        return lastPromotionMessage;
    }

    // added this method to clear popup after showing up
    public void clearLastPromotionMessage() {
        lastPromotionMessage = "";
    }

    // added this to match so that UI can match waitlist to eventid
    public Event getEvent() {
        return event;
    }

    public void validateWaitlist() {
        ArrayList<Booking> validQueue = new ArrayList<Booking>();

        for (Booking booking : waitlistQueue) {
            if (booking.getBookingStatusInt() != 2) {
                boolean duplicate = false;
                for (Booking b : validQueue) {
                    if (b.getUserId().equals(booking.getUserId())) {
                        duplicate = true;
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
