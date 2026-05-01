import java.sql.*;
import java.util.*;

public class FlightBooking {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        // DB connection
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/airlinedb", "root", "Rijans@4589");

        con.setAutoCommit(false);

        try {
            // Input
            System.out.print("Enter Flight ID: ");
            int flightId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Passenger Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Seats Required: ");
            int seats = sc.nextInt();

            PreparedStatement ps1 = con.prepareStatement(
                "SELECT available_seats, price_per_seat FROM flights WHERE flight_id=?");
            ps1.setInt(1, flightId);

            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                int available = rs.getInt("available_seats");
                double price = rs.getDouble("price_per_seat");

                if (available >= seats) {

                    PreparedStatement ps2 = con.prepareStatement(
                        "UPDATE flights SET available_seats=? WHERE flight_id=?");
                    ps2.setInt(1, available - seats);
                    ps2.setInt(2, flightId);
                    ps2.executeUpdate();

                    double total = seats * price;

                    PreparedStatement ps3 = con.prepareStatement(
                        "INSERT INTO bookings(passenger_name, flight_id, seats_booked, total_amount) VALUES (?, ?, ?, ?)");
                    ps3.setString(1, name);
                    ps3.setInt(2, flightId);
                    ps3.setInt(3, seats);
                    ps3.setDouble(4, total);

                    ps3.executeUpdate();

                    con.commit();
                    System.out.println("Booking Successful!");

                } else {
                    con.rollback();
                    System.out.println("Booking Failed: Not enough seats available");
                }

            } else {
                System.out.println("Flight not found!");
            }

        } catch (Exception e) {
            con.rollback();
            System.out.println("Error occurred: " + e.getMessage());
        }

        con.close();
    }
}