# Football Squad Management System

*Manage Players. Track Injuries. Build Your Best XI.*

## Project Overview

A Java Swing-based desktop application designed to manage football players, track injuries, monitor recovery periods, and build an eligible football team using Object-Oriented Programming (OOP) principles.

## Key Features

- Add, update, delete, and search players.
- Player injury and recovery management.
- Automatic recovery date calculation.
- Medical clearance confirmation.
- Duplicate jersey number prevention.
- Dynamic squad overview.
- Modern and user-friendly GUI.
- Input validation and exception handling.

## Special Features

### 1. Injury-Based Player Eligibility System

- Injured players are automatically removed from the selected team.
- Players cannot be selected until their recovery period is completed and medical clearance is confirmed.

### 2. Maximum 11-Player Selection System

- A maximum of 11 players can be selected for the team.
- The system automatically prevents the selection of a 12th player.
- Only eligible players can be selected.

## OOP Concepts Implemented

| Concept | Implementation |
| --- | --- |
| Class and Object | Person, Player, Injury, and other classes |
| Abstraction | Abstract `Person` class |
| Encapsulation | Private fields, getters, and setters |
| Inheritance | `Player` extends `Person` |
| Polymorphism | Overridden `getDetails()` method |
| Composition | Player contains an Injury object |
| Aggregation | PlayerService manages a collection of Player objects |
| Constructor | Object initialization |
| Abstract Method | `getDetails()` in `Person` |
| Method Overriding | `getDetails()` in `Player` |
| Access Modifiers | `public` and `private` |
| `this` Keyword | Refers to the current object |
| `super` Keyword | Calls the parent class constructor |

## Additional Java Concepts

- ArrayList (Java Collections Framework)
- Exception Handling
- LocalDate (Java Date and Time API)
- Event Handling
- Conditional Statements
- Loops
- Package-based organization

## Technologies Used

- Java
- Java Swing
- Java AWT

## Development Tools

- Eclipse IDE
- Git
- GitHub

## Project Structure

```text
FootballSquadManagement/
├── src/
│   ├── main/
│   │   └── Main.java
│   ├── model/
│   │   ├── Person.java
│   │   ├── Player.java
│   │   └── Injury.java
│   ├── service/
│   │   └── PlayerService.java
│   └── ui/
│       └── FootballManagementGUI.java
└── README.md
```

## How to Run

1. Download or clone the repository.
2. Open Eclipse IDE with a compatible JDK configured.
3. Select **File > Import > General > Existing Projects into Workspace**.
4. Choose the project folder and click **Finish**. If the Eclipse project configuration files are missing, create a Java project and copy the `src` packages into it instead.
5. Open `src/main/Main.java`.
6. Right-click and select **Run As > Java Application**.

No external libraries or database are required.

## Limitations

- Player records are stored temporarily using ArrayList and are lost when the application closes.
- Medical clearance is confirmed manually by the user; the application does not provide medical assessments.

## Project Information

- **Category:** Java OOP Academic Project
- **Version:** 1.0.0
- **Architecture:** Package-based modular structure

## Developer

**Saiful Islam Bhuiyan**
