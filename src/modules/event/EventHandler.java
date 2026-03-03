package modules.event;

import java.util.*;

public class EventHandler {

    private ArrayList<Event> eventList;
    //Create array list attribute to store event data,
    // array list chosen as the number of events is variable and dynamic
    //Stores objects of event class, NOTE: (Returns Event type)

    public EventHandler(){
        eventList = new ArrayList<Event>();
        //empty ArrayList for defualt constructor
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

    public void searchEvent(String eventName){


        String desiredEvent = eventName.toLowerCase(); //event we want

        for (int i = 0; i < eventList.size(); i++) {


            String temp = eventList.get(i).getTitle().toLowerCase(); //temp variable that holds the desired event

            if(temp.contains(desiredEvent)){ //compare each index stored in temp to the desiredEvent
                System.out.println(eventList.get(i).getList()); //get the list of the event at i
            }

        }
    }


    public void eventFilter(String eventType){

        for (int i = 0; i < eventList.size(); i++) {

            //if event at index's event type equals the desired event type
            if(eventList.get(i).getEventType().equals(eventType)){
                System.out.println(eventList.get(i).getList());
            }
        }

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
        return true; //event was canceled

    }







}//class
