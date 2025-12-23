package test.railways;

import java.sql.*;

 class RailwaySystem {

  public static void RailwayStaffRole(){
        
        System.out.println("~~~ Railway Management System ~~~");
        
        while (true) {
            showMenu();
            int choice = InputValidator.getValidInt("Enter your choice: ");
            
            switch (choice) {
                case 1 -> addTrain();
                case 2 -> addCoaches();
                case 3 -> addPricing();
                case 4 -> allocateQuota();
                case 5 -> updateLiveStatus();
                case 6 -> viewTrains();
                case 7 -> viewTrainDetails();
                case 8 -> {
                  //  System.out.println(" thank you for again visit Railway Staff System!");
                    System.out.println(" thank you for again visit Indian Railways Reservation System !");
                    System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
                
                    System.exit(0);
             // Real query example
             String sql = "SELECT COUNT(*) as bookings, SUM(fare) as revenue FROM bookings WHERE DATE(booking_date) = CURDATE()";
// Real query example
//String sql = "SELECT COUNT(*) as bookings, SUM(fare) as revenue FROM bookings WHERE DATE(booking_date) = CURDATE()";
   }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }
    
    static void showMenu() {
        System.out.println("\n~~~MENU ~~~");
        System.out.println("1. Add Train");
        System.out.println("2. Add Coaches");
        System.out.println("3. Add Pricing for Coaches");
        System.out.println("4. Allocate Quota");
        System.out.println("5. Update Live Status");
        System.out.println("6. View All Trains");
        System.out.println("7. View Train Details");
        System.out.println("8. Exit");
        System.out.println("~~~~~~~~~~~~~~~~~~~~~~`");
    }
    
    static void addTrain() {
        Train train = new Train();
        System.out.println("\n~~~ Add Train ~~~");
       // System.out.print("Enter train number: ");
        train.trainNo = InputValidator.getValidString("Enter train number: ");
        train.name = InputValidator.getValidString("Enter train name: ");
        train.source = InputValidator.getValidString("Enter source: ");
        train.destination = InputValidator.getValidString("Enter destination: ");
        train.departureTime = InputValidator.getValidString("Enter departure time (yyyy-MM-dd HH:mm:ss): ");
        train.arrivalTime = InputValidator.getValidString("Enter arrival time (yyyy-MM-dd HH:mm:ss): ");

        
        train.addTrain();
    }
    
    static void addCoaches() {
        int trainId = selectTrain();
        if (trainId == -1) return;
        
        System.out.println("\n--- Add Coaches ---");
        while (true) {
            Coach coach = new Coach();
            coach.trainId = trainId;
            System.out.print("Enter coach class (Sleeper/AC/General): ");
            coach.classType = InputValidator.getValidString("Enter class type: ");
            coach.totalSeats = getValidInt("Enter total seats: ");
            
            coach.addCoach();
            
            String addMore = getValidString("Add another coach? (y/n): ");
            if (!addMore.toLowerCase().startsWith("y")) break;
        }
    }

    static void addPricing() {
        int trainId = selectTrain();
        if (trainId == -1) return;
        
        System.out.println("\n~~~ Add Pricing ~~~");
        while (true) {
            Pricing price = new Pricing();
            price.trainId = trainId;
            price.classType = InputValidator.getValidString("Enter class type: ");
            price.baseFare = InputValidator.getValidDouble("Enter base fare: ");
            
            price.addPricing();
            
            String addMore = getValidString("Add pricing for another class? (y/n): ");
            if (!addMore.toLowerCase().startsWith("y")) break;
        }
    }
    
    
    static void allocateQuota() {
        int trainId = selectTrain();
        if (trainId == -1) return;
        
        Quota quota = new Quota();
        System.out.println("\n--- Allocate Quota ---");
        quota.trainId = trainId;
        quota.generalSeats = getValidInt("Enter general seats: ");
        quota.tatkalSeats = getValidInt("Enter tatkal seats: ");
        quota.ladiesSeats = getValidInt("Enter ladies seats: ");
        quota.seniorCitizenSeats = getValidInt("Enter senior citizen seats: ");
        
        quota.allocateQuota();
    }
    
    static void updateLiveStatus() {
        int trainId = selectTrain();
        if (trainId == -1) return;
        
        LiveStatus status = new LiveStatus();
        System.out.println("\n--- Update Live Status ---");
        status.trainId = trainId;
        System.out.print("Enter delay info: ");
        status.delayInfo = InputValidator.getValidString("Enter delay info: ");
        status.platformNo = getValidInt("Enter platform number: ");
        status.cancellationFlag = getValidBoolean("Is train cancelled? (true/false): ");
        
        status.updateLiveStatus();
    }
    
    static void viewTrains() {
        System.out.println("\n~~~ All Trains ~~~");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Train");
             ResultSet rs = ps.executeQuery()) {
            
            System.out.printf("%-5s %-10s %-20s %-15s %-15s %-20s %-20s%n", 
                            "ID", "Number", "Name", "Source", "Destination", "Departure", "Arrival");
            System.out.println("-".repeat(105));
            
            while (rs.next()) {
                System.out.printf("%-5d %-10s %-20s %-15s %-15s %-20s %-20s%n",
                    rs.getInt("train_id"), rs.getString("train_no"), rs.getString("name"),
                    rs.getString("source"), rs.getString("destination"),
                    rs.getTimestamp("departure_time"), rs.getTimestamp("arrival_time"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing trains: " + e.getMessage());
        }
    }
    
    static void viewTrainDetails() {
        int trainId = selectTrain();
        if (trainId == -1) return;
        
        System.out.println("\n~~~ Train Details ~~~");
        // Show coaches
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Coach WHERE train_id = ?")) {
            ps.setInt(1, trainId);
            ResultSet rs = ps.executeQuery();
            
            System.out.println("Coaches:");
            while (rs.next()) {
                System.out.printf("Coach ID: %d, Class: %s, Seats: %d%n",
                    rs.getInt("coach_id"), rs.getString("class_type"), rs.getInt("total_seats"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing coaches: " + e.getMessage());
        }
        
        // Show quota
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Quota WHERE train_id = ?")) {
            ps.setInt(1, trainId);
            ResultSet rs = ps.executeQuery();
            
            System.out.println("Quota:");
            if (rs.next()) {
                System.out.printf("General: %d, Tatkal: %d, Ladies: %d, Senior: %d%n",
                    rs.getInt("general_seats"), rs.getInt("tatkal_seats"),
                    rs.getInt("ladies_seats"), rs.getInt("senior_citizen_seats"));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing quota: " + e.getMessage());
        }
    }
    
    static int selectTrain() {
        viewTrains();
        int trainId = getValidInt("Enter Train ID: ");
        
        // Verify train exists
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Train WHERE train_id = ?")) {
            ps.setInt(1, trainId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return trainId;
            } else {
                System.out.println("Train ID not found!");
                return -1;
            }
        } catch (SQLException e) {
            System.out.println("Error checking train: " + e.getMessage());
            return -1;
        }
    }
    
    static int getValidInt(String p) {
        while (true) {
            System.out.print(p);
            try {
                return Integer.parseInt(InputValidator.getValidString("").trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number! Please try again.");
            }
        }
    }
    
    static boolean getValidBoolean(String p) {
        while (true) {
            System.out.print(p);
            String input = InputValidator.getValidString("").trim().toLowerCase();
            if (input.equals("true") || input.equals("t") || input.equals("yes") || input.equals("y")) {
                return true;
            } else if (input.equals("false") || input.equals("f") || input.equals("no") || input.equals("n")) {
                return false;
            } else {
                System.out.println("Please enter true/false or y/n");
            }
        }
    }
    
    static String getValidString(String p) {
        System.out.print(p);
        return InputValidator.getValidString("");
    }
}