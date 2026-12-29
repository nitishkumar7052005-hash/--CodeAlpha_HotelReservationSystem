import java.util.*;
import java.io.*;
class Room {
    int roomNumber;
    String category;
    double price;
    boolean isBooked;

    Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isBooked = false;
    }

    void displayRoom() {
        System.out.println(
            "Room: " + roomNumber +
            " | Category: " + category +
            " | Price: Rs." + price +
            " | Status: " + (isBooked ? "Booked" : "Available")
        );
    }
}

class Booking {
    int bookingId;
    String customerName;
    int roomNumber;
    int nights;
    double totalAmount;

    Booking(int bookingId, String customerName,
            int roomNumber, int nights, double totalAmount) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.nights = nights;
        this.totalAmount = totalAmount;
    }

    void displayBooking() {
        System.out.println("\nBooking ID: " + bookingId);
        System.out.println("Customer: " + customerName);
        System.out.println("Room Number: " + roomNumber);
        System.out.println("Nights: " + nights);
        System.out.println("Total Amount: Rs." + totalAmount);
        System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
    }
}

public class HotelReservationSystem {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static int nextBookingId = 1001;

    static final String FILE_NAME = "bookings.txt";

    // Add hotel rooms
    static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
        rooms.add(new Room(401, "Deluxe", 2500));
        rooms.add(new Room(402, "Suite", 4000));
        rooms.add(new Room(501, "VIP", 5000));
    }

    // Display all rooms
    static void viewRooms() {
        System.out.println("\n===== HOTEL ROOMS =====");

        for (Room room : rooms) {
            room.displayRoom();
        }
    }

    // Search rooms by category
    static void searchRooms() {
        System.out.print("Enter category (Standard/Deluxe/Suite/VIP): ");
        String category = sc.nextLine();

        boolean found = false;

        for (Room room : rooms) {
            if (room.category.equalsIgnoreCase(category)
                    && !room.isBooked) {
                room.displayRoom();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No available rooms found!");
        }
    }

    // Save booking in file
    static void saveBooking(Booking booking) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true);
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write(
                booking.bookingId + "," +
                booking.customerName.replace(",", " ") + "," +
                booking.roomNumber + "," +
                booking.nights + "," +
                booking.totalAmount
            );

            bw.newLine();

        } catch (IOException e) {
            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    // Book a room
    static void bookRoom() {
        viewRooms();
        System.out.print("\nEnter room number: ");
        int roomNo = readInt();

        Room selectedRoom = null;

        for (Room room : rooms) {
            if (room.roomNumber == roomNo && !room.isBooked) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("Room not available!");
            return;
        }

        System.out.print("Enter customer name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Customer name cannot be empty!");
            return;
        }

        System.out.print("Enter number of nights: ");
        int nights = readInt();

        if (nights <= 0) {
            System.out.println("Invalid number of nights!");
            return;
        }

        double total = selectedRoom.price * nights;

        System.out.println("\n===== PAYMENT =====");
        System.out.println("Room Price: Rs." + selectedRoom.price);
        System.out.println("Nights: " + nights);
        System.out.println("Total Amount: Rs." + total);

        System.out.print("Confirm payment? (yes/no): ");
        String payment = sc.nextLine();

        if (!payment.equalsIgnoreCase("yes")) {
            System.out.println("Payment cancelled. Booking not completed.");
            return;
        }

        selectedRoom.isBooked = true;

        Booking booking = new Booking(
            nextBookingId++,
            name,
            roomNo,
            nights,
            total
        );

        bookings.add(booking);
        saveBooking(booking);

        System.out.println("\nPayment Successful!");
        System.out.println("Room Booked Successfully!");
        booking.displayBooking();
    }

    // View current session bookings
    static void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found in this session!");
            return;
        }

        System.out.println("\n===== BOOKING DETAILS =====");

        for (Booking booking : bookings) {
            booking.displayBooking();
        }
    }

    // Cancel booking
    static void cancelBooking() {
        System.out.print("Enter Booking ID: ");
        int id = readInt();

        Booking selectedBooking = null;

        for (Booking booking : bookings) {
            if (booking.bookingId == id) {
                selectedBooking = booking;
                break;
            }
        }

        if (selectedBooking == null) {
            System.out.println("Booking not found in current session!");
            return;
        }

        for (Room room : rooms) {
            if (room.roomNumber == selectedBooking.roomNumber) {
                room.isBooked = false;
                break;
            }
        }

        bookings.remove(selectedBooking);

        System.out.println("Booking cancelled successfully!");
        System.out.println("Note: This demo does not process actual refunds.");
    }

    // Safe integer input
    static int readInt() {
        while (true) {
            try {
                int value = Integer.parseInt(sc.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    // Main menu
    public static void main(String[] args) {
        initializeRooms();
        int choice;
        do {
            System.out.println("\n=========================================================");
            System.out.println("     HOTEL RESERVATION SYSTEM");
            System.out.println("============================================================");
            System.out.println("1. View All Rooms");
            System.out.println("2. Search Available Rooms");
            System.out.println("3. Book a Room");
            System.out.println("4. View Bookings");
            System.out.println("5. Cancel Booking");
            System.out.println("6. Exit");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            choice = readInt();
            switch (choice) {
                case 1:
                    viewRooms();
                    break;
                case 2:
                    searchRooms();
                    break;
                case 3:
                    bookRoom();
                    break;
                case 4:
                    viewBookings();
                    break;
                case 5:
                    cancelBooking();
                    break;
                case 6:
                    System.out.println("Thank you for using our system!");
                    break;
                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 6);

        sc.close();
    }
}
