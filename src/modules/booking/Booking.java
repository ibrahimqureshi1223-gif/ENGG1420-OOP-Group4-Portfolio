package modules.booking;

public class Booking {
    private String bookingId;
    private String userId;
    private String eventId;
    private String createdAt;
    private int bookingStatus; // 0: confirmed, 1: waitlisted, 2: cancelled

    public Booking(){
        this.bookingId = "";
        this.userId = "";
        this.eventId = "";
        this.createdAt = "";
        this.bookingStatus = 0;
    }

    public Booking(String bookingId, String userId, String eventId, String createdAt, int bookingStatus) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.createdAt = createdAt;
        this.bookingStatus = bookingStatus;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getBookingStatus() {

        //converts booking status int to string
        if (bookingStatus == 0) {
            return "Confirmed";
        } else if (bookingStatus == 1) {
            return "Waitlisted";
        } else {
            return "Cancelled";
        }

    }

    public int getBookingStatusInt() {
        return bookingStatus;
    }

    public void setBookingStatus(int bookingStatus) {
        this.bookingStatus = bookingStatus;
    }


    public String getList(){
        return ("Booking ID: " + bookingId + " | User ID: " + userId + " | Event ID: " + eventId + " | Created At: " + createdAt + " | Status: " + getBookingStatus());
    }

}//class
