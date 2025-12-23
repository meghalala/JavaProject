package test.railways;

import java.util.Scanner;

public class AdminDashboard {
    public static Scanner sc = new Scanner(System.in);

    public static void startAdmin(int adminUserId) {
        while (true) {
            System.out.println("\n<================ Admin Dashboard ================>");
            System.out.println("Welcome, Admin!");
            System.out.println(" 1. Staff Management");
            System.out.println(" 2. Revenue & Complaints");
            System.out.println(" 3. Exit");
            System.out.print("Enter option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    AdminStaffManagement.staffMenu();
                    break;
                case 2:
                    AdminReportsComplaints.reportsAndComplaintsMenu();
                    break;
                case 3:
                    System.out.println("Exiting Admin Dashboard...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
