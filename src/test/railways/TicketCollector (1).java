package test.railways;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

 class TicketCollector {
    private String name;

    public TicketCollector(String name) {
        this.name = name;
    }

    public void checkTicket(PassengerData p) {
        System.out.println("\nChecking PNR: " + p.passenger_id);
        if (!p.valid) {
            System.out.println("Invalid Ticket! Applying fine...");
            applyFine(p);
            return;
        }

        switch (p.status.toLowerCase()) {
            case "confirmed":
                System.out.println("Seat Confirmed: " + p.seatNo);
                showPassengerDetails(p);
                break;
            case "rac":
                System.out.println("Ticket is RAC (Partial seat).");
                showPassengerDetails(p);
                break;
            case "wl":
                System.out.println("Ticket is WAITLIST.");
                showPassengerDetails(p);
                break;
            default:
                System.out.println("Invalid Status Found.");
                break;
        }
    }

    public void applyFine(PassengerData p) {
        System.out.println("Fine of Rs. 500 charged to passenger: " + p.name);
        try (Connection con = DBConnection.getConnection()) {
            addFineToDB(con, p);
        } catch (SQLException e) {
            System.err.println("Error while applying fine to DB: " + e.getMessage());
        }
    }

    public void upgradePassenger(PassengerData p) {
        System.out.println("\nUpgrading Passenger: " + p.name);
        String oldStatus = p.status;
        if (oldStatus.equalsIgnoreCase("RAC")) {
            p.status = "Confirmed";
            p.seatNo = "B2-40"; // Example; real mapping from DB may be needed
            System.out.println("RAC upgraded to CONFIRMED for Passenger_id " + p.passenger_id);
        } else if (oldStatus.equalsIgnoreCase("WL")) {
            p.status = "RAC";
            System.out.println("WL upgraded to RAC for Passenger_id " + p.passenger_id);
        } else {
            System.out.println("Already Confirmed. No upgrade needed.");
        }

        try (Connection con = DBConnection.getConnection()) {
            updatePassengerStatusInDB(con, p);
        } catch (SQLException e) {
            System.err.println("Error while upgrading passenger in DB: " + e.getMessage());
        }
    }

    public void reportMisuse(PassengerData p, String reason) {
        System.out.println("Misuse Report: " + reason + " for Passenger " + p.name + " (Passenger_id " + p.passenger_id + ")");
        try (Connection con = DBConnection.getConnection()) {
            addMisuseReportToDB(con, p, reason);
        } catch (SQLException e) {
            System.err.println("Error while reporting misuse to DB: " + e.getMessage());
        }
    }

    private void addFineToDB(Connection con, PassengerData p) throws SQLException {
        String query = "INSERT INTO fine (pnr, reason, amount, fine_date) VALUES (?, ?, ?, NOW())";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, p.passenger_id);
            ps.setString(2, "Invalid Ticket");
            ps.setDouble(3, 500.0);
            ps.executeUpdate();
            System.out.println("Fine entry added to the database.");
        }
    }

    private void addMisuseReportToDB(Connection con, PassengerData p, String reason) throws SQLException {
        String query = "INSERT INTO misuse_report (pnr, report_type, description, report_date) VALUES (?, ?, ?, NOW())";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, p.passenger_id);
            ps.setString(2, reason);
            ps.setString(3, "Reported by TC: " + this.name);
            ps.executeUpdate();
            System.out.println("Misuse report added to the database.");
        }
    }

    private void updatePassengerStatusInDB(Connection con, PassengerData p) throws SQLException {
        String query = "UPDATE bookings SET status = ? WHERE pnr = ?";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, p.status);
            ps.setString(2, p.passenger_id);
            ps.executeUpdate();
            System.out.println("Passenger status updated in the database.");
        }
    }

    public void showPassengerDetails(PassengerData p) {
        System.out.println("\n--- Passenger Details ---");
        System.out.println("PNR: " + p.passenger_id);
        System.out.println("Name: " + p.name);
        System.out.println("Age: " + p.age);
        System.out.println("Gender: " + p.gender);
        System.out.println("ID Proof: " + p.id_proof);
        System.out.println("Email: " + p.email);
        System.out.println("Seat No: " + p.seatNo);
        System.out.println("Status: " + p.status);
        System.out.println("Valid Ticket: " + p.valid);
    }
}
