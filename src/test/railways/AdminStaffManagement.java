package test.railways;

import java.sql.*;
import java.util.Scanner;

public class AdminStaffManagement {
    private static Scanner sc = new Scanner(System.in);

    public static void staffMenu() {
        while (true) {
            System.out.println("\n~~~ STAFF MANAGEMENT ~~~");
            System.out.println("1. Add Staff");
            System.out.println("2. Remove Staff");
            System.out.println("3. View All Staff");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> addStaff();
                case 2 -> removeStaff();
                case 3 -> viewAllStaff();
                case 4 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void addStaff() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter staff name: ");
            String name = sc.nextLine();
            System.out.print("Enter role (RailwayStaff/TicketCollector): ");
            String role = sc.nextLine();
            System.out.print("Enter phone: ");
            String phone = sc.nextLine();

            String username = name.replaceAll("\\s","") + "_staff";
            String password = "pass123";

            PreparedStatement psUser = con.prepareStatement(
                "INSERT INTO user(username,password,role) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS);
            psUser.setString(1, username);
            psUser.setString(2, password);
            psUser.setString(3, role);
            psUser.executeUpdate();
            ResultSet rs = psUser.getGeneratedKeys();
            int userId = 0;
            if(rs.next()) userId = rs.getInt(1);

            PreparedStatement psStaff = con.prepareStatement(
                "INSERT INTO staff(name,role,phone) VALUES (?,?,?)");
            psStaff.setString(1,name);
            psStaff.setString(2,role);
            psStaff.setString(3,phone);
            psStaff.executeUpdate();

            System.out.println("Staff added successfully! Username: " + username + ", Password: " + password);
        } catch(Exception e) {
            System.out.println("Error adding staff: " + e.getMessage());
        }
    }

    private static void removeStaff() {
        try(Connection con = DBConnection.getConnection()) {
            viewAllStaff();
            System.out.print("Enter Staff ID to remove: ");
            int staffId = sc.nextInt();
            sc.nextLine();

            PreparedStatement ps = con.prepareStatement("DELETE FROM staff WHERE staff_id=?");
            ps.setInt(1, staffId);
            int rows = ps.executeUpdate();
            if(rows > 0) System.out.println("Staff removed successfully!");
            else System.out.println("Staff ID not found!");
        } catch(Exception e) {
            System.out.println("Error removing staff: "+e.getMessage());
        }
    }

    private static void viewAllStaff() {
        try(Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT staff_id,name,role,phone FROM staff");
            ResultSet rs = ps.executeQuery();
            System.out.println("\nID\tName\tRole\tPhone");
            while(rs.next()) {
                System.out.println(rs.getInt("staff_id") + "\t" +
                        rs.getString("name") + "\t" +
                        rs.getString("role") + "\t" +
                        rs.getString("phone"));
            }
        } catch(Exception e) {
            System.out.println("Error fetching staff: "+e.getMessage());
        }
    }
}
