package modules.event;

import modules.booking.Booking;
import modules.user.User;
import modules.waitlist.Waitlist;
import java.util.*;

public class EventHandler {

    public ArrayList<Event> eventList;
    private ArrayList<User> userList = new ArrayList<>();
    private ArrayList<Booking> bookingList = new ArrayList<>();
    private ArrayList<Waitlist> waitlists;
    //Create array list attribute to store event data,
    // array list chosen as the number of events is variable and dynamic
    //Stores objects of event class, NOTE: (Returns Event type)

    public EventHandler(){
        eventList = new ArrayList<Event>();
        userList = new ArrayList<User>();
        bookingList = new ArrayList<Booking>();
        waitlists = new ArrayList<Waitlist>();
        // empty ArrayList for defualt constructor
    }

    public ArrayList<User> getAllUsers() {
        return userList;
    }

    public ArrayList<Event> getAllEvents() {
        return eventList;
    }

    public ArrayList<Booking> getAllBookings() {
        return bookingList;
    }

    public boolean addBooking(Booking booking){

        //if booking is null return false
        if(booking == null){
            return false;
        }

        //check if bookingId already exist if so do not create another booking
        if (findBooking(booking.getBookingId()) != null){
            return  false;
        }

        //if it doesnt exist, add booking to list and return true.
        bookingList.add(booking);
        return true;

    }

    public boolean addUser(User user){

        //if event does not exist trap error and return false
        if(user == null){
            return false;
        }

        //Does userId already exist? if so do not create another user
        if (findUser(user.getUserId()) != null){
            return  false;
        }

        //if it doesnt exist, add user to list and return true.
        userList.add(user);
        return true;

    }


    //-------------------------------------------------


    public boolean addEvent(Event event){

        //if event does not exist trap error and return false
        if(event == null){
            return false;
        }

        //Does eventId already exist? if so do not create another event
        if (findEvent(event.getEventId()) != null){
            return  false;
        }

        //if it doesnt exist, add event to list and return true.
        eventList.add(event);
        return true;

    }

    public Event findEvent(String eventId){

        //search through array to find eventid
        for (int i = 0; i < eventList.size(); i++) {

            //look at event id at I, see if it equals the event id we want
            if (eventList.get(i).getEventId().equals(eventId)){
                return eventList.get(i);

            }

        }

        return null; //nothing found

    }

    public Booking findBooking(String bookingId){

        //search through array to find bookingid
        for (int i = 0; i < bookingList.size(); i++) {

            //look at booking id at I, see if it equals the booking id we want
            if (bookingList.get(i).getBookingId().equals(bookingId)){
                return bookingList.get(i);

            }

        }

        return null; //nothing found

    }

    public User findUser(String userId){

        //search through array to find userid
        for (int i = 0; i < userList.size(); i++) {

            //look at user id at I, see if it equals the user id we want
            if (userList.get(i).getUserId().equals(userId)){
                return userList.get(i);

            }

        }

        return null; //nothing found

    }

    public void removeBooking(Booking booking) {
        bookingList.remove(booking);
    }

    public boolean updateEvent(String eventId, String title, String dateTime, String location, int capacity){

        Event event = findEvent(eventId);//create object with desired id

        if(event == null){//error trapping
            return  false;
        }

        event.setTitle(title);
        event.setDateTime(dateTime);
        event.setLocation((location));
        event.setCapacity(capacity);

        return true;//successful
    }

    // searches events by title and returns a list of matches
    // supports partial matching so you dont need the full title
    public ArrayList<Event> searchEventsByTitle(String eventName) {
        ArrayList<Event> results = new ArrayList<>();

        // if the search box was empty, just return all events
        if (eventName == null || eventName.trim().isEmpty()) {
            results.addAll(eventList);
            return results;
        }

        // convert to lowercase so the search is not case-sensitive
        String desiredEvent = eventName.trim().toLowerCase();

        // go through each event and check if the title contains the search text
        for (int i = 0; i < eventList.size(); i++) {
            String temp = eventList.get(i).getTitle().toLowerCase();
            if (temp.contains(desiredEvent)) {
                results.add(eventList.get(i)); // add to results if it matches
            }
        }

        return results;
    }


    // filters events by their type (Workshop, Seminar, Concert)
    // if "All" is selected, returns the full list
    public ArrayList<Event> filterEventsByType(String eventType) {
        ArrayList<Event> results = new ArrayList<>();

        // if no type selected or "All" chosen, return everything
        if (eventType == null || eventType.equalsIgnoreCase("All")) {
            results.addAll(eventList);
            return results;
        }

        // go through events and only keep ones that match the selected type
        for (int i = 0; i < eventList.size(); i++) {
            if (eventList.get(i).getEventType().equalsIgnoreCase(eventType)) {
                results.add(eventList.get(i));
            }
        }

        return results;
    }

    // setter for waitlists so BookingManager can share waitlists with EventHandler
    // this is called by Main.java after creating BookingManager
    // we need this so EventHandler can access waitlists when events are cancelled
    public void setWaitlists(ArrayList<Waitlist> waitlists) {
        this.waitlists = waitlists;
    }


    public void listEvents(){
        //go through list, print out event details on a line using the getList
        for (int i = 0; i < eventList.size(); i++) {
            System.out.println(eventList.get(i).getList());

        }
    }

    // cancels an event and clears its waitlist
    // this is called when the admin clicks "Cancel Selected" in the Event UI
    // what happens:
    // 1. mark the event as cancelled (status = false)
    // 2. cancel all bookings for this event (set status to 2)
    // 3. clear the waitlist for this event (everyone is removed)
    public boolean eventHandlerCancel(String eventId){

        // find the event we want to cancel
        Event event = findEvent(eventId);
        if (event == null){
            return false; // event doesn't exist, can't cancel
        }

        // mark the event as cancelled
        // this prevents new bookings for this event
        event.statusCancelled();

        // cancel all active bookings for this event
        // we go through all bookings and cancel any that belong to this event
        // status 2 means cancelled
        for (int i = 0; i < bookingList.size(); i++) {
            Booking booking = bookingList.get(i);
            // if this booking is for the cancelled event and not already cancelled
            if (booking.getEventId().equals(eventId) && booking.getBookingStatusInt() != 2) {
                booking.setBookingStatus(2); // set to cancelled
            }
        }

        // CLEAR THE WAITLIST for this cancelled event
        // this is KEY - when an event is cancelled, everyone on the waitlist
        // is removed because the event isn't happening anymore
        for (int i = 0; i < waitlists.size(); i++) {
            Waitlist wl = waitlists.get(i);
            // check if this waitlist belongs to the event we're cancelling
            if (wl.getEvent().getEventId().equals(eventId)) {
                wl.clearWaitlist(); // remove everyone from the waitlist
                break; // found it, no need to keep looking
            }
        }

        return true; // event was successfully cancelled

    }

}//class
