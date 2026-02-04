import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventXdatabase {
    private String url, username, password;
    private Connection conn;
    private static final Logger LOGGER = Logger.getLogger(EventXdatabase.class.getName());

    public EventXdatabase(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Connection getConnection() {
        return this.conn;
    }

    public boolean connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            this.conn = DriverManager.getConnection(url, username, password);
            return true;

        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Class not found exception occured", e);
            return false;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occured", e);
            return false;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception occured", e);
            return false;

        }
    }

    public boolean close() {
        try {
            if (this.conn != null && !this.conn.isClosed()) {
                this.conn.close();
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occured", e);
            return false;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Exception occured", e);
            return false;

        }
        return false;
    }

    public ArrayList<Event> getEventData(String query, int eventId) {
        ArrayList<Event> events = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, eventId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("event_date"),
                        rs.getString("event_description"),
                        rs.getTime("event_time"),
                        rs.getInt("presenter_id"),
                        rs.getInt("room_id"));
                events.add(event);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);

        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return events;
    } // end of getEventData

    public ArrayList<Event> getAllEvents() {
        String query = "SELECT * FROM event";
        ArrayList<Event> events = new ArrayList<>();
    
        try (Connection conn = DriverManager.getConnection(url, username, password); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(query)) {
    
            while (rs.next()) {
                // Creating an event object from each row in the result set
                Event event = new Event(
                    rs.getInt("event_id"),
                    rs.getString("event_name"),
                    rs.getDate("event_date"),
                    rs.getString("event_description"),
                    rs.getTime("event_time"),
                    rs.getInt("presenter_id"),
                    rs.getInt("room_id")
                );
                events.add(event); 
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        }
    
        return events; 
        
    } // End of getAllEvents

    public ArrayList<Event> getAllEventsWhereUserRegistered(int userId) {
        String query = "SELECT e.* FROM event e " +
                       "JOIN event_list el ON e.event_name = el.event_name " +
                       "WHERE el.user_id = ?";
        ArrayList<Event> events = new ArrayList<>();
    
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
    
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
    
            while (rs.next()) {
                Event event = new Event(
                    rs.getInt("event_id"),
                    rs.getString("event_name"),
                    rs.getDate("event_date"),
                    rs.getString("event_description"),
                    rs.getTime("event_time"),
                    rs.getInt("presenter_id"),
                    rs.getInt("room_id")
                );
                events.add(event);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        }
    
        return events;
    } // End of getAllEventsWhereUserRegistered
    

    public String getEventPresenterName(String query, int id) {
        String fullName = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                fullName = rs.getString("full_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return fullName;
    } // end of getEventPresenterName

    public int getEventRoomNumber(String query, int id) {
        int rNumber = -1;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                rNumber = rs.getInt("room_number");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return rNumber;
    } // end of getEventRoomNumber

    public boolean setEventData(String query, int eventId) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, eventId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occured", e);
            return false;
        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception while closing resources", e);
            }
        }
    } // end of setEventData

    public ArrayList<Presenter> getPresenterData(String query) {
        ArrayList<Presenter> presenters = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = this.conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                Presenter presenter = new Presenter(
                        rs.getInt("presenter_id"),
                        rs.getString("presenter_fname"),
                        rs.getString("presenter_lname"),
                        rs.getString("presenter_title"),
                        rs.getString("presenter_bio"));
                presenters.add(presenter);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (stmt != null) {
                    stmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return presenters;
    } // end of getPresenterData

    public int getPresenterIdByFullName(String query, String firstName, String lastName) {
        int presenterId = -1;

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                presenterId = rs.getInt("presenter_id");
            } else {
                System.out.println("Presenter not found for name: " + firstName + " " + lastName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return presenterId;
    } // end of getPresenterIdByFullName

    public void updateRoomAvailability(int roomId, boolean availability) {
        try (Connection conn = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = conn
                        .prepareStatement("UPDATE room SET availability = ? WHERE room_id = ?")) {
            statement.setBoolean(1, availability);
            statement.setInt(2, roomId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    } // end of updateRoomAvailability

    public ArrayList<String> getVenueNames() {
        ArrayList<String> venueNames = new ArrayList<>();
        String query = "SELECT venue_name FROM venue";
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = this.conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                String venueName = rs.getString("venue_name");
                venueNames.add(venueName);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (stmt != null) {
                    stmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return venueNames;
    } // end of getVenueNames

    public ArrayList<Room> getRoomsByVenue(String venueName) {
        ArrayList<Room> rooms = new ArrayList<>();
        String query = "SELECT r.*, e.event_id " +
                "FROM room r " +
                "JOIN venue v ON r.venue_id = v.venue_id " +
                "LEFT JOIN event e ON r.room_id = e.room_id " +
                "WHERE v.venue_name = ?";
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            if (this.conn == null || this.conn.isClosed()) {
                connect();
            }

            pstmt = this.conn.prepareStatement(query);
            pstmt.setString(1, venueName);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                int roomId = rs.getInt("room_id");
                int roomNumber = rs.getInt("room_number");
                boolean availability = rs.getBoolean("availability");
                int capacity = rs.getInt("capacity");
                int venueId = rs.getInt("venue_id");
                int eventId = rs.getInt("event_id");

                if (eventId != 0) {
                    availability = false;
                }

                Room room = new Room(roomId, roomNumber, availability, capacity, venueId);
                rooms.add(room);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return rooms;
    } // end of getRoomsByVenue

    public ArrayList<Room> getRoomData(String query) {
        ArrayList<Room> rooms = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = this.conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("room_id"),
                        rs.getInt("room_number"),
                        rs.getBoolean("availability"),
                        rs.getInt("capacity"),
                        rs.getInt("venue_id"));
                rooms.add(room);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (stmt != null) {
                    stmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return rooms;
    } // end of getRoomData

    public int getRoomIdByNumber(String query, int roomNumber) {
        int roomId = -1;

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, roomNumber);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                roomId = rs.getInt("room_id");
            } else {
                System.out.println("Room not found for room number: " + roomNumber);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return roomId;
    } // getRoomIdByNumber

    public int getUserId(String query, String _username) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, _username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);

        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return -1;
    } // end of getUserId

    public boolean insertUser(String username, String password) {
        String query = "INSERT INTO user (username, password) VALUES (?, ?)";
        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
            return false;

        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }
    } // end of insertUser

    public boolean insertUserIntoEventList(int user_id, String event_name, String query) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, event_name);
            pstmt.setInt(2, user_id);
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    } // end of insertUserIntoEventList

    public boolean isUserAlreadyRegisteredForEvent(int userId, String eventName) {
        String query = "SELECT * FROM event_list WHERE user_id = ? AND event_name = ?";
        try {
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            pstmt.setString(2, eventName);
            ResultSet resultSet = pstmt.executeQuery();
            return resultSet.next();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
            return false; 
        }
    } // end of isUserAlreadyRegisteredForEvent

    public boolean leaveFeedback(Event event, User user, String description, int rating) {
        String query = "INSERT INTO feedback (event_id, user_id, description, rating) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, event.getEventID());
            pstmt.setInt(2, user.fetchUserId(this, user.getUsername()));
            pstmt.setString(3, description);
            pstmt.setInt(4, rating);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            return false;
        }
    } // end of leaveFeedback    

    public boolean insertRole(String roleType) {
        String query = "INSERT INTO role (role_type) VALUES (?)";
        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, roleType);

            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
            return false;

        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }
    } // end of insertRole

    public boolean insertUserRole(int userId) {
        String query = "INSERT INTO user_role (user_id, role_id) VALUES (?, ?)";
        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
            return false;
        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }
    } // end of insertUserRole

    public String getUserRoleByUsername(String username) {
        String query = "SELECT role.role_type " +
                "FROM user " +
                "JOIN user_role ON user.user_id = user_role.user_id " +
                "JOIN role ON user_role.role_id = role.role_id " +
                "WHERE user.username = ?";

        try {
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("role_type");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        }

        return null;
    } // end of getRoleByUsername

    public String getPasswordByUsername(String username) {
        String query = "SELECT password FROM user WHERE username = ?";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String hashedPassword = null;

        try {
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                hashedPassword = rs.getString("password");
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "SQL exception occurred while closing resources", e);
            }
        }

        return hashedPassword;
    } // end of getPasswordByUsername

    public int getRegisteredUserCountForEvent(String eventName) {
        int count = 0;
        String sql = "SELECT COUNT(user_id) AS count FROM event_list WHERE event_name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt("count");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL exception occurred", e);
        }
        return count;
    }// end of getRegisteredUserCountForEvent
    
    
    public int getRoomCapacityForEvent(int eventId) {
        int roomCapacity = 0;
        try {
            String query = "SELECT r.capacity FROM event e JOIN room r ON e.room_id = r.room_id WHERE e.event_id = ?";
            PreparedStatement preparedStatement = conn.prepareStatement(query);
            preparedStatement.setInt(1, eventId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                roomCapacity = resultSet.getInt("capacity");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roomCapacity;
    }// end of getRoomCapacityForEvent
    
}
