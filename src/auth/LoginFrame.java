package auth;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Color;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.components.RoundedButton;
import ui.components.VectorIcon;

/**
 * Window frame wrapper for the Authentication module.
 * Directs transitions from Splash screen animations to split brand/dynamic form layouts,
 * and maintains global pre-login Light/Dark theme switching controls.
 */
public class LoginFrame extends JFrame {

    private CardLayout frameLayout;

    public LoginFrame() {
        setTitle("DSA Visualizer Pro - Authenticate");
        setSize(1100, 700);
        setLocationRelativeTo(null); // Center window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Frame wrapper card layout
        frameLayout = new CardLayout();
        setLayout(frameLayout);

        // Initialize and show Splash panel first
        SplashPanel splash = new SplashPanel(this::transitionToAuth);
        add(splash, "SPLASH");

        // Sync background color with theme changes
        ThemeManager.addThemeChangeListener(theme -> {
            getContentPane().setBackground(theme.background);
            repaint();
        });

        setVisible(true);
    }

    private void transitionToAuth() {
        // Main split container
        JPanel splitContainer = new JPanel(new BorderLayout());
        splitContainer.setOpaque(false);
        
        // Static left brand panel
        BrandingPanel branding = new BrandingPanel();
        branding.setPreferredSize(new Dimension(420, getHeight()));
        splitContainer.add(branding, BorderLayout.WEST);
        
        // Dynamic right wrapper panel
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);
        
        // Top bar hosting theme toggle
        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 16));
        topControls.setOpaque(false);
        
        RoundedButton themeToggle = new RoundedButton("", RoundedButton.Style.SECONDARY);
        themeToggle.setCornerRadius(Theme.RADIUS_SM);
        themeToggle.setIcon(new VectorIcon(VectorIcon.Type.THEME_TOGGLE, 14));
        themeToggle.setPreferredSize(new Dimension(32, 32));
        themeToggle.setToolTipText("Toggle Dark/Light Theme");
        themeToggle.addActionListener(e -> ThemeManager.toggleTheme());
        topControls.add(themeToggle);
        
        rightWrapper.add(topControls, BorderLayout.NORTH);
        
        // Card layout container for auth forms
        CardLayout formLayout = new CardLayout();
        JPanel formCardPanel = new JPanel(formLayout);
        formCardPanel.setOpaque(false);
        
        // Dynamic form card swappers
        Runnable toLogin = () -> formLayout.show(formCardPanel, "LOGIN");
        Runnable toRegister = () -> formLayout.show(formCardPanel, "REGISTER");
        Runnable toForgot = () -> formLayout.show(formCardPanel, "FORGOT");
        Runnable toAdmin = () -> formLayout.show(formCardPanel, "ADMIN");
        Runnable launchDashboard = () -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                ui.panels.MainFrame mainFrame = new ui.panels.MainFrame();
                mainFrame.setVisible(true);
            });
        };
        Runnable launchAdminDashboard = () -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                ui.panels.AdminDashboardFrame adminFrame = new ui.panels.AdminDashboardFrame();
                adminFrame.setVisible(true);
            });
        };
        
        LoginPanel loginPanel = new LoginPanel(toRegister, toForgot, toAdmin, launchDashboard);
        RegisterPanel registerPanel = new RegisterPanel(toLogin);
        ForgotPasswordPanel forgotPanel = new ForgotPasswordPanel(toLogin);
        AdminLoginPanel adminPanel = new AdminLoginPanel(toLogin, launchAdminDashboard);
        
        formCardPanel.add(loginPanel, "LOGIN");
        formCardPanel.add(registerPanel, "REGISTER");
        formCardPanel.add(forgotPanel, "FORGOT");
        formCardPanel.add(adminPanel, "ADMIN");
        
        rightWrapper.add(formCardPanel, BorderLayout.CENTER);
        splitContainer.add(rightWrapper, BorderLayout.CENTER);
        
        add(splitContainer, "AUTH");
        
        // Switch card to main split auth layout
        frameLayout.show(this.getContentPane(), "AUTH");
        
        revalidate();
        repaint();
    }

    public static void launch() {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}