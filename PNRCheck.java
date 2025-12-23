package com.railway;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PNRCheck {

    public static void checkByPassengerId(int passengerId) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT b.pnr, t.train_no, t.name, b.travel_date, b.status, b.seat_id, b.concession_type, b.class_type, b.fare " +
                         "FROM booking b LEFT JOIN train t ON b.train_id=t.train_id " +
                         "WHERE b.passenger_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();

            boolean hasBookings = false;
            System.out.println("<===================== Your Bookings =====================>");
            while(rs.next()){
                hasBookings = true;
                Object seatObj = rs.getObject("seat_id");
                String seatDisplay = (seatObj == null) ? "N/A" : seatObj.toString();
                String travelDate = rs.getString("travel_date");

                System.out.printf("PNR: %s | Train: %d-%s | Date: %s | Class: %s | Fare: ₹%.2f | Concession: %s | Seat: %s | Status: %s%n",
                                  rs.getString("pnr"), rs.getInt("train_no"), rs.getString("name"),
                                  travelDate, rs.getString("class_type"), rs.getDouble("fare"),
                                  rs.getString("concession_type"), seatDisplay, rs.getString("status"));
            }
            if(!hasBookings) {
                System.out.println(" No bookings found for your account.");
                System.out.println("Book your first ticket to see booking history here!");
            }
        } catch(Exception e){
            System.out.println(" Unable to load booking history. Please try again later.");
        }
    }

    public static void checkByPNR(String pnr) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT b.pnr, t.train_no, t.name, b.travel_date, b.status, b.seat_id, b.concession_type, b.class_type, b.fare " +
                         "FROM booking b LEFT JOIN train t ON b.train_id=t.train_id " +
                         "WHERE b.pnr=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, pnr);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                Object seatObj = rs.getObject("seat_id");
                String seatDisplay = (seatObj == null) ? "N/A" : seatObj.toString();
                String travelDate = rs.getString("travel_date");

                System.out.printf("<===================== Booking Details =====================>%n");
                System.out.printf("PNR: %s | Train: %d-%s | Date: %s | Class: %s | Fare: ₹%.2f | Concession: %s | Seat: %s | Status: %s%n",
                                  rs.getString("pnr"), rs.getInt("train_no"), rs.getString("name"),
                                  travelDate, rs.getString("class_type"), rs.getDouble("fare"),
                                  rs.getString("concession_type"), seatDisplay, rs.getString("status"));
            } else {
                System.out.println(" PNR not found! Please check your PNR number and try again.");
                System.out.println(" Make sure you entered the correct 10-digit PNR number.");
            }
        } catch(Exception e){
            System.out.println(" Unable to check PNR status. Please try again later.");
        }
    }
}
