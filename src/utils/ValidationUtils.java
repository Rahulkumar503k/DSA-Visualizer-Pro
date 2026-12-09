package utils;

import java.util.regex.Pattern;

/**
 * Utility for verifying form input entries (Email, Mobile, Passwords, etc.).
 */
public class ValidationUtils {

    // RFC 5322 Compliant Email regex
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Numeric check supporting international prefix "+" and length constraints between 7 and 15 digits
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "^\\+?[0-9]{7,15}$"
    );

    // Private constructor to prevent instantiation
    private ValidationUtils() {}

    /**
     * Verifies that the string is a valid email address.
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Verifies that the mobile number meets standard patterns.
     */
    public static boolean isValidMobile(String mobile) {
        return mobile != null && MOBILE_PATTERN.matcher(mobile.trim()).matches();
    }

    /**
     * Checks password complexity constraints:
     * - Minimum 8 characters
     * - At least 1 uppercase letter
     * - At least 1 lowercase letter
     * - At least 1 digit
     * - At least 1 special character
     */
    public static boolean isValidPasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                // Treats spaces, punctuation and symbol characters as special characters
                hasSpecial = true;
            }
        }

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * Verifies that the text is not null or whitespace-only.
     */
    public static boolean isNonEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
}
