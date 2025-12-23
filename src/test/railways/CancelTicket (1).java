package test.railways;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

 class CancelTicket {
    public static Scanner k = new Scanner(System.in);

    public static void cancelTicket(int passengerId) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.println(">> You selected: Cancel Ticket");
            System.out.print("Enter PNR to cancel: ");
            String pnr = k.next();

            // Fetch booking details
            String sqlBooking = "SELECT travel_date, fare, status, seat_id, class_type, train_id FROM booking WHERE pnr=? AND passenger_id=?";
            PreparedStatement ps = con.prepareStatement(sqlBooking);
            ps.setString(1, pnr);
            ps.setInt(2, passengerId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("Booking not found with this PNR for your account.");
                return;
            }

            String status = rs.getString("status");
            double fare = rs.getDouble("fare");
            int seatId = rs.getInt("seat_id");
            LocalDate travelDate = rs.getDate("travel_date").toLocalDate();
            String classType = rs.getString("class_type");
            int trainId = rs.getInt("train_id");
            LocalDate today = LocalDate.now();

            if (status.equalsIgnoreCase("Cancelled")) {
                System.out.println("This ticket is already cancelled.");
                return;
            }

            // Calculate refund
            long hoursLeft = ChronoUnit.HOURS.between(today.atStartOfDay(), travelDate.atStartOfDay());
            double refund = 0;
            if (status.equals("RAC")) refund = fare;
            else if (status.equals("Confirmed")) {
                if (hoursLeft > 24) refund = fare;
                else if (hoursLeft > 0) refund = fare * 0.5;
                else refund = 0;
            }

            // Update booking status
            String updateBooking = "UPDATE booking SET status='Cancelled' WHERE pnr=?";
            PreparedStatement psUpdate = con.prepareStatement(updateBooking);
            psUpdate.setString(1, pnr);
            psUpdate.executeUpdate();

            // Insert cancellation record (passenger_id removed)
            String insertCancel = "INSERT INTO cancellation(pnr, cancelled_at, refund_amount) VALUES (?, NOW(), ?)";
            PreparedStatement psCancel = con.prepareStatement(insertCancel);
            psCancel.setString(1, pnr);
            psCancel.setDouble(2, refund);
            psCancel.executeUpdate();

            // Update seat if booked
            if (seatId > 0) {
                String updateSeat = "UPDATE seat SET status='Available', pnr=NULL WHERE seat_id=?";
                PreparedStatement psSeat = con.prepareStatement(updateSeat);
                psSeat.setInt(1, seatId);
                psSeat.executeUpdate();

                // Promote RAC → Confirmed
                String racQuery = "SELECT pnr, passenger_id, fare FROM booking WHERE train_id=? AND class_type=? AND status='RAC' ORDER BY booking_date ASC LIMIT 1";
                PreparedStatement psRac = con.prepareStatement(racQuery);
                psRac.setInt(1, trainId);
                psRac.setString(2, classType);
                ResultSet rsRac = psRac.executeQuery();

                if (rsRac.next()) {
                    String racPnr = rsRac.getString("pnr");
                    int racPassengerId = rsRac.getInt("passenger_id");
                    double racFare = rsRac.getDouble("fare") * 2;

                    // Assign seat
                    String updateRacSeat = "UPDATE booking SET status='Confirmed', seat_id=? WHERE pnr=?";
                    PreparedStatement psUpdateRac = con.prepareStatement(updateRacSeat);
                    psUpdateRac.setInt(1, seatId);
                    psUpdateRac.setString(2, racPnr);
                    psUpdateRac.executeUpdate();

                    String seatUpdate = "UPDATE seat SET status='Booked', pnr=? WHERE seat_id=?";
                    PreparedStatement psSeatUpdate = con.prepareStatement(seatUpdate);
                    psSeatUpdate.setString(1, racPnr);
                    psSeatUpdate.setInt(2, seatId);
                    psSeatUpdate.executeUpdate();

                    String deductWallet = "UPDATE Wallet SET balance = balance - ? WHERE passenger_id=?";
                    PreparedStatement psWallet = con.prepareStatement(deductWallet);
                    psWallet.setDouble(1, racFare);
                    psWallet.setInt(2, racPassengerId);
                    psWallet.executeUpdate();

                    System.out.println("RAC passenger promoted to Confirmed. PNR: " + racPnr);
                }
            }

            // Refund wallet
            if (refund > 0) {
                String updateWallet = "UPDATE Wallet SET balance = balance + ? WHERE passenger_id=?";
                PreparedStatement psWallet = con.prepareStatement(updateWallet);
                psWallet.setDouble(1, refund);
                psWallet.setInt(2, passengerId);
                psWallet.executeUpdate();
            }

            System.out.println("Ticket cancelled successfully. Refund Amount: ₹" + refund);

        } catch (Exception e) {
            System.out.println("Error in cancelling ticket: " + e.getMessage());
        }
    }
}
