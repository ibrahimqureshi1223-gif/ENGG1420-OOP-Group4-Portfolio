package modules.event;

public class Event {
    private String eventId;
    private String title;
    private String dateTime;
    private String location;
    private int capacity;
    private boolean status;

    public Event(){
        this.eventId = "";
        this.title = "";
        this.dateTime = "";
        this.location = "";
        this.capacity = 0;
        this.status = true;
    }
    public Event(String eventId, String title, String dateTime, String location, int capacity, boolean status){
        this.eventId = eventId;
        this.title = title;
        this.dateTime = dateTime;
        this.location = location;

        if(capacity > 0){ //Rubric states capacity must be > 0
            this.capacity = capacity;
        }else{
            this.capacity = 1; //defualt value, may be changed
        }

        this.status = status;
    }



    //-------------------------------------------------
    //Getters and Setters

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {

        if(capacity > 0){
            this.capacity = capacity;
        }else{
            this.capacity = 1;
        }
    }

    public boolean statusActive(){
        return status;
    }

    public void statusCancelled(){
        this.status = false;
    }

    public String getStatus() {
        if (status) {
            return "Active";
        } else {
            return "Cancelled";
        }
    }

    //-------------------------------------------------

    public String getEventType(){
        //TODO implement user types
        return "eventTypePlaceholder";
    }

    public String getList(){

        //need to convent boolean to active/cancelled for list
        String a;

        if(status){
            a = "Active";
        }else{
            a = "Cancelled";
        }


        return ("Event ID: " + eventId + " | Title: " + title + " | DateTime: " + dateTime + " | Location: " + location
        + " | Capacity: " + capacity + " | Status: " + a + " | Type: " + getEventType());
    }

    // Used by ComboBox dropdowns in the UI to display a readable event name
    @Override
    public String toString() {
        return eventId + " - " + title;
    }

}
