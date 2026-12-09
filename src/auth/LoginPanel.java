package auth;

import java.awt.*;
import javax.swing.*;
import java.util.prefs.Preferences;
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
 * Form panel representing the Student Login interface.
 * Exposes inputs for email/password, Show/Hide password toggles, Remember Me states,
 * and links to launch other authentication cards.
 */
public class LoginPanel extends JPanel {

    private final ModernCard card;
    private final JLabel heading;
    private final JLabel subHeading;

    public LoginPanel(Runnable toRegister, Runnable toForgot, Runnable toAdmin, Runnable launchDashboardAction) {
        setLayout(new GridBagLayout());

        // Center card wrapper
        card = new ModernCard(Theme.RADIUS_LG, 10, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        card.setPreferredSize(new Dimension(380, 500));

        heading = new JLabel("Student Login");
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        subHeading = new JLabel("Sign in to access your student visualizer dashboard");
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields Configuration
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField email = new RoundedTextField("student@college.edu");
        email.setMaximumSize(new Dimension(340, 42));
        email.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField password = new RoundedPasswordField("••••••••");
        password.setMaximumSize(new Dimension(340, 42));
        password.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Show/Hide Password & Remember Me options row
        JPanel optionsPanel = new JPanel(new BorderLayout());
        optionsPanel.setOpaque(false);
        optionsPanel.setMaximumSize(new Dimension(340, 24));
        optionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox rememberMe = new JCheckBox("Remember Me");
        rememberMe.setOpaque(false);

        // Load remembered email preferences
        Preferences prefs = Preferences.userNodeForPackage(LoginPanel.class);
        String rememberedEmail = prefs.get("remembered_email", "");
        boolean isRemembered = prefs.getBoolean("remember_me", false);
        if (isRemembered && !rememberedEmail.isEmpty()) {
            email.setText(rememberedEmail);
            rememberMe.setSelected(true);
        }
        
        JCheckBox showPassword = new JCheckBox("Show Password");
        showPassword.setOpaque(false);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                password.setEchoChar((char) 0);
            } else {
                password.setEchoChar('•');
            }
        });

        optionsPanel.add(rememberMe, BorderLayout.WEST);
        optionsPanel.add(showPassword, BorderLayout.EAST);

        // Action Buttons
        RoundedButton loginBtn = new RoundedButton("Sign In", RoundedButton.Style.PRIMARY);
        loginBtn.setMaximumSize(new Dimension(340, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> {
            String emailText = email.getText().trim();
            String pwdText = new String(password.getPassword());

            // Validate inputs
            if (emailText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email Address cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidEmail(emailText)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pwdText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Authenticate
            AuthenticationService authService = new AuthenticationService();
            User authenticatedUser = authService.authenticate(emailText, pwdText);

            if (authenticatedUser != null) {
                AuthenticationService.setLoggedInUser(authenticatedUser);
                // Save or clear Remember Me email
                if (rememberMe.isSelected()) {
                    prefs.put("remembered_email", emailText);
                    prefs.putBoolean("remember_me", true);
                } else {
                    prefs.remove("remembered_email");
                    prefs.putBoolean("remember_me", false);
                }

                // Show success message and navigate
                JOptionPane.showMessageDialog(this, "Welcome, " + authenticatedUser.getFullName() + "! Login successful.", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                launchDashboardAction.run();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton registerBtn = new RoundedButton("Create New Account", RoundedButton.Style.SECONDARY);
        registerBtn.setMaximumSize(new Dimension(340, 45));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> toRegister.run());

        // Footer Navigation Links
        JPanel footerLinks = new JPanel(new BorderLayout());
        footerLinks.setOpaque(false);
        footerLinks.setMaximumSize(new Dimension(340, 24));
        footerLinks.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel forgotLink = new JLabel("Forgot Password?");
        forgotLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                toForgot.run();
            }
        });

        JLabel adminLink = new JLabel("Admin Login");
        adminLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                toAdmin.run();
            }
        });

        footerLinks.add(forgotLink, BorderLayout.WEST);
        footerLinks.add(adminLink, BorderLayout.EAST);

        // Assembly
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(subHeading);
        card.add(Box.createVerticalStrut(25));

        card.add(emailLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(email);
        card.add(Box.createVerticalStrut(15));

        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(password);
        card.add(Box.createVerticalStrut(10));

        card.add(optionsPanel);
        card.add(Box.createVerticalStrut(25));

        card.add(loginBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(20));
        
        card.add(footerLinks);

        add(card);

        // Synchronize themes
        ThemeManager.addThemeChangeListener(theme -> {
            setBackground(theme.background);
            
            heading.setFont(theme.titleFont.deriveFont(26f));
            heading.setForeground(theme.textPrimary);
            
            subHeading.setFont(theme.bodyFont.deriveFont(12f));
            subHeading.setForeground(theme.textSecondary);
            
            emailLabel.setFont(theme.headerFont.deriveFont(11f));
            emailLabel.setForeground(theme.textSecondary);
            
            passwordLabel.setFont(theme.headerFont.deriveFont(11f));
            passwordLabel.setForeground(theme.textSecondary);

            rememberMe.setFont(theme.bodyFont.deriveFont(11f));
            rememberMe.setForeground(theme.textSecondary);

            showPassword.setFont(theme.bodyFont.deriveFont(11f));
            showPassword.setForeground(theme.textSecondary);

            forgotLink.setFont(theme.bodyFont.deriveFont(12f));
            forgotLink.setForeground(theme.textSecondary);

            adminLink.setFont(theme.bodyFont.deriveFont(12f));
            adminLink.setForeground(theme.accent);
            
            repaint();
        });
    }
}
