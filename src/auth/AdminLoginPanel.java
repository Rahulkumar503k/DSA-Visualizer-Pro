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

/**
 * Administrative Console authentication panel.
 * Designed with administrative branding overlays and routes direct to dashboard.
 */
public class AdminLoginPanel extends JPanel {

    private final Runnable backAction;
    private final Runnable launchDashboardAction;
    private final ModernCard card;
    private final JLabel heading;
    private final JLabel subHeading;

    public AdminLoginPanel(Runnable backAction, Runnable launchDashboardAction) {
        this.backAction = backAction;
        this.launchDashboardAction = launchDashboardAction;
        
        setLayout(new GridBagLayout());

        // Center card wrapper
        card = new ModernCard(Theme.RADIUS_LG, 10, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        card.setPreferredSize(new Dimension(380, 480));

        heading = new JLabel("Admin Console");
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        subHeading = new JLabel("Verify admin credentials to access configs");
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields Configuration
        JLabel userLabel = new JLabel("Admin Username");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField username = new RoundedTextField("Chandramohan");
        username.setMaximumSize(new Dimension(340, 42));
        username.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pinLabel = new JLabel("Secret Security PIN");
        pinLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField pin = new RoundedPasswordField("••••••••");
        pin.setMaximumSize(new Dimension(340, 42));
        pin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons
        RoundedButton loginBtn = new RoundedButton("Access Admin Dashboard", RoundedButton.Style.PRIMARY);
        loginBtn.setMaximumSize(new Dimension(340, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> {
            String userText = username.getText().trim();
            String pinText = new String(pin.getPassword());
            if (userText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Admin Username cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pinText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Secret Security PIN cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if ("Chandramohan".equals(userText) && ("123456".equals(pinText) || "admin123".equals(pinText))) {
                JOptionPane.showMessageDialog(this, "Admin authentication successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                launchDashboardAction.run();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Username or Security PIN.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton cancelBtn = new RoundedButton("Cancel / Student Login", RoundedButton.Style.SECONDARY);
        cancelBtn.setMaximumSize(new Dimension(340, 45));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> backAction.run());

        // Assembly
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(subHeading);
        card.add(Box.createVerticalStrut(25));

        card.add(userLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(username);
        card.add(Box.createVerticalStrut(18));

        card.add(pinLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(pin);

        card.add(Box.createVerticalStrut(30));
        card.add(loginBtn);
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
            
            userLabel.setFont(theme.headerFont.deriveFont(11f));
            userLabel.setForeground(theme.textSecondary);
            
            pinLabel.setFont(theme.headerFont.deriveFont(11f));
            pinLabel.setForeground(theme.textSecondary);
            
            repaint();
        });
    }
}
