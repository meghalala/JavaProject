package test.railways;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

 class Passenger {
    public static Scanner k = new Scanner(System.in);
    public static int loggedPassengerId;

    // Main dashboard for logged-in passenger
    public static void optionPassenger(int userId) {
        loggedPassengerId = PassengerDB.getPassengerIdByUserId(userId);

        boolean f = true;
        while(f) {
            System.out.println("<================ Passenger Dashboard ================>");
            System.out.println("Welcome To The page!!");
            System.out.println("Please choose a Service :- ");
            System.out.println(" 1. Search Train");
            System.out.println(" 2. Book Ticket");
            System.out.println(" 3. Check Pnr Status");
            System.out.println(" 4. Wallet");  
            System.out.println(" 5. Cancel Ticket");
            System.out.println(" 6. File Complaint");
            System.out.println(" 7. Exit");
            System.out.print("Enter option :- ");
            int p = k.nextInt();

            switch(p) {
                case 1: SearchTrain(); break;
                case 2: BookTicket.book(loggedPassengerId); break;
                case 3: 
                    System.out.println(">> You selected: Check PNR Status");
                    System.out.println("Choose an option:");
                    System.out.println("1. Check specific ticket by PNR");
                    System.out.println("2. View all booking history");
                    System.out.print("Enter choice: ");
                    int checkChoice = k.nextInt();
                    switch(checkChoice){
                        case 1:
                            System.out.print("Enter PNR: ");
                            String pnr = k.next();
                            PNRCheck.checkByPNR(pnr);
                            break;
                        case 2:
                            PNRCheck.checkByPassengerId(loggedPassengerId);
                            break;
                        default:
                            System.out.println("Invalid choice. Returning to dashboard.");
                    }
                    break;
                case 4: walletMenu(); break;
                case 5:
    CancelTicket.cancelTicket(loggedPassengerId);
    break;
                
                   case 6:
    fileComplaint(loggedPassengerId);
                    break;
                    case 7:
                    System.out.println("Exiting Passenger Dashboard..."); 
                    f=false; 
                    break;
                default: 
                    System.out.println("Please choose Valid option..."); 
                    break;
            }
        }
    }
    public static void fileComplaint(int passengerId) {
    try (Connection con = DBConnection.getConnection()) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your PNR: ");
        String pnr = sc.nextLine();

        System.out.print("Enter your complaint: ");
        String complaintText = sc.nextLine();

        // Complaint insert karna
        String sql = "INSERT INTO complaints (pnr, complaint_text, status) VALUES (?, ?, 'Pending')";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, pnr);
        ps.setString(2, complaintText);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println(" Complaint filed successfully! Our support team will review it soon.");
        } else {
            System.out.println(" Failed to file complaint. Please try again.");
        }

    } catch (Exception e) {
        System.out.println(" Error while filing complaint: " + e.getMessage());
    }
}


    // Wallet submenu
    public static void walletMenu() {
        boolean w = true;
        while(w) {
            System.out.println("\n<================ Wallet Menu ================>");
            System.out.println(" 1. View Balance");
            System.out.println(" 2. Add Cash");
            System.out.println(" 3. Back");
            System.out.print("Enter choice :- ");
            int c = k.nextInt();
            switch(c){
                case 1: viewBalance(); break;
                case 2: addCash(); break;
                case 3: w=false; break;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static void viewBalance() {
        try(Connection con = DBConnection.getConnection()) {
            String sql = "SELECT balance FROM Wallet WHERE passenger_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, loggedPassengerId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) System.out.println(">> Current Wallet Balance: ₹" + rs.getDouble("balance"));
            else System.out.println(">> Wallet not found!");
        } catch(Exception e) {
            System.out.println("Error viewing balance: "+e.getMessage());
        }
    }

    public static void addCash() {
        System.out.print("Enter amount to add :- ");
        double amount = k.nextDouble();
        try(Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE Wallet SET balance=balance+? WHERE passenger_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, amount);
            ps.setInt(2, loggedPassengerId);
            int rows = ps.executeUpdate();
            if(rows>0) System.out.println(">> ₹"+amount+" added to wallet successfully!");
            else System.out.println(">> Wallet not found!");
        } catch(Exception e) {
            System.out.println("Error adding cash: "+e.getMessage());
        }
    }

    // Train search
    public static void SearchTrain() {
        System.out.println(">> You selected: Search Trains");
        System.out.println(">>Please enter Source, Destination, and Date of Journey.");
        System.out.print("Source from             :- ");
        String sourcefrom = k.next();
        System.out.print("Destination             :- ");
        String Dest = k.next();
        System.out.print("Date                    :- ");
        String Datee = k.next();
        FetchDetails(sourcefrom, Dest, Datee);
    }

    // Fetch train details
    public static void FetchDetails(String sourcefrom, String Dest, String Datee) {
        try(Connection con = DBConnection.getConnection()) {
            String sql = "SELECT train_no,name,source,destination,departure_time,arrival_time FROM Train WHERE source=? AND destination=? AND DATE(departure_time)=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, sourcefrom);
            ps.setString(2, Dest);
            ps.setString(3, Datee);
            ResultSet r = ps.executeQuery();

            System.out.printf("%-10s %-25s %-15s %-15s %-20s %-20s%n","Train No", "Name", "Source", "Destination", "Departure", "Arrival");
            System.out.println("--------------------------------------------------------------------------------------------------------------");

            boolean now = false;
            while(r.next()){
                now = true;
                System.out.printf("%-10s %-25s %-15s %-15s %-20s %-20s%n",
                        r.getInt("train_no"), r.getString("name"), r.getString("source"),
                        r.getString("destination"), r.getString("departure_time"), r.getString("arrival_time"));
            }
            if(!now) System.out.println("Trains Not Available at this Route..");
        } catch(Exception e){
            System.out.println(e);
        }
    }
}
