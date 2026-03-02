package modules.event;

public class Seminar extends Event {

    private String speakerName;

    public Seminar() {
        super();
        this.speakerName = "";
    }

    public Seminar(String eventId, String title, String dateTime, String location, int capacity, boolean status, String speakerName) {

        super(eventId, title, dateTime, location, capacity, status);
        this.speakerName = speakerName;
    }

    public String getSpeakerName() {
        return speakerName;
    }

    public void setSpeakerName(String speakerName) {
        this.speakerName = speakerName;
    }

    @Override
    public String getEventType() {
        return "Seminar";
    }

    @Override
    public String getList() {
        return super.getList() + " | Speaker: " + speakerName;
    }
}