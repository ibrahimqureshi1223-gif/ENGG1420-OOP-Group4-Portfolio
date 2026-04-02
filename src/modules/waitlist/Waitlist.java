package modules.waitlist;

// We need ArrayList to store the queue of waitlisted bookings
import java.util.*;

// Import the Booking class because waitlist contains bookings
import modules.booking.*;

// Import the Event class because each waitlist belongs to a specific event
import modules.event.*;


public class Waitlist {
    
    private Event event;
    
    private ArrayList<Booking> waitlistQueue;

    // The UI reads this and shows a popup to tell the user what happened
    private String lastPromotionMessage;


    public Waitlist(Event event) {
        this.event = event;
        // Create an empty ArrayList to hold the waitlisted bookings
        this.waitlistQueue = new ArrayList<Booking>();
        // Start with empty message, no promotions yet
        this.lastPromotionMessage = "";
    }

    //constructor 2, used when we got the waitlist from the database
    public Waitlist(Event event, ArrayList<Booking> waitlistQueue) {
        this.event = event;
        this.waitlistQueue = waitlistQueue;
        this.lastPromotionMessage = "";
    }

    
     // this method Adds a booking to the waitlist. 
     // if someone tries to add bbooking to an exsistied event, set their status to 1 (waitlisted) and add them to the queue.
    public void addToWaitlist(Booking booking) {
        // Status 1 means "Waitlisted" (0=Confirmed, 1=Waitlisted, 2=Cancelled)
        booking.setBookingStatus(1);
        // Add to the end of the queue - they're at the back of the line
        waitlistQueue.add(booking);
    }

    
     // Prints the waitlist to the console for debugging. Shows each person's position in line.
    public void viewWaitlist() {
        // Start counting positions from 1 (more user-friendly than 0)
        int i = 1;
        System.out.println("For event " + event.getEventId());
        // Loop through everyone in the queue
        for (Booking item : waitlistQueue) {
            System.out.println("User: " + item.getUserId() +
                    " Position: " + i + " Booking Time: " + item.getCreatedAt());
            i++;
        }
    }

    
     // for this method it remove people from the waitlist queue.
     // This happens when a user cancels their own waitlisted booking.remove that one person, everyone else stays in line.
      public void removeSpecificBooking(String bookingId) {
        // Loop through the queue looking for the booking with this ID
        for (int i = 0; i < waitlistQueue.size(); i++) {
            Booking b = waitlistQueue.get(i);
            // If we found the booking with matching ID
            if (b.getBookingId().equals(bookingId)) {
                // Remove just this one booking from the queue
                waitlistQueue.remove(i);
                // Stop looking - we found and removed it
                break;
            }
        }
    }

    
     // this method cleans up the waitlist by removing all cancelled bookings.
     // This goes through the entire queue and keeps only non-cancelled bookings. Status = 2 means cancelled, so we skip those.
    public void removeFromWaitlist() {
        // Create a new list to hold the bookings that are not cancelled
        ArrayList<Booking> newWaitlist = new ArrayList<>();

        // Go through each booking in the current queue
        for (int i = 0; i < waitlistQueue.size(); i++) {
            Booking booking = waitlistQueue.get(i);
            // Status 2 means cancelled, so we only add non-cancelled ones
            if (booking.getBookingStatusInt() != 2) {
                newWaitlist.add(booking);
            }
        }

        // Replace the old queue with the cleaned-up one
        waitlistQueue = newWaitlist;
    }

    // this method chnages the rank of the first booking in the waitlist to confirmed
    public void promoteFirst() {
        // First, check if there's anyone in the waitlist
        // If the queue is empty, there's no one to promote
        if (waitlistQueue.size() == 0) {
            return; // No one to promote, so just return without doing anything
        }
        
        // Get the first person in line 
        Booking promoted = waitlistQueue.get(0);
        
        // Remove them from the waitlist queue since they're now confirmed
        waitlistQueue.remove(0);
        
        // Change their booking status from waitlisted (1) to confirmed (0)
        promoted.setBookingStatus(0);
        
        // Create a message about the promotion so the UI can show a popup
        lastPromotionMessage = "Promoted " + promoted.getUserId() + " for event " + event.getEventId();
    }

    
     // Returns the last promotion message so the UI can display it.

    public String getLastPromotionMessage() {
        return lastPromotionMessage;
    }

    
     // Clears the promotion message after the UI has shown it.
    public void clearLastPromotionMessage() {
        lastPromotionMessage = "";
    }

    
     // Returns the event that this waitlist belongs to.

    public Event getEvent() {
        return event;
    }

    
     // Clears ALL entries from the waitlist.
    public void clearWaitlist() {
        // .clear() empties the entire ArrayList
        waitlistQueue.clear();
    }

    
    // this method Validates the waitlist by removing cancelled bookings and duplicates.
    public void validateWaitlist() {
        // Create a new list for valid bookings only
        ArrayList<Booking> validQueue = new ArrayList<Booking>();

        // Go through each booking in the waitlist
        for (Booking booking : waitlistQueue) {
            // Only keep non-cancelled bookings (status != 2)
            if (booking.getBookingStatusInt() != 2) {
                // Check if this user already exists in our valid queue
                boolean duplicate = false;
                for (Booking b : validQueue) {
                    if (b.getUserId().equals(booking.getUserId())) {
                        duplicate = true;
                        break;
                    }
                }
                // If not a duplicate, add to the valid queue
                if (!duplicate) {
                    validQueue.add(booking);
                }
            }
        }

        // Replace the old queue with the validated one
        waitlistQueue = validQueue;
    }
}
