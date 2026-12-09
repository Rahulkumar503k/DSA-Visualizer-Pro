package auth;

import java.awt.*;
import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import ui.components.RoundedButton;
import ui.components.RoundedTextField;
import ui.components.RoundedPasswordField;
import ui.components.ModernCard;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import service.AuthenticationService;
import utils.ValidationUtils;

/**
 * Password recovery panel.
 * Contains email fields, a premium 6-digit OTP entry row with keyboard auto-tabbing focus triggers,
 * new password confirmation, and navigation handlers.
 */
public class ForgotPasswordPanel extends JPanel {

    private final Runnable backToLoginAction;
    private final ModernCard card;
    private final JLabel heading;
    private final JLabel subHeading;

    public ForgotPasswordPanel(Runnable backToLoginAction) {
        this.backToLoginAction = backToLoginAction;
        
        setLayout(new GridBagLayout());

        // Center card wrapper
        card = new ModernCard(Theme.RADIUS_LG, 10, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        card.setPreferredSize(new Dimension(380, 560));

        heading = new JLabel("Reset Password");
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        subHeading = new JLabel("Verify your email to recover your account");
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields Configuration
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField email = new RoundedTextField("name@example.com");
        email.setMaximumSize(new Dimension(340, 42));
        email.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 6-digit OTP entry row panel
        JLabel otpLabel = new JLabel("Enter 6-Digit OTP");
        otpLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel otpPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        otpPanel.setOpaque(false);
        otpPanel.setMaximumSize(new Dimension(340, 42));
        otpPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        RoundedTextField[] otpFields = new RoundedTextField[6];
        for (int i = 0; i < 6; i++) {
            final int index = i;
            RoundedTextField f = new RoundedTextField("");
            f.setPreferredSize(new Dimension(38, 38));
            f.setMaximumSize(new Dimension(38, 38));
            f.setHorizontalAlignment(JTextField.CENTER);
            f.setCornerRadius(Theme.RADIUS_SM);
            
            // Auto-tab and backspace listeners
            f.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                        if (f.getText().isEmpty() && index > 0) {
                            otpFields[index - 1].requestFocus();
                            otpFields[index - 1].setText("");
                        }
                    }
                }
                
                @Override
                public void keyReleased(KeyEvent e) {
                    String text = f.getText();
                    if (text.length() >= 1) {
                        f.setText(text.substring(0, 1));
                        if (index < 5) {
                            otpFields[index + 1].requestFocus();
                        }
                    }
                }
            });
            otpFields[i] = f;
            otpPanel.add(f);
        }

        JLabel newPassLabel = new JLabel("New Password");
        newPassLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField newPassword = new RoundedPasswordField("••••••••");
        newPassword.setMaximumSize(new Dimension(340, 42));
        newPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel confirmPassLabel = new JLabel("Confirm New Password");
        confirmPassLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField confirmPassword = new RoundedPasswordField("••••••••");
        confirmPassword.setMaximumSize(new Dimension(340, 42));
        confirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons
        RoundedButton resetBtn = new RoundedButton("Reset Password", RoundedButton.Style.PRIMARY);
        resetBtn.setMaximumSize(new Dimension(340, 45));
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetBtn.addActionListener(e -> {
            String emailText = email.getText().trim();
            
            // Build OTP
            StringBuilder otpBuilder = new StringBuilder();
            for (RoundedTextField tf : otpFields) {
                otpBuilder.append(tf.getText().trim());
            }
            String otpText = otpBuilder.toString();
            
            String newPwdText = new String(newPassword.getPassword());
            String confirmPwdText = new String(confirmPassword.getPassword());

            // Validate inputs locally
            if (emailText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email Address cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidEmail(emailText)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (otpText.length() != 6) {
                JOptionPane.showMessageDialog(this, "Please enter a complete 6-digit OTP code.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPwdText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "New Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidPasswordStrength(newPwdText)) {
                JOptionPane.showMessageDialog(this, "New Password must be at least 8 characters and contain uppercase, lowercase, digits, and symbols.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!newPwdText.equals(confirmPwdText)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Call reset password using AuthenticationService
            AuthenticationService authService = new AuthenticationService();
            String result = authService.resetPassword(emailText, otpText, newPwdText);

            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Password reset successful! You can now log in with your new password.", "Success", JOptionPane.INFORMATION_MESSAGE);
                backToLoginAction.run();
            } else {
                JOptionPane.showMessageDialog(this, result, "Reset Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton cancelBtn = new RoundedButton("Back to Login", RoundedButton.Style.SECONDARY);
        cancelBtn.setMaximumSize(new Dimension(340, 45));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> backToLoginAction.run());

        // Assembly
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(subHeading);
        card.add(Box.createVerticalStrut(20));

        card.add(emailLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(email);
        card.add(Box.createVerticalStrut(15));

        card.add(otpLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(otpPanel);
        card.add(Box.createVerticalStrut(15));

        card.add(newPassLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(newPassword);
        card.add(Box.createVerticalStrut(15));

        card.add(confirmPassLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(confirmPassword);

        card.add(Box.createVerticalStrut(25));
        card.add(resetBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(cancelBtn);

        add(card);

        // Synchronize themes
        ThemeManager.addThemeChangeListener(theme -> {
            setBackground(theme.background);
            
            heading.setFont(theme.titleFont.deriveFont(24f));
            heading.setForeground(theme.textPrimary);
            
            subHeading.setFont(theme.bodyFont.deriveFont(12f));
            subHeading.setForeground(theme.textSecondary);
            
            emailLabel.setFont(theme.headerFont.deriveFont(11f));
            emailLabel.setForeground(theme.textSecondary);
            
            otpLabel.setFont(theme.headerFont.deriveFont(11f));
            otpLabel.setForeground(theme.textSecondary);
            
            newPassLabel.setFont(theme.headerFont.deriveFont(11f));
            newPassLabel.setForeground(theme.textSecondary);
            
            confirmPassLabel.setFont(theme.headerFont.deriveFont(11f));
            confirmPassLabel.setForeground(theme.textSecondary);

            for (RoundedTextField tf : otpFields) {
                tf.setFont(theme.bodyFont.deriveFont(Font.BOLD, 15f));
            }
            
            repaint();
        });
    }
}
