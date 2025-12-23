package com.railway;

import java.sql.*;

public class LiveStatus {
    int trainId, platformNo;
    String delayInfo; // staff se: "Heavy rain 25" ya "Engine issue"
    boolean cancellationFlag;

    public void updateLiveStatus() {
        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false); // Transaction start

            //  Update or Insert LiveStatus
            String checkSql = "SELECT live_id FROM livestatus WHERE train_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, trainId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String updateSql = "UPDATE livestatus SET delay_info=?, platform_no=?, cancellation_flag=? WHERE train_id=?";
                PreparedStatement psUpdate = conn.prepareStatement(updateSql);
                psUpdate.setString(1, delayInfo);
                psUpdate.setInt(2, platformNo);
                psUpdate.setBoolean(3, cancellationFlag);
                psUpdate.setInt(4, trainId);
                psUpdate.executeUpdate();
                System.out.println("Live status updated successfully!");
            } else {
                String insertSql = "INSERT INTO livestatus (train_id, delay_info, platform_no, cancellation_flag) VALUES (?, ?, ?, ?)";
                PreparedStatement psInsert = conn.prepareStatement(insertSql);
                psInsert.setInt(1, trainId);
                psInsert.setString(2, delayInfo);
                psInsert.setInt(3, platformNo);
                psInsert.setBoolean(4, cancellationFlag);
                psInsert.executeUpdate();
                System.out.println("Live status added successfully!");
            }

            //  Update train table status
            String trainStatus = cancellationFlag ? "Cancelled" : "Running";
            String trainUpdateSql = "UPDATE train SET status=? WHERE train_id=?";
            PreparedStatement psTrain = conn.prepareStatement(trainUpdateSql);
            psTrain.setString(1, trainStatus);
            psTrain.setInt(2, trainId);
            psTrain.executeUpdate();

            //  Update departure time if delay
            if (!cancellationFlag && delayInfo != null && !delayInfo.isEmpty()) {
                int delayMinutes = extractDelayMinutes(delayInfo);
                if (delayMinutes > 0) {
                    String updateTimeSql = "UPDATE train SET departure_time = DATE_ADD(departure_time, INTERVAL ? MINUTE) WHERE train_id=?";
                    PreparedStatement psTime = conn.prepareStatement(updateTimeSql);
                    psTime.setInt(1, delayMinutes);
                    psTime.setInt(2, trainId);
                    psTime.executeUpdate();
                }
            }

            //  Notify passengers & refund if cancelled
            String fetchPassengers = "SELECT passenger_id, fare FROM booking WHERE train_id=? AND status IN ('Confirmed','RAC')";
            PreparedStatement psPassengers = conn.prepareStatement(fetchPassengers);
            psPassengers.setInt(1, trainId);
            ResultSet rsPassengers = psPassengers.executeQuery();

            while (rsPassengers.next()) {
                int passengerId = rsPassengers.getInt("passenger_id");
                double fare = rsPassengers.getDouble("fare");
                String message = "";
if (cancellationFlag) {
    // Cancel notification
    message = "Train " + trainId + " cancelled. Reason: " + delayInfo;

    // Refund wallet
    String updateWallet = "UPDATE wallet SET balance = balance + ? WHERE passenger_id=?";
    PreparedStatement psWallet = conn.prepareStatement(updateWallet);
    psWallet.setDouble(1, fare);
    psWallet.setInt(2, passengerId);
    psWallet.executeUpdate();

} else if (delayInfo != null && !delayInfo.isEmpty()) {
    // Delay notification
    String[] parts = delayInfo.split(" ");
    // Last part is time, rest is reason
    String time = parts[parts.length - 1];
    StringBuilder reasonBuilder = new StringBuilder();
    for (int i = 0; i < parts.length - 1; i++) {
        reasonBuilder.append(parts[i]);
        if (i < parts.length - 2) reasonBuilder.append(" ");
    }
    String reason = reasonBuilder.toString();

    message = "Train " + trainId + " delayed. Reason: " + reason + " Time " + time + " min";
}


                if (!message.isEmpty()) {
                    String insertNotification = "INSERT INTO notifications(passenger_id, message) VALUES(?,?)";
                    PreparedStatement psNotify = conn.prepareStatement(insertNotification);
                    psNotify.setInt(1, passengerId);
                    psNotify.setString(2, message);
                    psNotify.executeUpdate();
                }
            }

            //  If cancelled, update bookings + delete seats & coaches
            if (cancellationFlag) {
                // Cancel bookings
                String updateBooking = "UPDATE booking SET status='Cancelled', seat_id=NULL WHERE train_id=?";
                PreparedStatement psBooking = conn.prepareStatement(updateBooking);
                psBooking.setInt(1, trainId);
                psBooking.executeUpdate();

                // Delete seats
                String deleteSeats = "DELETE FROM seat WHERE coach_id IN (SELECT coach_id FROM coach WHERE train_id=?)";
                PreparedStatement psSeats = conn.prepareStatement(deleteSeats);
                psSeats.setInt(1, trainId);
                psSeats.executeUpdate();

                // Delete coaches
                String deleteCoaches = "DELETE FROM coach WHERE train_id=?";
                PreparedStatement psCoaches = conn.prepareStatement(deleteCoaches);
                psCoaches.setInt(1, trainId);
                psCoaches.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                Connection conn = DBConnection.getConnection();
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    // Extract delay minutes from delayInfo string
    private int extractDelayMinutes(String delayInfo) {
        try {
            String[] parts = delayInfo.split(" ");
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (Exception e) {
            return 0;
        }
    }
}
