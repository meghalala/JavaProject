package test.railways;

import java.sql.*;
import java.util.Scanner;

public class AdminReportsComplaints {
    private static Scanner sc = new Scanner(System.in);

    public static void reportsAndComplaintsMenu() {
        while(true) {
            System.out.println("\n~~~ REVENUE & COMPLAINTS MANAGEMENT ~~~");
            System.out.println("1. Revenue Reports");
            System.out.println("2. View Complaints");
            System.out.println("3. Resolve Complaint");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch(ch) {
                case 1 -> revenueReports();
                case 2 -> viewAllComplaints();
                case 3 -> resolveComplaint();
                case 4 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void revenueReports() {
        while(true) {
            System.out.println("\n1. Daily\n2. Weekly\n3. Monthly\n4. Back");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();
            String condition = "";
            switch(ch) {
                case 1 -> condition = "DATE(booking_date) = CURDATE()";
                case 2 -> condition = "YEARWEEK(booking_date,1) = YEARWEEK(CURDATE(),1)";
                case 3 -> condition = "MONTH(booking_date)=MONTH(CURDATE()) AND YEAR(booking_date)=YEAR(CURDATE())";
                case 4 -> { return; }
                default -> { System.out.println("Invalid choice!"); continue; }
            }

            try(Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) as total_tickets, SUM(fare) as total_revenue FROM booking WHERE " + condition);
                ResultSet rs = ps.executeQuery();
                if(rs.next()) {
                    System.out.println("Total Tickets Sold: " + rs.getInt("total_tickets"));
                    System.out.println("Total Revenue: " + rs.getDouble("total_revenue"));
                }
            } catch(Exception e) { System.out.println("Error fetching revenue: "+e.getMessage()); }
        }
    }

    private static void viewAllComplaints() {
        try(Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM complaints");
            ResultSet rs = ps.executeQuery();
            System.out.println("\nID\tPNR\tComplaint\tStatus\tCreated At");
            while(rs.next()) {
                System.out.println(rs.getInt("complaint_id") + "\t" +
                        rs.getString("pnr") + "\t" +
                        rs.getString("complaint_text") + "\t" +
                        rs.getString("status") + "\t" +
                        rs.getTimestamp("created_at"));
            }
        } catch(Exception e) { System.out.println("Error: "+e.getMessage()); }
    }

    private static void resolveComplaint() {
        try(Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Complaint ID to resolve: ");
            int cid = sc.nextInt();
            sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE complaints SET status='Resolved' WHERE complaint_id=?");
            ps.setInt(1, cid);
            int rows = ps.executeUpdate();
            if(rows>0) System.out.println("Complaint resolved successfully!");
            else System.out.println("Complaint ID not found!");
        } catch(Exception e) { System.out.println("Error resolving complaint: "+e.getMessage()); }
    }
}
