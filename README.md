# Flight Reservation System ✈️

A simple Java Swing-based Flight Reservation System that allows both admins and users to manage flights and reservations.
This project is beginner-friendly and demonstrates GUI programming, file handling, and array/ArrayList usage in Java.

# Features
👨‍💼 **Admin**

Login with password (stored in password.txt)

Add new flights ✈️

Remove existing flights 🗑️

Change admin password 🔑

View all bookings

👤 **User**

View available flights

Book a seat with Name + CNIC

Cancel a seat

Print ticket details

Data is stored persistently in files (flights.txt, password.txt)

# How It Works

On startup, the system asks whether you are Admin or User.

Admin functions require a password (default is set in password.txt(**abcd1234**)).

Flight data and user bookings are saved in flights.txt.

The GUI is built using Java Swing.

# Requirements

Java 8 or higher

Any IDE (IntelliJ, Eclipse, NetBeans) or run via terminal

# How to Run
**Compile**
javac FlightReservationSystem.java

**Run**
java FlightReservationSystem

# File Structure

FlightReservationSystem.java → Main program (GUI + logic)

flights.txt → Stores all flights and booking data

password.txt → Stores the admin password

