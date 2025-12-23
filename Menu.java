package com.railway;

import java.util.Scanner;

public class Menu {

    public static Scanner k = new Scanner(System.in);
    private static boolean returnToMainMenu = false;

    public static void login(int a) {
        switch (a) {
            case 1:
                while (true) {
                    System.out.println("Choose way :");
                    System.out.println(" 1. New user(Signup)");
                    System.out.println(" 2. Existing user(Login)");
                    System.out.println(" 0. Back to Main Menu"); 
                    System.out.print(" Enter Choice :- ");
                    int p;
                    try {
                        p = k.nextInt();
                        k.nextLine();
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Please enter a valid number (0, 1, or 2).");
                        k.nextLine();
                        continue;
                    }

                    if (p == 0) {
                        System.out.println("Returning to main menu...");
                        return;
                    } 

                    if (p == 1) {
                        System.out.println();
                        System.out.println("Enter Valid Details (Enter '0' to go back)");

                        String name;
                        while (true) {
                            System.out.print(" Full Name                           :-  ");
                            name = k.nextLine();
                            if (name.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidName(name)) break;
                            System.out.println("Invalid Name. Enter full name (first and last).");
                        }

                        int age;
                        while (true) {
                            System.out.print(" Age                                 :-  ");
                            String ageInput = k.nextLine();
                            if (ageInput.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            try {
                                age = Integer.parseInt(ageInput);
                                if (Validation.isValidAge(age)) break;
                                System.out.println(" Invalid Age. Enter between 1 and 120.");
                            } catch (NumberFormatException e) {
                                System.out.println(" Please enter a valid number.");
                            }
                        }

                        String gender;
                        while (true) {
                            System.out.print(" Gender (M/F/O)                     :-  ");
                            gender = k.nextLine();
                            if (gender.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidGender(gender)) break;
                            System.out.println("Invalid Gender. Enter M / F / O.");
                        }

                        String Id;
                        while (true) {
                            System.out.print(" IdProof (aadhar+4digits)           :-  ");
                            Id = k.nextLine();
                            if (Id.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidIdProof(Id)) {
                                if (!PassengerDB.isIdProofExists(Id)) break;
                                System.out.println("ID Proof already exists! Please use different ID.");
                            } else {
                                System.out.println("Invalid ID. Enter format: aadhar1234 (aadhar + 4 digits).");
                            }
                        }

                        String number;
                        while (true) {
                            System.out.print(" Phone no.                          :-  ");
                            number = k.nextLine();
                            if (number.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidPhone(number)) {
                                if (!PassengerDB.isPhoneExists(number)) break;
                                System.out.println("Phone number already exists! Please use different number.");
                            } else {
                                System.out.println("Invalid Phone. Enter 10 digit number starting with 6-9.");
                            }
                        }

                        String email;
                        while (true) {
                            System.out.print(" EmailId                             :-  ");
                            email = k.nextLine();
                            if (email.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidEmail(email)) {
                                if (!PassengerDB.isEmailExists(email)) break;
                                System.out.println("Email already exists! Please use different email.");
                            } else {
                                System.out.println("Invalid Email format. Use format: example@domain.com");
                            }
                        }

                        System.out.println("Create Username And Password");
                        String username;
                        while (true) {
                            System.out.print(" Username                            :-  ");
                            username = k.nextLine();
                            if (username.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidUsername(username)) {
                                if (!PassengerDB.isUsernameExists(username)) break;
                                System.out.println("Username already exists! Please choose different username.");
                            } else {
                                System.out.println("Invalid Username. Enter firstname lastname format (e.g., john smith).");
                            }
                        }

                        String password;
                        while (true) {
                            System.out.print(" Password                            :-  ");
                            password = k.nextLine();
                            if (password.equals("0")) {
                                System.out.println("Returning to login menu...");
                                return;
                            }
                            if (Validation.isValidPassword(password)) break;
                            System.out.println("Invalid Password. Must contain at least 6 characters (letters + numbers).");
                        }

                        try {
                            boolean success = PassengerDB.signup(name, age, gender, Id, number, email, username, password);
                            if (success) {
                                System.out.println(" Signup Successful!");
                                try {
                                    int userId = PassengerDB.login(username, password);
                                    Passenger.optionPassenger(userId);
                                } catch (Exception e) {
                                    System.out.println(" Unable to login after signup. Please try logging in manually.");
                                }
                                break;
                            } else {
                                System.out.println(" Signup Failed! Please try again.");
                            }
                        } catch (Exception e) {
                            System.out.println(" Registration service unavailable. Please try again later.");
                        }

                    } else if (p == 2) {
                        System.out.println("Enter Username And Password To Login (Enter '0' to return)");

                        int userId = -1;
                        while (userId == -1) {
                            System.out.print(" Username :- ");
                            String user = k.nextLine();
                            if (user.equals("0")) {
                                System.out.println("Returning to main menu...");
                                return;
                            }
                            System.out.print(" Password :- ");
                            String password = k.nextLine();
                            if (password.equals("0")) {
                                System.out.println("Returning to main menu...");
                                return;
                            }
                            try {
                                userId = PassengerDB.login(user, password);

                                if (userId != -1) {
                                    System.out.println(" Login Successful! Your User ID: " + userId);
                                    try {
                                        Passenger.optionPassenger(userId);
                                    } catch (Exception e) {
                                        System.out.println(" Dashboard service unavailable. Please try again later.");
                                    }
                                } else {
                                    System.out.println(" Invalid username/password. Please try again.");
                                }
                            } catch (Exception e) {
                                System.out.println(" Login service unavailable. Please try again later.");
                            }
                        }
                        break;

                    } else {
                        System.out.println( "Enter valid option (1 or 2).");
                    }
                }
                break;

            case 2:
                tcMainMenu();
                break;

            case 3:
                loginWithRetry("Railway Staff", a);
                RailwaySystem.RailwayStaffRole();
                break;

            case 4:
                loginWithRetry("Admin", a);
                int adminUserId = 5;
                AdminDashboard.startAdmin(adminUserId);
                break;

            default:
                System.out.println("Enter Valid option.");
                break;
        }
    }

    private static void loginWithRetry(String role, int roleCode) {
        try {
            int userId = -1;
            while (userId == -1) {
                System.out.println("Enter Username and Password To Login (" + role + ") - Enter '0' to return");

                String username;
                while (true) {
                    System.out.print(" Username :- ");
                    username = k.nextLine();
                    if (username.equals("0")) {
                        System.out.println(" Returning to main menu...");
                        return;
                    }
                    if (username.trim().isEmpty()) {
                        System.out.println(" Username cannot be empty. Please enter a valid username.");
                        continue;
                    }
                    break;
                }

                String password;
                while (true) {
                    System.out.print(" Password :- ");
                    password = k.nextLine();
                    if (password.equals("0")) {
                        System.out.println(" Returning to main menu...");
                        return;
                    }
                    if (password.trim().isEmpty()) {
                        System.out.println(" Password cannot be empty. Please enter a valid password.");
                        continue;
                    }
                    break;
                }

                try {
                    switch (roleCode) {
                        case 2 -> userId = PassengerDB.loginTc(username, password);
                        case 3 -> userId = PassengerDB.loginRail(username, password);
                        case 4 -> userId = PassengerDB.loginAdmin(username, password);
                    }

                    if (userId != -1) {
                        System.out.println(" Login Successful! Your User ID: " + userId);
                    } else {
                        System.out.println(" Invalid username/password. Please try again.");
                    }
                } catch (Exception e) {
                    System.out.println(" Login service unavailable. Please try again later.");
                }
            }
        } catch (Exception e) {
            System.out.println(" " + role + " login service temporarily unavailable. Please try again later.");
        }
    }

    private static void tcMainMenu() {
        while (true) {
            try {
                if (returnToMainMenu) {
                    returnToMainMenu = false;
                    return;
                }
                System.out.println("\n<================ Ticket Collector Dashboard ================>");
                System.out.println(" 1. Login");
                System.out.println(" 0. Back to Main Menu");

                int choice;
                try {
                    System.out.print("Enter choice: ");
                    choice = k.nextInt();
                    k.nextLine();
                } catch (java.util.InputMismatchException e) {
                    System.out.println(" Please enter a valid number (0 or 1).");
                    k.nextLine();
                    continue;
                }

                switch (choice) {
                    case 1:
                        tcLogin();
                        if (returnToMainMenu) return;
                        break;
                    case 0:
                        System.out.println(" Returning to main menu...");
                        return;
                    default:
                        System.out.println(" Invalid choice! Please select 0 or 1.");
                }
            } catch (Exception e) {
                System.out.println(" TC dashboard temporarily unavailable. Please try again later.");
            }
        }
    }

    private static void tcLogin() {
        try {
            int tcId = -1;
            while (tcId == -1) {
                System.out.println("Enter Username and Password To Login (Ticket Collector) - Enter '0' to return");
                System.out.print(" Username :- ");
                String username = k.nextLine();
                if (username.equals("0")) {
                    System.out.println(" Returning to TC menu...");
                    return;
                }
                System.out.print(" Password :- ");
                String password = k.nextLine();
                if (password.equals("0")) {
                    System.out.println(" Returning to TC menu...");
                    return;
                }

                try {
                    tcId = PassengerDB.loginTc(username, password);

                    if (tcId != -1) {
                        System.out.println(" Login Successful! Your TC ID: " + tcId);

                        String tcName = PassengerDB.getTCNameById(tcId);
                        TicketCollector tc = new TicketCollector(tcName);

                        tcWorkingMenu(tc);

                        return;

                    } else {
                        System.out.println(" Invalid username/password. Please try again.");
                    }
                } catch (Exception e) {
                    System.out.println(" Login service unavailable. Please try again later.");
                }
            }
        } catch (Exception e) {
            System.out.println(" TC login service temporarily unavailable. Please try again later.");
        }
    }

    private static void tcWorkingMenu(TicketCollector tc) {
        while (true) {
            try {
                System.out.println("\n<================ TC Working Menu ================>");
                System.out.println(" 1. Check Ticket");
                System.out.println(" 2. Issue Fine");
                System.out.println(" 3. View My Profile");
                System.out.println(" 0. Logout");

                int choice;
                try {
                    System.out.print("Enter choice: ");
                    choice = k.nextInt();
                    k.nextLine();
                } catch (java.util.InputMismatchException e) {
                    System.out.println(" Please enter a valid number (0-3).");
                    k.nextLine();
                    continue;
                }

                switch (choice) {
                    case 1:
                        checkTicketMenu(tc);
                        break;
                    case 2:
                        issueFineMenu(tc);
                        break;
                    case 3:
                        viewTCProfile(tc);
                        break;
                    case 0:
                        System.out.println(" Logging out...");
                        return;
                    default:
                        System.out.println(" Invalid choice! Please select 0-3.");
                }
            } catch (Exception e) {
                System.out.println(" TC working menu temporarily unavailable. Please try again later.");
            }
        }
    }

    private static void checkTicketMenu(TicketCollector tc) {
        System.out.print("Enter PNR to check: ");
        String pnr = k.nextLine();
        PassengerData p = PassengerDB.getPassengerDataByPNR(pnr);
        if (p != null) {
            tc.checkTicket(p);
        } else {
            System.out.println("PNR not found!");
        }
    }

    private static void issueFineMenu(TicketCollector tc) {
        System.out.print("Enter PNR to issue fine: ");
        String pnr = k.nextLine();
        PassengerData p = PassengerDB.getPassengerDataByPNR(pnr);
        if (p != null) {
            tc.applyFine(p);
        } else {
            System.out.println("PNR not found!");
        }
    }

    private static void viewTCProfile(TicketCollector tc) {
        System.out.println("\n=== TC Profile ===");
        System.out.println("Name: " + tc.toString());
        System.out.println("Role: Ticket Collector");
    }

    public static void main(String[] args) {
        while (true) {
            try {
                System.out.println("\n<================ Railway Management System ================>");
                System.out.println(" 1. Passenger");
                System.out.println(" 2. Ticket Collector");
                System.out.println(" 3. Railway Staff");
                System.out.println(" 4. Admin");
                System.out.println(" 0. Exit");
                System.out.print(" Enter Choice :- ");

                int choice;
                try {
                    choice = k.nextInt();
                    k.nextLine();
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Please enter a valid number (0-4).");
                    k.nextLine();
                    continue;
                }

                if (choice == 0) {
                    System.out.println("Thank you for using Railway Management System!");
                    System.exit(0);
                }

                if (choice >= 1 && choice <= 4) {
                    login(choice);
                } else {
                    System.out.println("Invalid choice! Please select 0-4.");
                }
            } catch (Exception e) {
                System.out.println("System error occurred. Please try again.");
            }
        }
    }
}