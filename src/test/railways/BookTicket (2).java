package test.railways;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

 class BookTicket {
    public static Scanner k = new Scanner(System.in);

    public static void book(int passengerId) {
        try {
            System.out.println("<================= Book Ticket =================>");
            System.out.print("Enter Train Number: ");
            int trainNum = k.nextInt();

            System.out.print("Enter Travel Date (yyyy-MM-dd): ");
            String travelDate = k.next();

            System.out.println("Select Class Type:");
            System.out.println("1. AC");
            System.out.println("2. Sleeper");
            System.out.println("3. General");
            System.out.print("Choice: ");
            int type = k.nextInt();

            String classType = switch (type) {
                case 1 -> "AC";
                case 2 -> "Sleeper";
                case 3 -> "General";
                default -> {
                    System.out.println("Invalid Class Type.");
                    yield null;
                }
            };

            if (classType == null) return;

            // Fetch fare from coach table
            try (Connection con = DBConnection.getConnection()) {
                String fareQuery = "SELECT fare, train_id FROM coach WHERE train_id=(SELECT train_id FROM train WHERE train_no=?) AND class_type=?";
                PreparedStatement psFare = con.prepareStatement(fareQuery);
                psFare.setInt(1, trainNum);
                psFare.setString(2, classType);
                ResultSet rsFare = psFare.executeQuery();

                double fare;
                int trainId;
                if (rsFare.next()) {
                    fare = rsFare.getDouble("fare");
                    trainId = rsFare.getInt("train_id");
                    System.out.println("Fare for " + classType + ": ₹" + fare);
                } else {
                    System.out.println("No fare info found for this train/class.");
                    return;
                }

                // Confirm booking
                System.out.print("Confirm booking? (Yes/No): ");
                String confirm = k.next();
                if (!confirm.equalsIgnoreCase("Yes")) {
                    System.out.println("Booking cancelled.");
                    return;
                }

                System.out.println("Select Concession Type:");
                System.out.println("1. None");
                System.out.println("2. Senior Citizen");
                System.out.println("3. Army");
                System.out.println("4. DifferentlyAbled");
                System.out.print("Choice: ");
                int c = k.nextInt();

                String concessionType = switch (c) {
                    case 1 -> "None";
                    case 2 -> "Senior";
                    case 3 -> "Army";
                    case 4 -> "DifferentlyAbled";
                    default -> {
                        System.out.println("Invalid concession type.");
                        yield null;
                    }
                };

                if (concessionType == null) return;

                System.out.println("Processing booking...");
                BookTicketDB.TicketBooking(trainNum, travelDate, concessionType, classType, passengerId);
            }

        } catch (Exception e) {
            System.out.println("Error in booking: " + e.getMessage());
        }
    }
}
