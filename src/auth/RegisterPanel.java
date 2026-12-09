package auth;

import java.awt.*;
import javax.swing.*;
import ui.components.RoundedButton;
import ui.components.RoundedTextField;
import ui.components.RoundedPasswordField;
import ui.components.ModernCard;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import service.AuthenticationService;
import entity.User;
import utils.ValidationUtils;

/**
 * Registration form panel for Student Accounts.
 * Styled inside a shadowed ModernCard and linked to parent CardLayout transitions.
 */
public class RegisterPanel extends JPanel {

    private final Runnable backToLoginAction;
    private final ModernCard card;
    private final JLabel heading;
    private final JLabel subHeading;

    public RegisterPanel(Runnable backToLoginAction) {
        this.backToLoginAction = backToLoginAction;
        
        setLayout(new GridBagLayout());

        // Center card wrapper
        card = new ModernCard(Theme.RADIUS_LG, 10, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        card.setPreferredSize(new Dimension(380, 580)); // Slightly taller to accommodate more fields

        heading = new JLabel("Student Registration");
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        subHeading = new JLabel("Create an account to start visual learning");
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields Configuration
        JLabel nameLabel = new JLabel("Full Name");
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField name = new RoundedTextField("Jane Doe");
        name.setMaximumSize(new Dimension(340, 36));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField email = new RoundedTextField("jane.doe@example.com");
        email.setMaximumSize(new Dimension(340, 36));
        email.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel mobileLabel = new JLabel("Mobile Number");
        mobileLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField mobile = new RoundedTextField("+1 234 567 8900");
        mobile.setMaximumSize(new Dimension(340, 36));
        mobile.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel collegeLabel = new JLabel("College / University");
        collegeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField college = new RoundedTextField("Harvard University");
        college.setMaximumSize(new Dimension(340, 36));
        college.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField password = new RoundedPasswordField("••••••••");
        password.setMaximumSize(new Dimension(340, 36));
        password.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel confirmLabel = new JLabel("Confirm Password");
        confirmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField confirmPassword = new RoundedPasswordField("••••••••");
        confirmPassword.setMaximumSize(new Dimension(340, 36));
        confirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons
        RoundedButton registerBtn = new RoundedButton("Register", RoundedButton.Style.PRIMARY);
        registerBtn.setMaximumSize(new Dimension(340, 40));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> {
            String fullNameText = name.getText().trim();
            String emailText = email.getText().trim();
            String mobileText = mobile.getText().trim();
            String collegeText = college.getText().trim();
            String pwdText = new String(password.getPassword());
            String confirmPwdText = new String(confirmPassword.getPassword());

            // Validate inputs locally
            if (fullNameText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Full Name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (emailText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email Address is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidEmail(emailText)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (mobileText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mobile Number is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidMobile(mobileText)) {
                JOptionPane.showMessageDialog(this, "Invalid mobile number. Must contain 7-15 digits.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (collegeText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "College / University is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pwdText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidPasswordStrength(pwdText)) {
                JOptionPane.showMessageDialog(this, "Password must be at least 8 characters and contain uppercase, lowercase, digits, and symbols.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!pwdText.equals(confirmPwdText)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create User payload
            User newUser = new User();
            newUser.setFullName(fullNameText);
            newUser.setEmail(emailText);
            newUser.setMobile(mobileText);
            newUser.setCollege(collegeText);

            // Register
            AuthenticationService authService = new AuthenticationService();
            String result = authService.registerUser(newUser, pwdText);

            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                backToLoginAction.run();
            } else {
                JOptionPane.showMessageDialog(this, result, "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton cancelBtn = new RoundedButton("Back to Login", RoundedButton.Style.SECONDARY);
        cancelBtn.setMaximumSize(new Dimension(340, 40));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> backToLoginAction.run());

        // Assembly
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(subHeading);
        card.add(Box.createVerticalStrut(16));

        // Create scrollable container for inputs inside the card to prevent overflow on smaller screens
        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);

        formContent.add(nameLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(name);
        formContent.add(Box.createVerticalStrut(10));

        formContent.add(emailLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(email);
        formContent.add(Box.createVerticalStrut(10));

        formContent.add(mobileLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(mobile);
        formContent.add(Box.createVerticalStrut(10));

        formContent.add(collegeLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(college);
        formContent.add(Box.createVerticalStrut(10));

        formContent.add(passLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(password);
        formContent.add(Box.createVerticalStrut(10));

        formContent.add(confirmLabel);
        formContent.add(Box.createVerticalStrut(3));
        formContent.add(confirmPassword);

        // Put form fields inside a scrollable container inside the card if needed, but since card has height 580 it fits standardly
        card.add(formContent);
        card.add(Box.createVerticalStrut(20));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(cancelBtn);

        add(card);

        // Synchronize themes
        ThemeManager.addThemeChangeListener(theme -> {
            setBackground(theme.background);
            wrapperRepaint(theme);
        });
    }

    private void wrapperRepaint(Theme theme) {
        heading.setFont(theme.titleFont.deriveFont(22f));
        heading.setForeground(theme.textPrimary);
        subHeading.setFont(theme.bodyFont.deriveFont(12f));
        subHeading.setForeground(theme.textSecondary);

        for (Component c : card.getComponents()) {
            if (c instanceof JPanel) {
                for (Component field : ((JPanel) c).getComponents()) {
                    if (field instanceof JLabel) {
                        field.setFont(theme.headerFont.deriveFont(11f));
                        field.setForeground(theme.textSecondary);
                    }
                }
            }
        }
        repaint();
    }
}
