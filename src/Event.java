
import java.sql.*;
import java.util.ArrayList;

public class Event {
    private int eventID, presenterID, roomID;
    private String eventName, eventDescription;
    private Date eventDate;
    private Time eventTime;

    public Event() {
        this.eventName = "";
        this.eventDate = null;
        this.eventDescription = "";
        this.eventTime = null;
        this.presenterID = -1;
        this.roomID = -1;
    }

    public Event(String eventName, Date eventDate, String eventDescription, Time eventTime, int presenterID, int roomID) {
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventDescription = eventDescription;
        this.eventTime = eventTime;
        this.presenterID = presenterID;
        this.roomID = roomID;
    }

    public Event(int eventID, String eventName, Date eventDate, String eventDescription, Time eventTime, int presenterID, int roomID) {
        this.eventID = eventID;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventDescription = eventDescription;
        this.eventTime = eventTime;
        this.presenterID = presenterID;
        this.roomID = roomID;
    }

    public int getEventID() {
        return eventID;
    }

    public void setEventID(int eventID) {
        this.eventID = eventID;
    }

    public int getPresenterID() {
        return presenterID;
    }

    public void setPresenterID(int presenterID) {
        this.presenterID = presenterID;
    }

    public int getRoomID() {
        return roomID;
    }

    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;
    }

    public Time getEventTime() {
        return eventTime;
    }

    public void setEventTime(Time eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventPresenter(EventXdatabase db, int id) {
        String query = "SELECT CONCAT(presenter_fname, ' ', presenter_lname) AS full_name FROM presenter WHERE presenter_id = ?";

        String fullName = db.getEventPresenterName(query, id);

        return fullName;
    }

    public int getEventRoom(EventXdatabase db, int id) {
        String query = "SELECT room_number FROM room WHERE room_id = ?";

        int roomNumber = db.getEventRoomNumber(query, id);

        return roomNumber;
    }

    public void fetchEventData(EventXdatabase db, int eventId) {
        String query = "SELECT * FROM event WHERE event_id = ?";

        ArrayList<Event> events = db.getEventData(query, eventId);

        for (Event event : events) {
            System.out.println("Event ID: " + event.getEventID());
            System.out.println("Event Name: " + event.getEventName());
            System.out.println("Event Date: " + event.getEventDate());
            System.out.println("Event Description: " + event.getEventDescription());
            System.out.println("Event Time: " + event.getEventTime());
            System.out.println();
        }
    }

    public boolean createEvent(EventXdatabase db) {
        if (db != null) {
            Connection conn = db.getConnection();
            if (conn != null) {
                String query = "INSERT INTO event (event_name, event_date, event_description, event_time, presenter_id, room_id) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setString(1, this.eventName);
                    pstmt.setDate(2, this.eventDate);
                    pstmt.setString(3, this.eventDescription);
                    pstmt.setTime(4, this.eventTime);
                    pstmt.setInt(5, this.presenterID);
                    pstmt.setInt(6, this.roomID);

                    int rowsInserted = pstmt.executeUpdate();
                    return rowsInserted > 0;
                } catch (SQLException e) {
                    e.printStackTrace();
                    return false;
                }

            } else {
                System.out.println("DATABASE CONNECTION NOT ESTABLISHED!");
                return false;
            }
        } else {
            System.out.println("EventXddatabase instance is null");
            return false;
        }
    }

    public boolean updateEvent(EventXdatabase db) {
        if (db != null) {
            Connection conn = db.getConnection();
            if (conn != null) {
                String query = "UPDATE event SET event_name = ?, event_date = ?, event_description = ?, event_time = ? WHERE event_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setString(1, this.eventName);
                    pstmt.setDate(2, this.eventDate);
                    pstmt.setString(3, this.eventDescription);
                    pstmt.setTime(4, this.eventTime);
                    pstmt.setInt(5, this.eventID);

                    int rowsUpdated = pstmt.executeUpdate();
                    return rowsUpdated > 0;
                } catch (SQLException e) {
                    e.printStackTrace();
                    return false;
                }
            } else {
                System.out.println("Database connection is not established.");
                return false;
            }
        } else {
            System.out.println("EventXdatabase instance is null.");
            return false;
        }
    }

    public boolean deleteEvent(EventXdatabase db) {
        if (db != null) {
            Connection conn = db.getConnection();
            if (conn != null) {
                String query = "DELETE FROM event WHERE event_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setInt(1, this.eventID);
                    int rowsDeleted = pstmt.executeUpdate();
                    return rowsDeleted > 0;
                } catch (SQLException e) {
                    e.printStackTrace();
                    return false;
                }
            } else {
                System.out.println("Database connection not established");
                return false;
            }
        } else {
            System.out.println("EventXdatabase instance is null.");
            return false;
        }
    }

    @Override
    public String toString() {
        return eventName;
    }

}
