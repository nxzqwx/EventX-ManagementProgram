EventX - Event Management System

EventX is a Java-based desktop application designed for managing events, presenters, and room assignments. This project serves as a demonstration of relational database connectivity, secure authentication practices, and the MVC (Model-View-Controller) architecture.
Key Features

    Complete CRUD Operations: Create, Read, Update, and Delete events, users, and rooms.
    Database Integration: Direct interaction with a MySQL database using JDBC.
    Security First: Implemented custom password hashing (PasswordHashing.java) to ensure user data protection.
    MVC Architecture: Clear separation of concerns between Model (Event, User), View (GUI), and Presenter layers.
    Complex SQL Queries: Utilizes JOIN operations and Prepared Statements to safely fetch and manage data.

Tech Stack

    Java (Core Logic)
    JavaFX (Graphical User Interface)
    MySQL (Relational Database)
    JDBC (Database Connectivity)

Setup and Installation
⚠️ Important: Java Version Requirements

This project is optimized for Java 1.8 (Java 8). It is highly recommended to run this application using JDK 1.8 because it includes JavaFX as part of the standard library. Using newer Java versions (Java 11+) may require additional manual configuration of JavaFX modules and dependencies.
How to Run

    Clone the repository.
    Import the provided SQL schema into your local MySQL instance.
    Configure the database url, username, and password in EventXdatabase.java.
    Run the application via the GUI.java main class.

Project Structure

    src/EventXdatabase.java: Handles database connections and core query execution.
    src/Presenter.java: Coordinates logic between the GUI and the database layer.
    src/PasswordHashing.java: Security utility for encrypting user credentials.

