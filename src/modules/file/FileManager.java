package modules.file;

import modules.booking.*;
import modules.event.*;
import modules.user.*;
import java.io.*;
import java.util.ArrayList;

public class FileManager {

    // File paths
    private static final String USERS_FILE = "data/users.csv";
    private static final String EVENTS_FILE = "data/events.csv";
    private static final String BOOKINGS_FILE = "data/bookings.csv";

    // ========== SAVE METHODS ==========

    public static void saveAll(EventHandler eventHandler) {
        saveUsers(eventHandler.getAllUsers());
        saveEvents(eventHandler.getAllEvents());
        saveBookings(eventHandler.getAllBookings());
    }

    public static void saveUsers(ArrayList<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            // Write header
            writer.println("userId,name,email,userType");

            // Write each user
            for (User user : users) {
                writer.printf("%s,%s,%s,%s%n",
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getUserType()
                );
            }
            System.out.println("Saved " + users.size() + " users to file.");
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static void saveEvents(ArrayList<Event> events) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EVENTS_FILE))) {
            // Write header
            writer.println("eventId,title,dateTime,location,capacity,status,eventType,topic,speakerName,ageRestriction");

            // Write each event
            for (Event event : events) {
                String status = event.getStatus().equals("Active") ? "Active" : "Cancelled";
                String topic = "";
                String speakerName = "";
                String ageRestriction = "";

                if (event instanceof Workshop) {
                    topic = ((Workshop) event).getTopic();
                } else if (event instanceof Seminar) {
                    speakerName = ((Seminar) event).getSpeakerName();
                } else if (event instanceof Concert) {
                    ageRestriction = ((Concert) event).getAgeRestriction();
                }

                writer.printf("%s,%s,%s,%s,%d,%s,%s,%s,%s,%s%n",
                        event.getEventId(),
                        event.getTitle(),
                        event.getDateTime(),
                        event.getLocation(),
                        event.getCapacity(),
                        status,
                        event.getEventType(),
                        topic,
                        speakerName,
                        ageRestriction
                );
            }
            System.out.println("Saved " + events.size() + " events to file.");
        } catch (IOException e) {
            System.err.println("Error saving events: " + e.getMessage());
        }
    }

    public static void saveBookings(ArrayList<Booking> bookings) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            // Write header
            writer.println("bookingId,userId,eventId,createdAt,bookingStatus");

            // Write each booking
            for (Booking booking : bookings) {
                writer.printf("%s,%s,%s,%s,%d%n",
                        booking.getBookingId(),
                        booking.getUserId(),
                        booking.getEventId(),
                        booking.getCreatedAt(),
                        booking.getBookingStatusInt()
                );
            }
            System.out.println("Saved " + bookings.size() + " bookings to file.");
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }

    // ========== LOAD METHODS ==========

    public static void loadAll(EventHandler eventHandler) {
        loadUsers(eventHandler);
        loadEvents(eventHandler);
        loadBookings(eventHandler);
    }

    public static void loadUsers(EventHandler eventHandler) {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            System.out.println("No existing users file found. Starting fresh.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String userId = parts[0];
                    String name = parts[1];
                    String email = parts[2];
                    String userType = parts[3];

                    User user = null;
                    if (userType.equals("Student")) {
                        user = new Student(userId, name, email);
                    } else if (userType.equals("Staff")) {
                        user = new Staff(userId, name, email);
                    } else if (userType.equals("Guest")) {
                        user = new Guest(userId, name, email);
                    }

                    if (user != null) {
                        eventHandler.addUser(user);
                        count++;
                    }
                }
            }
            System.out.println("Loaded " + count + " users from file.");
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    public static void loadEvents(EventHandler eventHandler) {
        File file = new File(EVENTS_FILE);
        if (!file.exists()) {
            System.out.println("No existing events file found. Starting fresh.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 10) {
                    String eventId = parts[0];
                    String title = parts[1];
                    String dateTime = parts[2];
                    String location = parts[3];
                    int capacity = Integer.parseInt(parts[4]);
                    boolean status = parts[5].equals("Active");
                    String eventType = parts[6];
                    String topic = parts[7];
                    String speakerName = parts[8];
                    String ageRestriction = parts[9];

                    Event event = null;
                    if (eventType.equals("Workshop")) {
                        event = new Workshop(eventId, title, dateTime, location, capacity, status, topic);
                    } else if (eventType.equals("Seminar")) {
                        event = new Seminar(eventId, title, dateTime, location, capacity, status, speakerName);
                    } else if (eventType.equals("Concert")) {
                        event = new Concert(eventId, title, dateTime, location, capacity, status, ageRestriction);
                    }

                    if (event != null) {
                        eventHandler.addEvent(event);
                        count++;
                    }
                }
            }
            System.out.println("Loaded " + count + " events from file.");
        } catch (IOException e) {
            System.err.println("Error loading events: " + e.getMessage());
        }
    }

    public static void loadBookings(EventHandler eventHandler) {
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            System.out.println("No existing bookings file found. Starting fresh.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String bookingId = parts[0];
                    String userId = parts[1];
                    String eventId = parts[2];
                    String createdAt = parts[3];
                    String statusString = parts[4];

                    // Convert status string to int
                    int bookingStatus;
                    try {
                        // Try to parse as integer first
                        bookingStatus = Integer.parseInt(statusString);
                    } catch (NumberFormatException e) {
                        // If it's a string like "Confirmed", convert it
                        if (statusString.equalsIgnoreCase("Confirmed")) {
                            bookingStatus = 0;
                        } else if (statusString.equalsIgnoreCase("Waitlisted")) {
                            bookingStatus = 1;
                        } else if (statusString.equalsIgnoreCase("Cancelled")) {
                            bookingStatus = 2;
                        } else {
                            System.err.println("Unknown booking status: " + statusString + " for booking " + bookingId);
                            continue;
                        }
                    }

                    Booking booking = new Booking(bookingId, userId, eventId, createdAt, bookingStatus);
                    eventHandler.addBooking(booking);
                    count++;
                }
            }
            System.out.println("Loaded " + count + " bookings from file.");
        } catch (IOException e) {
            System.err.println("Error loading bookings: " + e.getMessage());
        }
    }
}