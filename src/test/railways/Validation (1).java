package test.railways;

import java.util.regex.Pattern;

class Validation {

    // name should contain first name + last name
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("^[A-Za-z]+(\\s[A-Za-z]+)+$");
    }

    // age should be between 1 and 120
    public static boolean isValidAge(int age) {
        return age > 0 && age <= 120;
    }

    // gender should be M, F or O
    public static boolean isValidGender(String gender) {
        return gender != null &&
                (gender.equalsIgnoreCase("M") ||
                 gender.equalsIgnoreCase("F") ||
                 gender.equalsIgnoreCase("O"));
    }

    // phone number must be exactly 10 digits
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }

    // email basic pattern check
    public static boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email != null && Pattern.matches(regex, email);
    }

    // id proof should have at least 5 characters
    public static boolean isValidIdProof(String id) {
        return id != null && id.length() >= 5;
    }

    // username minimum 4 characters
    public static boolean isValidUsername(String username) {
        return username != null && username.length() >= 4;
    }

    // password should have minimum 6 characters with at least one letter and one number
    public static boolean isValidPassword(String password) {
        return password != null && password.matches("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");
    }
}
