# IT Helpdesk Ticket Management System

A Java-based console application developed using Object-Oriented Programming principles to manage technical support requests in an educational institution.

## Project Overview

The system allows students to register technical complaints, technicians to be assigned to tickets, and users to track ticket progress through different stages.

## Key Features

- Create support tickets with unique IDs
- Assign technicians to tickets
- Update ticket status and priority
- Search and view support requests
- Maintain ticket activity history
- Display service analytics and statistics
- Save ticket records using Java object serialization

## Technologies Used

- Java (JDK 21)
- Object-Oriented Programming
- Java Collections Framework
- ArrayList
- File Handling
- Object Serialization

## OOP Concepts Implemented

- Encapsulation
- Inheritance
- Abstraction
- Polymorphism
- Interfaces
- Enums
- Exception Handling

## Project Structure

The application is organized into logically separated classes within `Main.java`:

- `Identifiable` – Interface
- `User` – Abstract base class
- `Student` and `Technician` – Inherited classes
- `Ticket` – Ticket management
- `Activity` – Activity history
- `TicketRepository` – Data storage and retrieval
- `HelpdeskService` – Business logic
- `Main` – Application entry point and console interface

## How to Run

Ensure Java JDK 21 or a compatible version is installed.

Compile:

```bash
javac Main.java
```

Run:

```bash
java Main
```

## Data Storage

Ticket records are stored locally using Java object serialization in `helpdesk-data.ser`.

## Future Enhancements

- Graphical user interface using JavaFX or Swing
- Database integration using MySQL
- User authentication
- Email notifications
- Web-based interface

## Application Screenshots

### Dashboard
![Dashboard](<Image 14-12-26 at 21.06.png>)

### Ticket Details
![Ticket Details](<Image 20-12-26 at 13.20.png>)

### Service Analytics
![Service Analytics](<Image 20-12-26 at 13.21.png>)
