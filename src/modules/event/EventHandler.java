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
        //empty ArrayList for defualt constructor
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

        //if event does not exist trap error and return false
        if(booking == null){
            return false;
        }

        //Does bookingId already exist? if so do not create another booking
        if (findEvent(booking.getBookingId()) != null){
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
        if (findEvent(user.getUserId()) != null){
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

    public ArrayList<Event> searchEventsByTitle(String eventName) {
        ArrayList<Event> results = new ArrayList<>();

        if (eventName == null || eventName.trim().isEmpty()) {
            results.addAll(eventList);
            return results;
        }

        String desiredEvent = eventName.trim().toLowerCase();

        for (int i = 0; i < eventList.size(); i++) {
            String temp = eventList.get(i).getTitle().toLowerCase();
            if (temp.contains(desiredEvent)) {
                results.add(eventList.get(i));
            }
        }

        return results;
    }


    public ArrayList<Event> filterEventsByType(String eventType) {
        ArrayList<Event> results = new ArrayList<>();

        if (eventType == null || eventType.equalsIgnoreCase("All")) {
            results.addAll(eventList);
            return results;
        }

        for (int i = 0; i < eventList.size(); i++) {
            if (eventList.get(i).getEventType().equalsIgnoreCase(eventType)) {
                results.add(eventList.get(i));
            }
        }

        return results;
    }

    // setter for waitlists so BookingManager can share waitlists with EventHandler
    public void setWaitlists(ArrayList<Waitlist> waitlists) {
        this.waitlists = waitlists;
    }


    //-------------------------------------------------
    public void listEvents(){
        //go through list, print out event details on a line using the getList
        for (int i = 0; i < eventList.size(); i++) {
            System.out.println(eventList.get(i).getList());

        }
    }

    //Cancel an event, set to false
    public boolean eventHandlerCancel(String eventId){

        //find event that needs to be cancelled, if it does not exist return false
        Event event = findEvent(eventId);
        if (event == null){
            return false; //event was not canceled
        }

        event.statusCancelled();

        // clear the waitlist for this cancelled event
        for (int i = 0; i < waitlists.size(); i++) {
            Waitlist wl = waitlists.get(i);
            if (wl.getEvent().getEventId().equals(eventId)) {
                wl.clearWaitlist();
                break;
            }
        }

        return true; //event was canceled

    }

    public ArrayList<Event> searchEventsByTitle(String eventName) {
        ArrayList<Event> results = new ArrayList<Event>();

        // /error trapping
        if (eventName == null || eventName.trim().equals("")) {
            return results;
        }

        String desiredEvent = eventName.toLowerCase();

        for (int i = 0; i < eventList.size(); i++) {
            String temp = eventList.get(i).getTitle().toLowerCase();

            if (temp.contains(desiredEvent)) {
                results.add(eventList.get(i));
            }
        }

        return results;
    }

    public ArrayList<Event> filterEventsByType(String eventType) {
        ArrayList<Event> results = new ArrayList<Event>();

        // /error trapping
        if (eventType == null || eventType.trim().equals("")) {
            return results;
        }

        for (int i = 0; i < eventList.size(); i++) {
            if (eventList.get(i).getEventType().equalsIgnoreCase(eventType)) {
                results.add(eventList.get(i));
            }
        }

        return results;
    }

}//class
