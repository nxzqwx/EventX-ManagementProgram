import java.util.ArrayList;

public class Room {
    private int roomId, roomNumber, capacity, venueId;
    private boolean availability;

    public Room() {
        this.roomId = -1;
        this.roomNumber = -1;
        this.availability = true;
        this.capacity = -1;
        this.venueId = -1;
    }

    public Room(int roomId, int roomNumber, boolean availability, int capacity, int venueId) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.availability = availability;
        this.capacity = capacity;
        this.venueId = venueId;
    }

    public int getRoomId() {
        return roomId;
    }
    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }
    public int getRoomNumber() {
        return roomNumber;
    }
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    public boolean isAvailability() {
        return availability;
    }
    public void setAvailability(boolean availability) {
        this.availability = availability;
    }
    public int getVenueId() {
        return venueId;
    }
    public void setVenueId(int venueId) {
        this.venueId = venueId;
    }

    public ArrayList<Integer> fetchRoomNumbers(EventXdatabase db) {
        String query = "SELECT * FROM room";
        ArrayList<Room> rooms = db.getRoomData(query);
        
        ArrayList<Integer> roomNumbers = new ArrayList<>();
        for (Room room : rooms) {
            roomNumbers.add(room.getRoomNumber());
        }
        
        return roomNumbers;
    }

    public int convertRoomNumberToId(EventXdatabase db, int roomNumber) {
        String query = "SELECT room_id FROM room WHERE room_number = ?";

        return db.getRoomIdByNumber(query, roomNumber);
    }
    
}
