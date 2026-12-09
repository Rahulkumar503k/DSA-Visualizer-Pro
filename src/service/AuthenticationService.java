package service;

import dao.UserDAO;
import entity.User;
import utils.PasswordHasher;
import utils.ValidationUtils;

/**
 * Service class handling authentication logic:
 * Handles registration validations, password hashing, credential checks, and password recovery.
 */
public class AuthenticationService {

    private static User loggedInUser = null;

    public static void setLoggedInUser(User user) {
        loggedInUser = user;
    }

    public static User getLoggedInUser() {
        return loggedInUser;
    }

    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new Student user after performing field validation and secure hashing.
     *
     * @param user        The User entity carrying information details.
     * @param rawPassword The plain text password entered by the user.
     * @return "SUCCESS" if successful, otherwise a descriptive error message.
     */
    public String registerUser(User user, String rawPassword) {
        // 1. Sanity validations
        if (user == null) {
            return "Registration payload cannot be empty.";
        }
        if (!ValidationUtils.isNonEmpty(user.getFullName())) {
            return "Full Name is required.";
        }
        if (!ValidationUtils.isNonEmpty(user.getCollege())) {
            return "College / University is required.";
        }
        if (!ValidationUtils.isValidEmail(user.getEmail())) {
            return "Invalid email format.";
        }
        if (!ValidationUtils.isValidMobile(user.getMobile())) {
            return "Invalid mobile number. Must contain 7-15 digits.";
        }
        if (!ValidationUtils.isValidPasswordStrength(rawPassword)) {
            return "Password must be at least 8 characters and contain uppercase, lowercase, digits, and symbols.";
        }

        // 2. Duplicate email check
        User existingUser = userDAO.findByEmail(user.getEmail());
        if (existingUser != null) {
            return "Email is already registered.";
        }

        // 3. Hash password and save record
        String passwordHash = PasswordHasher.hashPassword(rawPassword);
        user.setPasswordHash(passwordHash);

        try {
            boolean isSaved = userDAO.save(user);
            if (isSaved) {
                return "SUCCESS";
            } else {
                return "Failed to save user profile due to a database error.";
            }
        } catch (java.sql.SQLException e) {
            return "Database Error: " + e.getMessage();
        }
    }

    /**
     * Authenticates student credentials.
     *
     * @param email       Login email address.
     * @param rawPassword Input raw password.
     * @return The authenticated User entity, or null if validation/authentication fails.
     */
    public User authenticate(String email, String rawPassword) {
        if (!ValidationUtils.isNonEmpty(email) || !ValidationUtils.isNonEmpty(rawPassword)) {
            return null;
        }

        User user = userDAO.findByEmail(email);
        if (user == null) {
            return null;
        }

        boolean isValid = PasswordHasher.checkPassword(rawPassword, user.getPasswordHash());
        if (isValid) {
            return user;
        }
        return null;
    }

    /**
     * Resets a user's password.
     * Validates that the OTP code is a valid 6-digit pin and updates credentials.
     *
     * @param email       The target user's email.
     * @param rawOtp      Simulated OTP code (must be 6 numeric digits).
     * @param newPassword The new raw password string.
     * @return "SUCCESS" if password was updated, otherwise a descriptive error message.
     */
    public String resetPassword(String email, String rawOtp, String newPassword) {
        if (!ValidationUtils.isValidEmail(email)) {
            return "Invalid email format.";
        }
        if (rawOtp == null || !rawOtp.matches("^[0-9]{6}$")) {
            return "Invalid OTP code. Must be 6 numeric digits.";
        }
        if (!ValidationUtils.isValidPasswordStrength(newPassword)) {
            return "Password must be at least 8 characters and contain uppercase, lowercase, digits, and symbols.";
        }

        // Check if user exists
        User user = userDAO.findByEmail(email);
        if (user == null) {
            return "No account exists with this email address.";
        }

        // Hash and update
        String newPasswordHash = PasswordHasher.hashPassword(newPassword);
        boolean isUpdated = userDAO.updatePassword(email, newPasswordHash);
        if (isUpdated) {
            return "SUCCESS";
        } else {
            return "Failed to update password due to a database error.";
        }
    }
}
