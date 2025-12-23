package test.railways;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

 class PNRCheck {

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
            if(!hasBookings) System.out.println("No bookings found for this passenger.");
        } catch(Exception e){
            System.out.println("Error fetching bookings: "+e.getMessage());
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
                System.out.println("No booking found with PNR: "+pnr);
            }
        } catch(Exception e){
            System.out.println("Error fetching PNR details: "+e.getMessage());
        }
    }
}
