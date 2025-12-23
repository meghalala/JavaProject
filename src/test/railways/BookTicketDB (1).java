package test.railways;

import java.sql.*;
import java.util.Random;

 class BookTicketDB {

    // Generate 10-digit PNR
    public static String PnrGenerate() {
        Random rand = new Random();
        long number = 1000000000L + (long)(rand.nextDouble() * 9000000000L);
        return String.valueOf(number);
    }

    // Main ticket booking
    public static void TicketBooking(int trainNo, String travelDate, String concessionType, String classType, int passengerId) {
        try (Connection con = DBConnection.getConnection()) {

            // 1. Get train_id and status
            String trainQuery = "SELECT train_id, status FROM train WHERE train_no=?";
            PreparedStatement psTrain = con.prepareStatement(trainQuery);
            psTrain.setInt(1, trainNo);
            ResultSet rsTrain = psTrain.executeQuery();
            if (!rsTrain.next()) {
                System.out.println("Train not found!");
                return;
            }
            int trainId = rsTrain.getInt("train_id");
            String trainStatus = rsTrain.getString("status");

            // 2. Check if train is cancelled
            if (trainStatus.equalsIgnoreCase("Cancelled")) {
                System.out.println("Booking failed! Train " + trainNo + " is Cancelled.");
                return;
            }

            // 3. Check wallet balance
            String walletQuery = "SELECT balance FROM Wallet WHERE passenger_id=?";
            PreparedStatement psWallet = con.prepareStatement(walletQuery);
            psWallet.setInt(1, passengerId);
            ResultSet rsWallet = psWallet.executeQuery();

            if (!rsWallet.next()) {
                System.out.println("Wallet not found! Add cash before booking.");
                return;
            }
            double balance = rsWallet.getDouble("balance");

            // 4. Get coach info
            String coachQuery = "SELECT coach_id, total_seats, fare FROM coach WHERE train_id=? AND class_type=?";
            PreparedStatement psCoach = con.prepareStatement(coachQuery);
            psCoach.setInt(1, trainId);
            psCoach.setString(2, classType);
            ResultSet rsCoach = psCoach.executeQuery();

            if (!rsCoach.next()) {
                System.out.println("No coach found for this train/class!");
                return;
            }
            int coachId = rsCoach.getInt("coach_id");
            double fare = rsCoach.getDouble("fare");

            // 5. Check wallet for fare
            if (balance < fare) {
                System.out.println("Insufficient wallet balance! Add cash.");
                return;
            }

            // 6. Check available seat
            String seatQuery = "SELECT seat_id, seat_no FROM seat WHERE coach_id=? AND status='Available' LIMIT 1";
            PreparedStatement psSeat = con.prepareStatement(seatQuery);
            psSeat.setInt(1, coachId);
            ResultSet rsSeat = psSeat.executeQuery();

            int seatId = 0;
            String seatNo = "";
            String bookingStatus;
            double finalFare = fare;
            String pnr = PnrGenerate();

            if (rsSeat.next()) {
                seatId = rsSeat.getInt("seat_id");
                seatNo = rsSeat.getString("seat_no");

                String updateSeat = "UPDATE seat SET status='Booked', pnr=? WHERE seat_id=?";
                PreparedStatement psUpdateSeat = con.prepareStatement(updateSeat);
                psUpdateSeat.setString(1, pnr);
                psUpdateSeat.setInt(2, seatId);
                psUpdateSeat.executeUpdate();

                bookingStatus = "Confirmed";

            } else {
                // RAC/WL simplified
                bookingStatus = "WL";
                seatId = 0;
            }

            // 7. Insert booking
            String insertBooking = "INSERT INTO booking (pnr, passenger_id, train_id, seat_id, booking_date, travel_date, status, concession_type, class_type, fare) VALUES (?, ?, ?, ?, NOW(), ?, ?, ?, ?, ?)";
            PreparedStatement psBooking = con.prepareStatement(insertBooking);
            psBooking.setString(1, pnr);
            psBooking.setInt(2, passengerId);
            psBooking.setInt(3, trainId);
            if (seatId == 0) psBooking.setNull(4, Types.INTEGER);
            else psBooking.setInt(4, seatId);
            psBooking.setString(5, travelDate);
            psBooking.setString(6, bookingStatus);
            psBooking.setString(7, concessionType);
            psBooking.setString(8, classType);
            psBooking.setDouble(9, finalFare);
            psBooking.executeUpdate();

            // 8. Deduct wallet
            if (bookingStatus.equals("Confirmed") || bookingStatus.equals("RAC")) {
                String deductWallet = "UPDATE Wallet SET balance = balance - ? WHERE passenger_id=?";
                PreparedStatement psDeduct = con.prepareStatement(deductWallet);
                psDeduct.setDouble(1, finalFare);
                psDeduct.setInt(2, passengerId);
                psDeduct.executeUpdate();
            }

            // 9. Show ticket
            System.out.println("<===================== TICKET BOOKED =====================>");
            System.out.println("PNR Number       : " + pnr);
            System.out.println("Passenger ID     : " + passengerId);
            System.out.println("Train Number     : " + trainNo);
            System.out.println("Travel Date      : " + travelDate);
            System.out.println("Class Type       : " + classType);
            System.out.println("Concession Type  : " + concessionType);
            System.out.println("Fare             : ₹" + finalFare);
            System.out.println("Seat Number      : " + ((seatId > 0) ? seatNo : "Not Assigned"));
            System.out.println("Booking Status   : " + bookingStatus);
            System.out.println("<=========================================================>");

        } catch (Exception e) {
            System.out.println("Error in TicketBooking: " + e.getMessage());
        }
    }
}
