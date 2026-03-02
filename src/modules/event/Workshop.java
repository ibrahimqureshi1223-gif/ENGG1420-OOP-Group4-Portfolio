package modules.event;

public class Workshop extends Event{
    private String topic;

    public Workshop(){
        super();
        this.topic = "";
    }
    public Workshop(String eventId, String title, String dateTime, String location, int capacity, boolean status, String topic) {

        super(eventId, title, dateTime, location, capacity, status);
        this.topic = topic;
    }

    public String getTopic(){
        return this.topic;
    }

    public void setTopic(String topic){
        this.topic = topic;
    }

    @Override
    public String getEventType(){
        return "Workshop";
    }

    @Override
    public String getList(){
        return  (super.getList() + " | Topic: " + topic);
    }
}
