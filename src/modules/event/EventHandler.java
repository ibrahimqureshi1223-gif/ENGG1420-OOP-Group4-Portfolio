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

    //-------------------------------------------------
    public void listEvents(){
        //go through list, print out event details on a line using the getList
        for (int i = 0; i < eventList.size(); i++) {
            System.out.println(eventList.get(i).getList());

        }
    }

    //Cancel an event, set to false
    public boolean eventCancel(String eventId){

        //TODO may need to add error trapping
        return true;

    }







}//class
