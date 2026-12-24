package com.saad.libratech.util;

public final class ValidationUtils {
    private ValidationUtils() {
        // Private constructor to prevent instantiation
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        String regex = "^(0[5-7]\\d{8}|\\+212[5-7]\\d{8})$";
        return phone.matches(regex.strip());
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";

        return email.matches(regex.strip());
    }

}
