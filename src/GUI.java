import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class GUI extends Application {

    private Scene loginScene;
    private Scene mainScene;
    private Stage primaryStage;

    private Button createEventButton = null;
    private Button leaveFeedbackButton = null;
    private Button viewEventButton = null;
    private Button registerButton = null;
    private Button eventDetailsBack = null;
    private Button roomAvailablityButton = null;

    private ListView<Event> eventListView = null;

    private ComboBox<String> presenterComboBox;
    private ComboBox<Integer> roomNumberComboBox;

    private User user;
    private Presenter presenter;
    private Room room;
    private String loggedInUsername;

    private static EventXdatabase database;
    private static String server, db, uname, pass;
    private static int port;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.presenter = new Presenter();
        this.room = new Room();

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        Label userNameLabel = new Label("Username:");
        grid.add(userNameLabel, 0, 1);

        TextField userNameTextField = new TextField();
        grid.add(userNameTextField, 1, 1);

        Label passwordLabel = new Label("Password:");
        grid.add(passwordLabel, 0, 2);

        PasswordField passwordTextField = new PasswordField();
        grid.add(passwordTextField, 1, 2);

        Button loginButton = new Button("Log In");
        Button signUpButton = new Button("Sign Up");

        HBox buttonBox = new HBox(10, loginButton, signUpButton);
        buttonBox.setAlignment(Pos.CENTER);

        grid.add(buttonBox, 0, 3, 2, 1);

        RadioButton attendeeRadioButton = new RadioButton("Attendee");
        RadioButton organizerRadioButton = new RadioButton("Organizer");
        RadioButton adminRadioButton = new RadioButton("Admin");

        ToggleGroup toggleGroup = new ToggleGroup();

        attendeeRadioButton.setToggleGroup(toggleGroup);
        organizerRadioButton.setToggleGroup(toggleGroup);
        adminRadioButton.setToggleGroup(toggleGroup);

        HBox radioBox = new HBox(10, attendeeRadioButton, organizerRadioButton, adminRadioButton);
        radioBox.setAlignment(Pos.CENTER);

        grid.add(radioBox, 0, 4, 2, 1);

        BorderPane mainScreen = new BorderPane();

        createEventButton = new Button("Create Event");
        leaveFeedbackButton = new Button("Leave Feedback");
        viewEventButton = new Button("View Event");
        createEventButton.setVisible(false);
        leaveFeedbackButton.setVisible(false);
        roomAvailablityButton = new Button("Room Availability");
        roomAvailablityButton.setVisible(false);

        HBox buttonContainer = new HBox(10, viewEventButton, createEventButton, leaveFeedbackButton, roomAvailablityButton);
        buttonContainer.setAlignment(Pos.BOTTOM_RIGHT);
        buttonContainer.setPadding(new javafx.geometry.Insets(10));
        mainScreen.setBottom(buttonContainer);

        eventListView = new ListView<>();
        eventListView.setPrefSize(400, 250);
        if (database.connect()) {
            ArrayList<Event> existingEvents = database.getAllEvents();

            eventListView.getItems().addAll(existingEvents);
        }
        mainScreen.setCenter(eventListView);

        loginScene = new Scene(grid, 400, 325);
        mainScene = new Scene(mainScreen, 900, 600);

        loginButton.setOnAction(e -> loginAction(userNameTextField.getText(), passwordTextField.getText()));
        signUpButton.setOnAction(e -> signUpAction(userNameTextField.getText(), passwordTextField.getText(), toggleGroup));

        createEventButton.setOnAction(e -> showCreateEventScreen());
        leaveFeedbackButton.setOnAction(e -> showFeedbackScreen());
        roomAvailablityButton.setOnAction(e -> showRoomAvailabilityScreen());
        viewEventButton.setOnAction(e -> {
            Event selectedEvent = eventListView.getSelectionModel().getSelectedItem();

            if (selectedEvent != null && database.connect()) {
                int selectedEventId = selectedEvent.getEventID();
                showEventDetailsScreen(selectedEventId);
            } else {
                showAlert("Please select an event.", Alert.AlertType.WARNING);
            }
        });

        primaryStage.setX(600);
        primaryStage.setY(250);

        primaryStage.setTitle("Event X");
        primaryStage.setScene(loginScene);
        primaryStage.show();
    } // end of start

    private void loginAction(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please enter both username and password.", Alert.AlertType.WARNING);
            return;
        }
        loggedInUsername = username;
        user = new User(username, password);

        if (database.connect()) {
            String hashedPasswordFromDatabase = database.getPasswordByUsername(username);
            if (hashedPasswordFromDatabase != null
                    && PasswordHashing.verifyPassword(password, hashedPasswordFromDatabase)) {
                String userRole = database.getUserRoleByUsername(username);
                if (userRole != null) {
                    if (userRole.equals("Admin")) {
                        createEventButton.setVisible(true);
                        leaveFeedbackButton.setVisible(true);
                        roomAvailablityButton.setVisible(true);
                    } else if (userRole.equals("Organizer")) {
                        createEventButton.setVisible(true);
                        roomAvailablityButton.setVisible(true);
                    } else if (userRole.equals("Attendee")) {
                        leaveFeedbackButton.setVisible(true);
                    }
                } else {
                    showAlert("User role not found.", Alert.AlertType.WARNING);
                }
                primaryStage.setScene(mainScene);
            } else {
                showAlert("Invalid username or password.", Alert.AlertType.WARNING);
            }
            database.close();
        } else {
            showAlert("Failed to connect to database.", Alert.AlertType.ERROR);
        }
    } // end of loginAction

    private void signUpAction(String username, String password, ToggleGroup toggleGroup) {
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please enter both username and password.", Alert.AlertType.WARNING);
            return;
        }

        RadioButton selectedRadioButton = (RadioButton) toggleGroup.getSelectedToggle();
        if (selectedRadioButton == null) {
            showAlert("Please select a user role.", Alert.AlertType.WARNING);
            return;
        }

        String roleType = selectedRadioButton.getText();

        String hashedPassword = PasswordHashing.hashPassword(password);

        User user = new User(username, hashedPassword);
        Role role = new Role(roleType);

        if (database.connect()) {
            if (user.registerUser(database, username, hashedPassword) && role.insertRole(database, roleType)) {
                int userRoleID = user.fetchUserId(database, username);
                user.insertUserRole(database, userRoleID);
                showAlert("User registered successfully.", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Failed to register user.", Alert.AlertType.ERROR);
            }
            database.close();
        } else {
            showAlert("Failed to connect to database.", Alert.AlertType.ERROR);
        }
    } // end of signUpAction

    private boolean createNewEvent(EventXdatabase db, TextField eventNameTextField, DatePicker eventDatePicker,
            TextField eventDescriptionTextField, TextField eventTimeTextField, ComboBox<String> presenterComboBox,
            ComboBox<Integer> roomNumberComboBox) {
        if (eventNameTextField.getText().isEmpty() || eventDatePicker.getValue() == null
                || eventDescriptionTextField.getText().isEmpty() || eventTimeTextField.getText().isEmpty()
                || presenterComboBox.getValue() == null || roomNumberComboBox.getValue() == null) {
            System.out.println("Please fill all input fields and select values from both combo boxes");
            return false;
        } else {
            String eventName = eventNameTextField.getText();
            java.sql.Date eventDate = java.sql.Date.valueOf(eventDatePicker.getValue());
            String eventDescription = eventDescriptionTextField.getText();
            String timeString = eventTimeTextField.getText();

            try {
                LocalTime localTime = LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm:ss"));
                java.sql.Time eventTime = java.sql.Time.valueOf(localTime);

                String presenterName = presenterComboBox.getValue();
                int roomNumber = roomNumberComboBox.getValue();

                int roomID = room.convertRoomNumberToId(db, roomNumber);
                int presenterID = presenter.convertPresenterNameToId(db, presenterName);

                Event event = new Event(eventName, eventDate, eventDescription, eventTime, presenterID, roomID);
                if (event.createEvent(database)) {

                    db.updateRoomAvailability(roomID, false);
                    if (database.connect()) {
                        ArrayList<Event> existingEvents = database.getAllEvents();

                        eventListView.getItems().clear();
                        eventListView.getItems().addAll(existingEvents);
                    }
                    showAlert("Event successfully created", Alert.AlertType.INFORMATION);
                    primaryStage.setScene(mainScene);
                    return true;
                } else {
                    showAlert("Event failed to be created", Alert.AlertType.ERROR);
                    return false;
                }
            } catch (DateTimeParseException e) {
                showAlert("Please enter time in the correct format (HH:mm:ss)", Alert.AlertType.WARNING);
                return false;
            }
        }
    } // end of createNewEvent

    private void showCreateEventScreen() {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label eventNameLabel = new Label("Event Name:");
        TextField eventNameTextField = new TextField();
        gridPane.add(eventNameLabel, 0, 0);
        gridPane.add(eventNameTextField, 1, 0);

        Label eventDescriptionLabel = new Label("Event Description:");
        TextField eventDescriptionTextField = new TextField();
        gridPane.add(eventDescriptionLabel, 0, 1);
        gridPane.add(eventDescriptionTextField, 1, 1);

        Label eventDateLabel = new Label("Event Date:");
        DatePicker eventDatePicker = new DatePicker();
        gridPane.add(eventDateLabel, 0, 2);
        gridPane.add(eventDatePicker, 1, 2);

        Label eventTimeLabel = new Label("Event Time:");
        TextField eventTimeTextField = new TextField();
        gridPane.add(eventTimeLabel, 0, 3);
        gridPane.add(eventTimeTextField, 1, 3);

        if (database.connect()) {
            ArrayList<String> presenterNames = presenter.fetchPresenterNames(database);

            presenterComboBox = new ComboBox<>();
            presenterComboBox.getItems().addAll(presenterNames);

            Label presenterLabel = new Label("Presenter:");
            gridPane.add(presenterLabel, 0, 4);
            gridPane.add(presenterComboBox, 1, 4);

            ArrayList<Integer> roomNumbers = room.fetchRoomNumbers(database);

            roomNumberComboBox = new ComboBox<>();
            roomNumberComboBox.getItems().addAll(roomNumbers);

            Label roomNumberLabel = new Label("Room Number:");
            gridPane.add(roomNumberLabel, 0, 5);
            gridPane.add(roomNumberComboBox, 1, 5);
        }

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        gridPane.add(buttonBox, 0, 6, 2, 1);

        Button backButton = new Button("Back");
        Button createButton = new Button("Create");

        backButton.setOnAction(e -> primaryStage.setScene(mainScene));
        createButton.setOnAction(e -> createNewEvent(database, eventNameTextField, eventDatePicker,
        eventDescriptionTextField, eventTimeTextField, presenterComboBox, roomNumberComboBox));

        buttonBox.getChildren().addAll(backButton, createButton);

        Scene createEventScene = new Scene(gridPane, 900, 600);

        primaryStage.setScene(createEventScene);
    } // end of showCreateEventScreen

    private void showEventDetailsScreen(int eventId) {
        Stage eventDetailsStage = new Stage();
        eventDetailsStage.setTitle("Event Details");
    
        ArrayList<Event> events = database.getEventData("SELECT * FROM event WHERE event_id = ?", eventId);
    
        if (!events.isEmpty() && database.connect()) {
            Event event = events.get(0);
    
            Label nameLabel = new Label("Event Name:");
            TextField nameField = new TextField();
            nameField.setText(event.getEventName());
            nameField.setEditable(false);
    
            Label registeredUserCountLabel = new Label("Registered Users:");
            TextField registeredUserCountField = new TextField();
            registeredUserCountField.setText(String.valueOf(database.getRegisteredUserCountForEvent(event.getEventName())));
            registeredUserCountField.setEditable(false);
    
            Label descriptionLabel = new Label("Description:");
            TextArea descriptionArea = new TextArea();
            descriptionArea.setText(event.getEventDescription());
            descriptionArea.setEditable(false);
    
            Label presenterLabel = new Label("Presenter:");
            TextField presenterField = new TextField();
            presenterField.setText(event.getEventPresenter(database, event.getPresenterID()));
            presenterField.setEditable(false);
    
            Label roomLabel = new Label("Room number:");
            TextField roomField = new TextField();
            roomField.setText(String.valueOf(event.getEventRoom(database, event.getRoomID())));
            roomField.setEditable(false);
    
            Label dateLabel = new Label("Date:");
            TextField dateField = new TextField();
            dateField.setText(String.valueOf(event.getEventDate()));
            dateField.setEditable(false);
    
            Label timeLabel = new Label("Start time:");
            TextField timeField = new TextField();
            timeField.setText(String.valueOf(event.getEventTime()));
            timeField.setEditable(false);
    
            registerButton = new Button("Register");
            registerButton.setVisible(false);
            eventDetailsBack = new Button("Back");
    
            String userRole = database.getUserRoleByUsername(user.getUsername());
            if (userRole != null && (userRole.equals("Attendee") || userRole.equals("Admin"))) {
                registerButton.setVisible(true);
            }

            HBox buttonContainer = new HBox(10, eventDetailsBack, registerButton);
            buttonContainer.setAlignment(Pos.CENTER);
    
            GridPane gridPane = new GridPane();
            gridPane.setAlignment(Pos.CENTER);
            gridPane.setHgap(10);
            gridPane.setVgap(10);
    
            gridPane.addRow(0, nameLabel, nameField);
            gridPane.addRow(1, descriptionLabel, descriptionArea);
            gridPane.addRow(2, presenterLabel, presenterField);
            gridPane.addRow(3, roomLabel, roomField);
            gridPane.addRow(4, dateLabel, dateField);
            gridPane.addRow(5, timeLabel, timeField);
            gridPane.addRow(6, registeredUserCountLabel, registeredUserCountField);
            gridPane.add(buttonContainer, 0, 7, 2, 1);
    
            registerButton.setOnAction(e -> registerUserForEvent(user.fetchUserId(database, loggedInUsername), nameField.getText(), eventId));
            eventDetailsBack.setOnAction(e -> eventDetailsStage.close());

            Scene eventDetailsScene = new Scene(gridPane, 900, 600);
            eventDetailsStage.setScene(eventDetailsScene);
    
            eventDetailsStage.show();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Event not found.");
            alert.showAndWait();
        }
    } // end of showEventDetailsScreen
    
    public void registerUserForEvent(int userId, String eventName, int eventId) {
        try {
            if (!database.connect()) {
                showAlert("Failed to connect to the database.", AlertType.ERROR);
                return;
            }
    
            int roomCapacity = database.getRoomCapacityForEvent(eventId);
            int registeredUserCount = database.getRegisteredUserCountForEvent(eventName);
            if (registeredUserCount >= roomCapacity) {
            showAlert("Room capacity reached. Cannot register more users.", AlertType.INFORMATION);
            return;
            }
    
            if (database.isUserAlreadyRegisteredForEvent(userId, eventName)) {
                showAlert("You are already registered for this event!", AlertType.INFORMATION);
                return;
            }
    
            boolean success = user.insertUserData(database, userId, eventName);
    
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Registered for event successfully!");
                alert.showAndWait();
            } else {
                showAlert("Failed to register for event.", AlertType.ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("An error occurred while registering for the event.", AlertType.ERROR);
        } finally {
            database.close();
        }
    } // end of registerUserForEvent
    
    

    private void showFeedbackScreen() {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label eventLabel = new Label("Select Event:");
        ComboBox<Event> eventComboBox = new ComboBox<>();
        eventComboBox.setItems(FXCollections.observableArrayList(database.getAllEventsWhereUserRegistered(user.fetchUserId(database, user.getUsername()))));
        gridPane.add(eventLabel, 0, 0);
        gridPane.add(eventComboBox, 1, 0);

        Label descriptionLabel = new Label("Description:");
        TextArea descriptionTextArea = new TextArea();
        gridPane.add(descriptionLabel, 0, 1);
        gridPane.add(descriptionTextArea, 1, 1);

        Label ratingLabel = new Label("Rating (1-5):");
        TextField ratingTextField = new TextField();
        gridPane.add(ratingLabel, 0, 2);
        gridPane.add(ratingTextField, 1, 2);

        Button backButton = new Button("Back");
        Button addButton = new Button("Add");

        backButton.setOnAction(e -> primaryStage.setScene(mainScene));
        addButton.setOnAction(e -> {
            if (eventComboBox.getSelectionModel().getSelectedItem() == null) {
                showAlert("Please select an event", Alert.AlertType.WARNING);
                return;
            }
            addFeedback(user, eventComboBox.getSelectionModel().getSelectedItem(),
            descriptionTextArea.getText(), ratingTextField.getText());
        });

        HBox buttonBox = new HBox(10, backButton, addButton);
        buttonBox.setAlignment(Pos.CENTER);
        gridPane.add(buttonBox, 0, 3, 3, 1);

        Scene feedbackScene = new Scene(gridPane, 900, 600);

        primaryStage.setScene(feedbackScene);
    } // end of showFeedbackScreen

    private void addFeedback(User user, Event event, String description, String ratingText) {
        int rating;
        try {
            rating = Integer.parseInt(ratingText);
        } catch (NumberFormatException e) {
            showAlert("Rating must be a numeric value from 1 to 5", Alert.AlertType.WARNING);
            return;
        }
    
        if (description.isEmpty()) {
            showAlert("Feedback field empty", Alert.AlertType.WARNING);
            return;
        }
    
        if (rating < 1 || rating > 5) {
            showAlert("Please provide a rating 1-5", Alert.AlertType.WARNING);
            return;
        }
    
        if (!database.connect()) {
            showAlert("Failed to connect to database!", Alert.AlertType.ERROR);
            return;
        }
    
        if (database.leaveFeedback(event, user, description, rating)) {
            showAlert("Feedback successfully added!", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Error in feedback submission.", Alert.AlertType.ERROR);
        }
    
        database.close();
    } // end of addFeedback

    private void showRoomAvailabilityScreen() {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label venueLabel = new Label("Select Venue:");
        ComboBox<String> venueComboBox = new ComboBox<>();
        if (database.connect()) {
            ArrayList<String> venueNames = database.getVenueNames();
            venueComboBox.getItems().addAll(venueNames);
            database.close();
        }
        gridPane.add(venueLabel, 0, 0);
        gridPane.add(venueComboBox, 1, 0);

        ListView<String> roomListView = new ListView<>();
        gridPane.add(roomListView, 0, 1, 2, 1);

        venueComboBox.setOnAction(event -> {
            String selectedVenue = venueComboBox.getValue();
            if (selectedVenue != null) {
                if (database.connect()) {
                    ArrayList<Room> rooms = database.getRoomsByVenue(selectedVenue);
                    roomListView.getItems().clear();
                    for (Room room : rooms) {
                        String roomInfo = "Room " + room.getRoomNumber() + ": Available - "
                                + (room.isAvailability() ? "Yes" : "No");
                        roomListView.getItems().add(roomInfo);
                    }
                    database.close();
                }
            }
        });

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> primaryStage.setScene(mainScene));
        gridPane.add(backButton, 0, 2, 2, 1);

        Scene roomAvailabilityScene = new Scene(gridPane, 900, 600);
        primaryStage.setScene(roomAvailabilityScene);
    } // end of showRoomAvailabilityScreen

    private void showAlert(String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(alertType == Alert.AlertType.ERROR ? "Error" : "Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    } // end of showAlert

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter server: ");
        server = scanner.nextLine();

        System.out.print("Enter port: ");
        port = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter database: ");
        db = scanner.nextLine();

        System.out.print("Enter username: ");
        uname = scanner.nextLine();

        System.out.print("Enter password: ");
        pass = scanner.nextLine();

        scanner.close();

        database = new EventXdatabase("jdbc:mysql://" + server + ":" + port + "/" + db, uname, pass);

        if(database.connect()){
            System.out.println("Connection opened");

            launch(args);

            if(database.close()){
                System.out.println("Connection closed");
            }
        }

    } // end of main
}
