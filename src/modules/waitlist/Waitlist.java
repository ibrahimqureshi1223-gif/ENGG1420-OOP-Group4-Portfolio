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

    // remove one specific booking from waitlist by its booking id
    // this is used when a user cancels their waitlisted booking
    public void removeSpecificBooking(String bookingId) {
        for (int i = 0; i < waitlistQueue.size(); i++) {
            Booking b = waitlistQueue.get(i);
            if (b.getBookingId().equals(bookingId)) {
                waitlistQueue.remove(i);
                break; // stop after finding and removing the one we want
            }
        }
    }

    // this method removes all cancelled bookings from waitlist
    // used for cleaning up the waitlist
    public void removeFromWaitlist() {
        ArrayList<Booking> newWaitlist = new ArrayList<Booking>();

        for (int i = 0; i < waitlistQueue.size(); i++) {
            Booking booking = waitlistQueue.get(i);
            // status 2 means cancelled, so we skip those
            if (booking.getBookingStatusInt() != 2) {
                newWaitlist.add(booking);
            }
        }

        waitlistQueue = newWaitlist;
    }

    // promote the first person in waitlist to confirmed booking
    // this happens when someone cancels their confirmed booking
    public void promoteFirst() {
        // first check if waitlist has anyone in it
        if (waitlistQueue.size() == 0) {
            return; // no one to promote, so just return
        }
        
        // get the first person in line (position 0)
        Booking promoted = waitlistQueue.get(0);
        
        // remove them from waitlist
        waitlistQueue.remove(0);
        
        // change their status to confirmed (0 means confirmed)
        promoted.setBookingStatus(0);
        
        // save message so UI can show popup
        lastPromotionMessage = "Promoted " + promoted.getUserId() + " for event " + event.getEventId();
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

    // clear all entries from waitlist when event is cancelled
    public void clearWaitlist() {
        waitlistQueue.clear();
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
