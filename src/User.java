import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User {
    private String username, password;

    public User() {
        this.username = "";
        this.password = "";
    }

    public User(String username) {
        this.username = username;
        this.password = "";
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean registerUser(EventXdatabase db, String username, String password) {
        return db.insertUser(username, password);
    }

    public boolean loginUser(EventXdatabase db, String enteredUsername, String enteredPassword) {
        String hashedPasswordFromDB = db.getPasswordByUsername(enteredUsername);
        return hashedPasswordFromDB != null && PasswordHashing.verifyPassword(enteredPassword, hashedPasswordFromDB);
    }

    public int fetchUserId(EventXdatabase db, String _username) {
        String query = "SELECT user_id FROM user WHERE username = ?";
        if(!db.connect()) {
            System.out.println("Connection failed");
            return -1;
        }

        try (PreparedStatement pstmt = db.getConnection().prepareStatement(query)) {
            pstmt.setString(1, _username);
                try(ResultSet rs = pstmt.executeQuery()) {
                    if(rs.next()) {
                        return rs.getInt("user_id");
                    }
                }
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
        return -1;
    }

    public boolean insertUserRole(EventXdatabase db, int id) {
        return db.insertUserRole(id);
    }

    public boolean insertUserData(EventXdatabase db, int id, String name) {
        String query = "INSERT INTO event_list (event_name, user_id) VALUES (?, ?)";

        return db.insertUserIntoEventList(id, name, query);
    }

}
