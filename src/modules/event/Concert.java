package modules.event;

public class Concert extends Event{

    private String ageRestriction;

    public Concert(){
        super();
        this.ageRestriction = "";
    }

    public Concert(String eventId, String title, String dateTime, String location, int capacity, boolean status, String ageRestriction){
        super(eventId, title, dateTime, location, capacity, status);
        this.ageRestriction = ageRestriction;

    }

    public String getAgeRestriction(){
        return ageRestriction;
    }
    public void setAgeRestriction(String ageRestriction){
        this.ageRestriction = ageRestriction;
    }

    @Override
    public String getEventType(){
        return "Concert";
    }

    @Override
    public String getList(){
        return super.getList() + " | Age: " + ageRestriction;
    }
}


