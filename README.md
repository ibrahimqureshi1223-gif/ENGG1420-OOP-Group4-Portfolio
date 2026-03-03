This project involves designing and implementing a Campus Event Booking System in Java 
that models the complete lifecycle of campus events and user reservations. The system 
should support administrative workflows—such as registering and maintaining user accounts, 
creating and updating event records, cancelling events, and viewing system data—alongside 
booking operations including seat reservations, cancellations, waitlist modules, and 
automatic promotion when space becomes available.  
The project is intended to demonstrate strong object-oriented design (e.g., clear class 
hierarchies, encapsulation, and polymorphism) and produce a solution that is correct, 
maintainable, and testable. The application must also include data persistence, allowing the 
full system state (users, events, bookings, and waitlists) to be saved and restored across 
program runs, whether the data is entered interactively or loaded from provided input files. 
1) Modules and Features 
1.1) User Management 
The User Management modules maintains the system’s user registry and provides the identity 
layer required for all booking operations. It must support multiple user types: Student, Staff, 
and Guest. Users represent people who can be registered in the system and make bookings. 
Each user has a userId (unique), name, and email. 
1 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
Features: 
● Create a user: Add a new user to the system by collecting the required attributes and 
selecting the user type (Student/Staff/Guest). 
● View user details: Display a specific user’s stored information (e.g., userId, name, 
email, type) and any relevant summary such as current confirmed bookings. 
● List all users: Show all registered users in a clear, readable format (table/list), ideally 
with sorting or basic formatting for easy review. 
1.2) Event Management 
The Event Management modules handles the creation, maintenance, and administration of 
campus events that can be booked through the system. The system must support multiple 
event types: Workshop, Seminar, and Concert. Each event has: 
● eventId (unique) 
● title 
● dateTime 
● location 
● capacity (must be > 0) 
● createdAt: Active / Cancelled 
Each specific event type must add at least one extra field: 
● Workshop: topic 
● Seminar: speakerName 
● Concert: ageRestriction 
Features: 
● Create an event: Add a new event with required fields (including event type and its 
type-specific attribute). Validate inputs such as capacity (> 0) and prevent duplicate 
eventIds. 
● Update event information: Modify existing event details (e.g., title, dateTime, location, 
capacity, and type-specific fields). The system must ensure updates keep the event in 
a valid state. 
● Cancel an event: Mark an event as Cancelled so it is no longer bookable. 
○ all Confirmed and Waitlisted bookings for that event are automatically set to 
Cancelled, and 
○ the waitlist becomes empty. 
● List events: Display all events with their key details (including capacity and createdAt) so 
the admin can easily browse what is available. 
and/or 
● Search and filter events: Provide basic search capabilities, including search by title 
(partial 
case-insensitive 
match) 
(Workshop/Seminar/Concert) to narrow results. 
and 
filter 
by 
event 
type 
2 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
1.3) Booking Management 
The Booking Management modules governs the reservation lifecycle that connects users to 
events while enforcing capacity constraints and booking policies. A booking links a user to an 
event and represents a reservation request that can be confirmed or waitlisted based on 
capacity. Each booking must include: 
● bookingId (unique) 
● userId 
● eventId 
● createdAt 
● bookingStatus: Confirmed / Waitlisted / Cancelled 
Booking Rules: 
● A user cannot book the same event twice. 
● If an event has available capacity → booking becomes Confirmed. 
● If the event is full → booking becomes Waitlisted and the user is added to the event 
waitlist. 
● If a confirmed booking is cancelled → the first waitlisted user is automatically promoted 
to Confirmed. 
● Booking rules must differ by user type: 
  ○ Students: maximum 3 active (Confirmed) bookings 
  ○ Staff: maximum 5 active (Confirmed) bookings 
  ○ Guests: maximum 1 active (Confirmed) booking 
● Concert ageRestriction is not enforced; it is displayed for user awareness only. 
Features: 
● Book an event for a user: Create a booking for a given user and event while 
enforcing all booking rules (no duplicates, booking limits by user type, capacity-based 
confirmed/waitlisted placement). 
● Cancel a booking: Change booking createdAt to Cancelled and update event rosters 
accordingly. If a confirmed booking is cancelled, the system must promote the first user 
on the waitlist automatically. 
● View a user’s bookings: Display all bookings associated with a user, including createdAt 
(Confirmed/Waitlisted/Cancelled) and event information. 
● View an event roster: Display the event’s current attendance lists in two separate 
sections: 
  ○ Confirmed list (users with confirmed seats) 
  ○ Waitlist (users waiting in the correct order) 
3 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
1.4) Waitlist Management 
The Waitlist Management modules is responsible for maintaining and enforcing the waitlist 
behavior for each event. It ensures that waitlisted bookings are stored in a consistent order 
(first-come, first-served), that the correct user is promoted when capacity becomes available, 
and that waitlist state remains correct after cancellations or event updates. This modules works 
closely with Booking Management but focuses specifically on waitlist operations and 
correctness. 
Features: 
● Add to waitlist: When an event is full, place the booking into the event’s waitlist in the 
correct order and mark the booking createdAt as Waitlisted. 
● View waitlist: Display the waitlist for a selected event in order, including user details 
and booking timestamps. 
● Remove from waitlist: When a waitlisted booking is cancelled, remove it from the 
waitlist while preserving the order of remaining entries. 
● Automatic promotion: When a confirmed booking is cancelled (or capacity 
increases), automatically promote the first waitlisted booking to Confirmed, update the 
event roster accordingly, and reflect the change in the UI. 
● Waitlist integrity checks: Prevent duplicates on the waitlist (e.g., the same user 
cannot appear more than once for the same event) and ensure the waitlist is cleared or 
disabled when an event is Cancelled. 
2) User Interface Design 
The user interface should be organized around the system’s core modules so that the admin 
can perform common tasks quickly and consistently. The UI must provide clear, menu-driven 
access to user administration, event administration, booking operations, and dedicated waitlist 
handling, while also supporting event discovery through search and filtering. Each option 
should display results in a readable format (e.g., tables or structured lists) and clearly reflect 
booking createdAt changes such as confirmations, cancellations, and automatic waitlist 
promotions. 
launch.Main Navigation Menu: A consistent menu (e.g., left-side panel or top menu bar) provides 
access to the main modules: 
● User Management 
● Event Management 
● Booking Management 
● Waitlist Management 
2.1) User Management 
Purpose: Maintain user accounts used for bookings (Student/Staff/Guest). 
Actions: 
4 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
● Add User: Form to enter userId, name, email, and user type. 
● View User Details: Displays selected user information and a summary of current 
bookings. 
● List All Users: Table/list of users with basic fields (userId, name, email, type). 
2.2) Event Management 
Purpose: Create, update, cancel, and inspect events and their rosters. 
Actions: 
● Create Event: Form to enter eventId, title, date/time, location, capacity, event type, 
and type-specific field. 
● Update Event Information: Edit event fields while ensuring the event remains valid. 
● Cancel Event: Mark event as Cancelled; the UI must show createdAt clearly and prevent 
new bookings. 
● View Event Roster (Confirmed + Waitlist): Roster page with two sections: 
  ○ Confirmed list 
  ○ Waitlist 
● Search Events by Title:  
  ○ Partial and/or case-insensitive title search. 
  ○ Filter Events by Type: Workshop / Seminar / Concert. 
  ○ Results View: Display search/filter results using the same format as the event 
listing. 
2.3) Booking Management 
Purpose: Create and cancel bookings while enforcing booking rules and triggering waitlist 
logic. 
Actions: 
● Book an Event: Select user + event and create a booking: 
○ Confirmed if capacity is available 
○ Waitlisted if event is full 
● Cancel a Booking: Cancel an existing booking and update rosters accordingly. 
● Automatic Waitlist Promotion Display: When a confirmed booking is cancelled, the 
UI must show that the first waitlisted booking is promoted to Confirmed. 
2.4) Waitlist Management 
Purpose: Provide dedicated visibility and operations for waitlists to support correctness and 
testing. 
Actions: 
● View Event Waitlist: Display waitlisted bookings for a selected event in correct order, 
including user details and booking timestamps. 
● Remove a Waitlisted Booking: If a waitlisted booking is cancelled, remove it while 
preserving the remaining order. 
● Promotion Notifications: Display a clear notification when an automatic promotion 
occurs (e.g., which user was promoted and for which event). 
5 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
3) Testing and Validation 
3.1) Initial Input Files 
Students will be provided with an initial dataset of input files (starter test cases). Your system 
must be able to load these files at the beginning of execution so that the application starts from 
a predefined, realistic system state (rather than requiring all data to be entered manually). 
Starter Files: 
● users.csv: contains a predefined set of users (Student/Staff/Guest) that must be 
loaded into the system as valid user objects. 
○ Header: userId,name,email,userType 
○ Example row: U001,Alice Smith,alice@uoguelph.ca,Student 
● events.csv: contains a predefined set of events (Workshop/Seminar/Concert) with 
their required attributes (including type-specific fields) that must be loaded as the 
correct event subclasses. 
○ Header:eventId,title,dateTime,location,capacity,createdAt,eventType,topic,speaker
Name,ageRestriction 
■ createdAt allowed values: Active, Cancelled 
■ eventType allowed values: Workshop, Seminar, Concert 
■ Type-specific fields: 
● If eventType=Workshop, then topic must be non-empty; 
speakerName and ageRestriction should be empty. 
● If eventType=Seminar, then speakerName must be non-empty; 
topic and ageRestriction should be empty. 
● If eventType=Concert, then ageRestriction must be non-empty 
(informational); topic and speakerName should be empty. 
  ○ Example rows: 
  ○ E101,Intro to Git,2026-02-12T14:30,Library 101,40,Active,Workshop,Version Control,,, 
  ○ E205,AI Safety Talk,2026-03-01T10:00,MACN 113,120,Active,Seminar,,Dr. Noor,, 
  ○ E330,Winter Concert,2026-03-10T19:00,UC Hall,300,Active,Concert,,,18+ 
● bookings.csv: contains predefined booking records used to initialize the booking lists 
and event rosters; your system must also restore waitlists in the correct order based on 
these records. 
  ○ Header:bookingId,userId,eventId,createdAt,bookingStatus 
■ bookingStatus allowed values: Confirmed, Waitlisted, Cancelled 
■ createdAt format: ISO-8601 yyyy-MM-dd'T'HH:mm 
  ○ Example row: 
■ B9001,U001,E101,2026-02-01T09:15,Confirmed 
  ○ Waitlist reconstruction rule: For each event, waitlist order is determined by 
createdAt among bookings with bookingStatus=Waitlisted (earliest first). 
At startup, the system must read the provided files and construct the corresponding objects to 
restore the complete system state. 
6 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
3.2) Scenario: Navigating the Campus Event Booking System 
The following steps describe a standard validation workflow: 
● Launch & Load Validation 
  ○ Start the application and confirm the starter dataset loads successfully. 
  ○ Confirm the GUI provides access to: User Management, Event Management, 
Booking Management, and Waitlist Management. 
● User Management Validation 
○ Open List Users and verify users display correctly (including type). 
○ Open View User Details for a selected user and confirm stored fields (userId, 
name, email, type) plus a summary of bookings. 
○ Add User and verify the new user appears in the list and can be retrieved by 
userId. 
● Event Management Validation 
○ Open List Events and verify key fields display (eventId, title, date/time, location, 
capacity, createdAt). 
○ Create Event (select type + type-specific attribute) and confirm it appears 
correctly in the event list. 
○ Update Event Information and confirm changes are reflected consistently (event 
list and event details/roster views). 
○ Cancel Event and confirm: 
■ createdAt becomes Cancelled, 
■ the event remains visible in listings, and 
■ the system prevents new bookings for that event. 
○ Search & Filters Validation 
■ Search events by partial title (case-insensitive) and confirm results are 
correct. 
■ Filter events by type (Workshop/Seminar/Concert) and confirm the 
displayed list narrows appropriately. 
● Booking & Waitlist Validation 
○ Create a booking for a user: 
■ if capacity is available → booking createdAt becomes Confirmed, 
■ if the event is full → booking createdAt becomes Waitlisted and is placed in 
waitlist order. 
○ Cancel a Confirmed booking and verify the system: 
■ promotes the first waitlisted booking to Confirmed, and 
■ updates the roster and booking views accordingly. 
○ Attempt rule violations and confirm the system blocks them with clear feedback: 
■ duplicate booking for the same user/event, 
■ exceeding confirmed-booking limits for Student/Staff/Guest. 
7 
ENGG*1420:Object-Oriented Programming, Winter 2026                                                                                              
4) Two-Phase Submission 
4.1) Phase 1 — Core System 
Implement the main OOP structure and basic functionality: 
● User hierarchy: Student, Staff, Guest  
● Event hierarchy: Workshop, Seminar, Concert 
● Booking model with statuses (Confirmed / Waitlisted / Cancelled) 
● Booking workflow: create users/events, book seats, cancel bookings, manage waitlists 
Deliverables (Phase 1): 
● Java source code implementing the required class hierarchies. 
● A working GUI that demonstrates the core operations. 
● A GitHub repository containing the project, including a README that explains how to 
compile and run the program. 
4.2) Phase 2 — Full System 
Extend Phase 1 to a complete application: 
● Search features 
● File persistence (saving and restoring the complete system state across program runs, 
beyond the initial starter CSV dataset). 
● JUnit test suite (minimum 4 tests). Examples: 
  ○ Booking under capacity 
  ○ Booking when full → waitlist 
  ○ Cancel booking → waitlist promotion 
  ○ Duplicate booking prevention 
Deliverables (Phase 2): 
● Final Java application implementing all Phase 1 and Phase 2 requirements. 
● A JUnit test package containing at least four meaningful test cases. 
● An updated GitHub repository with the complete codebase, including an updated 
README that explains: 
  ○ how to run the program, and 
○ how to execute the test suite.
