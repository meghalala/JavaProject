package test.railways;

import java.util.Scanner;

 class Menu {

    public static Scanner k = new Scanner(System.in);

    //  LOGIN / SIGNUP MENU 
    public static void login(int a) {
        switch (a) {
            case 1:
                // Passenger login/signup
                while (true) {
                    System.out.println("Choose way :");
                    System.out.println(" 1. New user(Signup)");
                    System.out.println(" 2. Existing user(Login)");
                    System.out.print(" Enter Choice :- ");
                    int p = k.nextInt();
                    k.nextLine(); 

                    if (p == 1) {
                        //  SIGNUP 
                        System.out.println();
                        System.out.println("Enter Valid Details");

                        // Full Name
                        String name;
                        while (true) {
                            System.out.print(" Full Name       :-  ");
                            name = k.nextLine();
                            if (Validation.isValidName(name)) break;
                            System.out.println("Invalid Name. Enter full name (first and last).");
                        }

                        // Age
                        int age;
                        while (true) {
                            System.out.print(" Age             :-  ");
                            age = k.nextInt();
                            k.nextLine();
                            if (Validation.isValidAge(age)) break;
                            System.out.println("Invalid Age. Enter between 1 and 120.");
                        }

                        // Gender
                        String gender;
                        while (true) {
                            System.out.print(" Gender (M/F/O)  :-  ");
                            gender = k.nextLine();
                            if (Validation.isValidGender(gender)) break;
                            System.out.println("Invalid Gender. Enter M / F / O.");
                        }

                        // ID Proof
                        String Id;
                        while (true) {
                            System.out.print(" IdProof         :-  ");
                            Id = k.nextLine();
                            if (Validation.isValidIdProof(Id)) break;
                            System.out.println("Invalid ID Proof. Minimum 5 characters.");
                        }

                        // Phone
                        String number;
                        while (true) {
                            System.out.print(" Phone no.       :-  ");
                            number = k.nextLine();
                            if (Validation.isValidPhone(number)) break;
                            System.out.println("Invalid Phone. Enter 10 digit number.");
                        }

                        // Email
                        String email;
                        while (true) {
                            System.out.print(" EmailId         :-  ");
                            email = k.nextLine();
                            if (Validation.isValidEmail(email)) break;
                            System.out.println("Invalid Email. Try again.");
                        }

                        // Username
                        System.out.println("Create Username And Password ");
                        String username;
                        while (true) {
                            System.out.print(" Username        :-  ");
                            username = k.nextLine();
                            if (Validation.isValidUsername(username)) break;
                            System.out.println("Invalid Username. Minimum 4 characters.");
                        }

                        // Password
                        String password;
                        while (true) {
                            System.out.print(" Password        :-  ");
                            password = k.nextLine();
                            if (Validation.isValidPassword(password)) break;
                            System.out.println("Invalid Password. Must contain at least 6 characters (letters + numbers).");
                        }

                        // Call PassengerDB.signup
                        boolean success = PassengerDB.signup(name, age, gender, Id, number, email, username, password);
                        if (success) {
                            System.out.println("Signup Successful!");
                            int userId = PassengerDB.login(username, password);
                            Passenger.optionPassenger(userId);
                            break; // exit signup loop
                        } else {
                            System.out.println("Signup Failed! Try again.");
                        }

                    } else if (p == 2) {
                        // -------------------- LOGIN --------------------
                        System.out.println("Enter Username And Password To Login");

                        int userId = -1;
                        while (userId == -1) {
                            System.out.print(" Username :- ");
                            String user = k.next();
                            System.out.print(" Password :- ");
                            String password = k.next();
                            userId = PassengerDB.login(user, password);

                            if (userId != -1) {
                                System.out.println("Login Successful! Your User ID: " + userId);
                                Passenger.optionPassenger(userId);
                            } else {
                                System.out.println("Invalid username/password. Please try again.");
                            }
                        }
                        break; // exit login loop

                    } else {
                        System.out.println("Enter valid option (1 or 2).");
                    }
                }
                break;

           case 2:
    // Ticket Collector login
    int tcId = -1;
    while (tcId == -1) {
        System.out.println("Enter Username and Password To Login (Ticket Collector)");
        System.out.print(" Username :- ");
        String username = k.next();
        System.out.print(" Password :- ");
        String password = k.next();

        tcId = PassengerDB.loginTc(username, password);

        if (tcId != -1) {
            System.out.println("Login Successful! Your TC ID: " + tcId);

            // Get Ticket Collector Name from DB
            String tcName = PassengerDB.getTCNameById(tcId);
            TicketCollector tc = new TicketCollector(tcName);

            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.print("\nEnter Passenger PNR to manage: ");
                String pnr = sc.nextLine();

                
                PassengerData pData = PassengerDB.getPassengerDataByPNR(pnr.trim());
                if (pData == null) {
                    System.out.println("No passenger found with PNR: " + pnr);
                    continue;
                }

                int choice;
                do {
                    System.out.println("\n--- Ticket Collector Menu ---");
                    System.out.println("1. Check Ticket");
                    System.out.println("2. Apply Fine");
                    System.out.println("3. Upgrade Passenger");
                    System.out.println("4. Report Misuse");
                    System.out.println("5. Show Passenger Details");
                    System.out.println("6. Exit to PNR Selection");
                    System.out.print("Enter choice: ");
                    choice = sc.nextInt();
                    sc.nextLine();

                    switch (choice) {
                        case 1 -> tc.checkTicket(pData);
                        case 2 -> tc.applyFine(pData);
                        case 3 -> tc.upgradePassenger(pData);
                        case 4 -> {
                            System.out.print("Enter misuse reason: ");
                            String reason = sc.nextLine();
                            tc.reportMisuse(pData, reason);
                        }
                        case 5 -> tc.showPassengerDetails(pData);
                        case 6 -> System.out.println("Returning to PNR selection...");
                        default -> System.out.println("Invalid choice. Try again.");
                    }
                } while (choice != 6);

                System.out.print("\nDo you want to manage another PNR? (Y/N): ");
                String ans = sc.nextLine();
                if (!ans.equalsIgnoreCase("Y")) break;
            }

        } else {
            System.out.println("Invalid username/password. Please try again.");
        }
    }
    break;

            case 3:
                // Railway Staff login
                loginWithRetry("Railway Staff", a);
                RailwaySystem.RailwayStaffRole();
                break;

            case 4:
                // Admin login
                loginWithRetry("Admin", a);
                int adminUserId = 5;
                AdminDashboard.startAdmin(adminUserId);
                break;

            default:
                System.out.println("Enter Valid option.");
                break;
        }
    }

    // Helper for TicketCollector, RailwayStaff, Admin login retry
    private static void loginWithRetry(String role, int roleCode) {
        int userId = -1;
        while (userId == -1) {
            System.out.println("Enter Username and Password To Login (" + role + ")");
            System.out.print(" Username :- ");
            String username = k.next();
            System.out.print(" Password :- ");
            String password = k.next();

            switch (roleCode) {
                case 2 -> userId = PassengerDB.loginTc(username, password);
                case 3 -> userId = PassengerDB.loginRail(username, password);
                case 4 -> userId = PassengerDB.loginAdmin(username, password);
            }

            if (userId != -1) {
                System.out.println("Login Successful! Your User ID: " + userId);
            } else {
                System.out.println("Invalid username/password. Please try again.");
            }
        }
    }

    // -------------------- MAIN METHOD --------------------
    public static void main(String[] args) {
        System.out.println();
        System.out.println("<================================ Welcome To Indian Railway System ================================>");
        System.out.println();

        System.out.println("Select Roles To Login/Signup");
        System.out.println(" 1. Passenger");
        System.out.println(" 2. Ticket Collector");
        System.out.println(" 3. Railway Staff");
        System.out.println(" 4. Admin");
        System.out.println();

        System.out.print("Choose Role :-  ");
        int c = k.nextInt();
        k.nextLine(); // clear buffer

        // call login menu
        login(c);
    }
}
