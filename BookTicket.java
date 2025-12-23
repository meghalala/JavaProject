package com.railway;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BookTicket {
    public static Scanner k = new Scanner(System.in);

    public static void book(int passengerId) {
        try {
            System.out.println("<================= Book Ticket =================>");
            
            int trainNum;
            while (true) {
                try {
                    System.out.print("Enter Train Number (5 digits): ");
                    trainNum = k.nextInt();
                    
                    // Validate 5-digit train number
                    if (trainNum < 10000 || trainNum > 99999) {
                        System.out.println(" Train number must be exactly 5 digits (e.g., 12345).");
                        continue;
                    }
                    
                    // Check if train exists in database
                    try (Connection checkCon = DBConnection.getConnection()) {
                        String checkTrainSql = "SELECT COUNT(*) FROM train WHERE train_no = ?";
                        PreparedStatement checkPs = checkCon.prepareStatement(checkTrainSql);
                        checkPs.setInt(1, trainNum);
                        ResultSet checkRs = checkPs.executeQuery();
                        
                        if (checkRs.next() && checkRs.getInt(1) > 0) {
                            break; // Valid train found, exit loop
                        } else {
                            System.out.println(" Train number not found in our database!");
                            System.out.println(" Please enter a valid 5-digit train number from our train schedule.");
                            continue;
                        }
                    } catch (Exception e) {
                        System.out.println(" Unable to verify train number. Please try again.");
                        continue;
                    }
                } catch (java.util.InputMismatchException e) {
                    System.out.println(" Please enter a valid 5-digit train number (numbers only).");
                    k.nextLine();
                }
            }

            String travelDate;
            while (true) {
                try {
                    System.out.print("Enter Travel Date (yyyy-MM-dd): ");
                    travelDate = k.next();
                    
                    // Validate date format
                    if (!isValidDateFormat(travelDate)) {
                        System.out.println(" Invalid date format! Please use yyyy-MM-dd format (e.g., 2024-01-15).");
                        continue;
                    }
                    
                    // Check if date exists in train schedule
                    if (!isDateAvailableForTrain(trainNum, travelDate)) {
                        System.out.println(" No trains available on this date. Please check train schedule and try a different date.");
                        continue;
                    }
                    
                    break; // Valid date, exit loop
                } catch (Exception e) {
                    System.out.println(" Unable to read travel date. Please try again.");
                }
            }

            System.out.println("Select Class Type:");
            System.out.println("1. AC");
            System.out.println("2. Sleeper");
            System.out.println("3. General");
            System.out.println("0. Back to Dashboard");
            
            int type;
            String classType = null;
            while (classType == null) {
                try {
                    System.out.print("Choice: ");
                    type = k.nextInt();
                    
                    classType = switch (type) {
                        case 1 -> "AC";
                        case 2 -> "Sleeper";
                        case 3 -> "General";
                        case 0 -> {
                            System.out.println("Returning to dashboard...");
                            yield "CANCEL";
                        }
                        default -> {
                            System.out.println("Please enter a valid choice (0-3).");
                            yield null;
                        }
                    };
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Please enter a valid choice (0-3).");
                    k.nextLine();
                }
            }
            
            if ("CANCEL".equals(classType)) return;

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
                    System.out.println("Fare for " + classType + ": Rs" + fare);
                } else {
                    System.out.println("No fare info found for this train/class.");
                    return;
                }
                int paymentChoice = -1;
                while (paymentChoice == -1) {
                    System.out.println(" Select Payment Option :");
                    System.out.println(" 1. Wallet");
                    System.out.println(" 2. Paytm");
                    System.out.println(" 0. Cancel Booking");
                    
                    try {
                        System.out.print(" Choice  : ");
                        int choice = k.nextInt();
                        
                        if (choice == 0) {
                            System.out.println(" Booking cancelled.");
                            return;
                        } else if (choice == 1 || choice == 2) {
                            paymentChoice = choice;
                        } else {
                            System.out.println(" Please enter a valid number (0, 1, or 2).");
                        }
                    } catch (java.util.InputMismatchException e) {
                        System.out.println(" Please enter a valid number (0, 1, or 2).");
                        k.nextLine();
                    }
                }

                // Confirm booking
                String confirm;
                try {
                    System.out.print("Confirm booking? (Yes/No): ");
                    confirm = k.next();
                    if (!confirm.equalsIgnoreCase("Yes")) {
                        System.out.println(" Booking cancelled.");
                        return;
                    }
                } catch (Exception e) {
                    System.out.println(" Unable to confirm booking. Please try again.");
                    return;
                }

                String concessionType = null;
                while (concessionType == null) {
                    System.out.println("Select Concession Type:");
                    System.out.println("1. None");
                    System.out.println("2. Senior Citizen");
                    System.out.println("3. Army");
                    System.out.println("4. DifferentlyAbled");
                    System.out.println("0. Cancel Booking");
                    
                    try {
                        System.out.print("Choice: ");
                        int c = k.nextInt();
                        
                        concessionType = switch (c) {
                            case 1 -> "None";
                            case 2 -> "Senior";
                            case 3 -> "Army";
                            case 4 -> "DifferentlyAbled";
                            case 0 -> {
                                System.out.println("Booking cancelled.");
                                yield "CANCEL";
                            }
                            default -> {
                                System.out.println("Please enter a valid choice (0-4).");
                                yield null;
                            }
                        };
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Please enter a valid choice (0-4).");
                        k.nextLine();
                    }
                }
                
                if ("CANCEL".equals(concessionType)) return;

                try {
                    System.out.println(" Processing booking...");
                    BookTicketDB.TicketBooking(trainNum, travelDate, concessionType, classType, passengerId ,paymentChoice);
                } catch (Exception e) {
                    System.out.println(" Booking failed. Please try again later.");
                }
            }

        } catch (Exception e) {
            System.out.println(" Booking service is currently unavailable. Please try again later.");
        }
    }
    
    // Date format validation method
    private static boolean isValidDateFormat(String date) {
        try {
            // Check basic format: yyyy-MM-dd
            if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return false;
            }
            
            String[] parts = date.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);
            
            // Basic validation
            if (year < 2024 || year > 2025) return false;
            if (month < 1 || month > 12) return false;
            if (day < 1 || day > 31) return false;
            
            // Check for valid days in month
            if (month == 2) { // February
                if (day > 29) return false;
            } else if (month == 4 || month == 6 || month == 9 || month == 11) { // 30-day months
                if (day > 30) return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Check if date is available for the train
    private static boolean isDateAvailableForTrain(int trainNum, String date) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT COUNT(*) FROM Train WHERE train_no = ? AND DATE(departure_time) = ? AND status = 'Running'";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, trainNum);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.out.println(" Unable to verify date availability. Please try again.");
        }
        return false;
    }
}
