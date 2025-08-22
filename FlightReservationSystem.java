import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class FlightReservationSystem extends JFrame {
    ArrayList<Flight> flights = new ArrayList<>();
    DefaultListModel<String> flightListModel = new DefaultListModel<>();
    JTextArea outputArea = new JTextArea();

    final String PASSWORD_FILE = "password.txt";
    final String FLIGHT_FILE = "flights.txt";
    boolean isAdmin = false;

    public static void main(String[] args) {
        new FlightReservationSystem();
    }

    public FlightReservationSystem() {
        setTitle("Flight Reservation System");
        setSize(700, 600);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        ensurePasswordFileExists();
        selectUserRole();
        loadFlights();

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1));
        JList<String> flightJList = new JList<>(flightListModel);
        JScrollPane listScroll = new JScrollPane(flightJList);

        outputArea.setEditable(false);
        outputArea.setRows(10);
        JScrollPane outputScroll = new JScrollPane(outputArea);

        JButton addFlight = new JButton("Add Flight");
        JButton removeFlight = new JButton("Remove Flight");
        JButton changePassword = new JButton("Change Password");
        JButton showBookings = new JButton("Show Bookings");
        JButton bookSeat = new JButton("Book Seat");
        JButton cancelSeat = new JButton("Cancel Seat");
        JButton printTicket = new JButton("Print Ticket");
        JButton exit = new JButton("Exit");

        if (isAdmin) {
            buttonPanel.add(addFlight);
            buttonPanel.add(removeFlight);
            buttonPanel.add(showBookings);
            buttonPanel.add(changePassword);
            
        } else {
            buttonPanel.add(bookSeat);
            buttonPanel.add(cancelSeat);
            buttonPanel.add(printTicket);
        }
        buttonPanel.add(exit);

        add(buttonPanel, BorderLayout.WEST);
        add(listScroll, BorderLayout.CENTER);
        add(outputScroll, BorderLayout.SOUTH);
//Buttons.
//ADMIN
        addFlight.addActionListener(e -> {
            String src = JOptionPane.showInputDialog("Source:");
            String dest = JOptionPane.showInputDialog("Destination:");
            String priceStr = JOptionPane.showInputDialog("Price:");
            try {
                double price = Double.parseDouble(priceStr);
                Flight f = new Flight(src, dest, price);
                flights.add(f);
                refreshFlightList();
                saveFlights();
                outputArea.append("Added: " + f + "\n");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        });

        removeFlight.addActionListener(e -> {
            int index = flightJList.getSelectedIndex();
            if (index >= 0) {
                Flight removed = flights.remove(index);
                refreshFlightList();
                saveFlights();
                outputArea.append("Removed: " + removed + "\n");
            }
        });

        showBookings.addActionListener(e ->{
            outputArea.append("All Bookings:\n");
    for (Flight f : flights) {
        outputArea.append(f.source + " to " + f.destination + ":\n");
        if (f.passengers.isEmpty()) {
            outputArea.append("  No bookings.\n");
        } else {
            for (String p : f.passengers) {
                String[] parts = p.split(",");
                outputArea.append("  Name: " + parts[0] + ", CNIC: " + parts[1] + ", Seat: " + parts[2] + "\n");
            }
        }
    }
    outputArea.append("\n");
        });

        changePassword.addActionListener(e -> {
            String oldPass = JOptionPane.showInputDialog("Current Password:");
            String savedPass = readPassword();
            if (oldPass.equals(savedPass)) {
                String newPass = JOptionPane.showInputDialog("New Password:");
                if (newPass != null && !newPass.isEmpty()) {
                    try (PrintWriter out = new PrintWriter(PASSWORD_FILE)) {
                        out.print(newPass);
                        outputArea.append("Password changed successfully.\n");
                    } catch (Exception ex) {
                        outputArea.append("Error writing password.\n");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect password");
            }
        });
//USER
        bookSeat.addActionListener(e -> {
            int index = flightJList.getSelectedIndex();
            if (index >= 0) {
                Flight f = flights.get(index);
                String name = JOptionPane.showInputDialog("Your Name:");
                String cnic = JOptionPane.showInputDialog("Your CNIC (xxxxx-xxxxxxx-x):");
                if (name != null && cnic != null && cnic.matches("\\d{5}-\\d{7}-\\d")) {
                    String seat = f.bookSeat(name, cnic);
                    if (seat != null) {
                        refreshFlightList();
                        saveFlights();
                        outputArea.append("Seat " + seat + " booked on " + f + "\n");
                    } else {
                        outputArea.append("No seats left.\n");
                    }
                } else {
                    outputArea.append("Invalid name or CNIC.\n");
                }
            }
        });

        
        cancelSeat.addActionListener(e -> {
            int index = flightJList.getSelectedIndex();
            if (index >= 0) {
                Flight f = flights.get(index);
                String cnic = JOptionPane.showInputDialog("Enter your CNIC to cancel booking:");
                if (cnic != null) {
                    String cancelledSeat = f.cancelSeatByCNIC(cnic);
                    if (cancelledSeat != null) {
                        refreshFlightList();
                        saveFlights();
                        outputArea.append("Cancelled seat " + cancelledSeat + "\n");
                    } else {
                        outputArea.append("No booking found for this CNIC.\n");
                    }
                }
            }
        });

        
        printTicket.addActionListener(e -> {
            String cnic = JOptionPane.showInputDialog("Enter your CNIC:");
            if (cnic != null) {
                for (Flight f : flights) {
                    String ticket = f.getTicketByCNIC(cnic);
                    if (ticket != null) {
                        try (PrintWriter out = new PrintWriter("ticket.txt")) {
                            out.print(ticket);
                            outputArea.append("Ticket printed.\n");
                        } catch (Exception ex) {
                            outputArea.append("Error printing ticket.\n");
                        }
                        return;
                    }
                }
                outputArea.append("No ticket found.\n");
            }
        });

        exit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }
//METHODS
// method for selecting Mode.
    void selectUserRole() {
        String[] options = {"Admin", "User"};
        int role = JOptionPane.showOptionDialog(this, "Login as:", "Select Role", 0, 3, null, options, options[0]);
        if (role == 0) {
            String input = JOptionPane.showInputDialog("Enter Admin Password:");
            String correct = readPassword();
            if (input != null && input.equals(correct)) isAdmin = true;
            else JOptionPane.showMessageDialog(this, "Wrong password. User mode activated.");
        }
    }

    void ensurePasswordFileExists() {
        File file = new File(PASSWORD_FILE);
        if (!file.exists()) {
            try (PrintWriter out = new PrintWriter(PASSWORD_FILE)) {
                out.print("admin");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error creating password file.");
            }
        }
    }
// method for reading password from password file.. used in change password functionality.
    String readPassword() {
        try (Scanner sc = new Scanner(new File(PASSWORD_FILE))) {
            return sc.nextLine();
        } catch (Exception e) {
            return "admin";
        }
    }
// method for loading flights.
    void loadFlights() {
        try (Scanner sc = new Scanner(new File(FLIGHT_FILE))) {
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(",", 5);
                Flight f = new Flight(parts[0], parts[1], Double.parseDouble(parts[2]));
                f.loadSeats(parts[3]);
                if (parts.length>=5){
                    f.loadPassengers(parts[4]);
                }
                flights.add(f);
            }
        } catch (Exception e) {}
        refreshFlightList();
    }
// method for saving flights.
    void saveFlights() {
        try (PrintWriter out = new PrintWriter(FLIGHT_FILE)) {
            for (Flight f : flights) {
                out.println(f.source + "," + f.destination + "," + f.price + "," + f.seatData() + "," + f.passengerData());

            }
        } catch (Exception e) {
            outputArea.append("Error saving flights.\n");
        }
    }
// method for refreshing filghts list array which display flights on the screen.
    void refreshFlightList() {
        flightListModel.clear();
        for (Flight f : flights) {
            flightListModel.addElement(f.toString());
        }
    }
//flight data
    static class Flight {
        String source, destination;
        double price;
        String[][] seats = new String[5][4];
        ArrayList<String> passengers = new ArrayList<>();

        Flight(String s, String d, double p) {
            source = s; destination = d; price = p;
        }

        String bookSeat(String name, String cnic) {
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    if (seats[i][j] == null) {
                        seats[i][j] = name + "(" + cnic + ")";
                        passengers.add(name + "," + cnic + "," + (char)(i + 'A') + (j + 1));
                        return "" + (char)(i + 'A') + (j + 1);
                    }
                }
            }
            return null;
        }

        String passengerData() {
    return String.join(";", passengers); // Each passenger as "name,cnic,seat"
}

    void loadPassengers(String data) {
    if (data.isEmpty()) return;
    String[] entries = data.split(";");
    passengers.clear();
    for (String p : entries) {
        passengers.add(p);
    }
}
        

        String cancelSeatByCNIC(String cnic) {
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    String s = seats[i][j];
                    if (s != null && s.contains("(" + cnic + ")")) {
                        seats[i][j] = null;
                        String seatNum = "" + (char)(i + 'A') + (j + 1);
                        passengers.removeIf(p -> p.split(",")[1].equals(cnic));
                        return seatNum;
                    }
                }
            }
            return null;
        }

        String getTicketByCNIC(String cnic) {
            for (String p : passengers) {
                if (p.split(",")[1].equals(cnic)) {
                    String[] parts = p.split(",");
                    return "Name: " + parts[0] + "\nCNIC: " + parts[1] + "\nSeat: " + parts[2] +
                           "\nFrom: " + source + "\nTo: " + destination + "\nPrice: Rs." + price + "\n";
                }
            }
            return null;
        }

        String seatData() {
            StringBuilder sb = new StringBuilder();
            for (String[] row : seats)
                for (String s : row)
                    sb.append(s == null ? "0" : "1");
            return sb.toString();
        }

        void loadSeats(String data) {
            int k = 0;
            for (int i = 0; i < 5; i++)
                for (int j = 0; j < 4; j++, k++)
                    seats[i][j] = data.charAt(k) == '1' ? "Booked" : null;
        }

        public String toString() {
            int free = 0;
            for (String[] row : seats)
                for (String s : row)
                    if (s == null) free++;
            return source + " -> " + destination + " (Rs." + price + ", Seats left: " + free + ")";
        }
    }
}
