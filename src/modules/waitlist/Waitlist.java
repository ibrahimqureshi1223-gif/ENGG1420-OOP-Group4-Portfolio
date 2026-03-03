package modules.waitlist;

import java.util.*;
import modules.booking.*;
import modules.event.*;

public class Waitlist {
    private Event event;
    private Queue<Booking> waitlistQueue;

    public void addToWaitlist(Booking booking) {
        waitlistQueue.add(booking);
    }

    public void viewWaitlist() {
        for (Booking item : waitlistQueue) {
          //  waitlistQueue.print();
        }
    }
}
