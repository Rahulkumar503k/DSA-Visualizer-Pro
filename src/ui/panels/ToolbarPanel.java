package ui.panels;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.util.function.Consumer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.geom.Ellipse2D;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.RoundedButton;
import ui.components.RoundedTextField;
import ui.components.VectorIcon;

/**
 * Top toolbar displaying the current visualizer context, title,
 * and global action controls (Search, Notifications, Theme, and Avatar).
 */
public class ToolbarPanel extends JPanel {

    private final JLabel titleLabel;
    private final RoundedButton themeToggleButton;
    private final RoundedButton bellBtn;
    private final RoundedTextField searchField;
    private final JPanel avatarPanel;
    private final RoundedButton quizBtn;
    private Consumer<String> navigationCallback;

    /**
     * Constructs the ToolbarPanel.
     */
    public ToolbarPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 60)); // Fixed height header

        // Left component: Screen Title
        titleLabel = new JLabel("Dashboard");
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, Theme.SPACING_LG, 0, 0));
        add(titleLabel, BorderLayout.WEST);

        // Right component: Unified SaaS header controls
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        rightControls.setOpaque(false);
        rightControls.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, Theme.SPACING_LG));

        // 1. Search Box
        searchField = new RoundedTextField("Search algorithms... (Ctrl+K)");
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.setMaximumSize(new Dimension(200, 32));
        rightControls.add(searchField);

        // 2. Notification Bell (with custom red dot notification badge)
        bellBtn = new RoundedButton("", RoundedButton.Style.SECONDARY) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (isEnabled()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    RenderUtils.applyAntiAliasing(g2);
                    g2.setColor(new Color(239, 68, 68)); // Red badge
                    g2.fill(new Ellipse2D.Double(getWidth() - 11, 4, 7, 7));
                    g2.dispose();
                }
            }
        };
        bellBtn.setCornerRadius(Theme.RADIUS_SM);
        bellBtn.setIcon(new VectorIcon(VectorIcon.Type.BELL, 15));
        bellBtn.setPreferredSize(new Dimension(32, 32));
        bellBtn.setToolTipText("Notifications");
        rightControls.add(bellBtn);

        // 3. Theme Toggle Button
        themeToggleButton = new RoundedButton("", RoundedButton.Style.SECONDARY);
        themeToggleButton.setCornerRadius(Theme.RADIUS_SM);
        themeToggleButton.setIcon(new VectorIcon(VectorIcon.Type.THEME_TOGGLE, 15));
        themeToggleButton.setPreferredSize(new Dimension(32, 32));
        themeToggleButton.setToolTipText("Toggle Theme (Light / Dark)");
        themeToggleButton.addActionListener(e -> ThemeManager.toggleTheme());
        rightControls.add(themeToggleButton);

        // 3.5. Take Quiz Button
        quizBtn = new RoundedButton("Take Quiz", RoundedButton.Style.PRIMARY);
        quizBtn.setCornerRadius(Theme.RADIUS_SM);
        quizBtn.setPreferredSize(new Dimension(100, 32));
        quizBtn.setToolTipText("Test your knowledge on this topic");
        quizBtn.addActionListener(e -> {
            if (navigationCallback != null) {
                navigationCallback.accept("Quiz:" + titleLabel.getText());
            }
        });
        quizBtn.setVisible(false); // Hidden by default
        rightControls.add(quizBtn);

        // 4. Custom User Avatar (JD initials in circular profile badge)
        avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();

                // Circular background
                g2.setColor(theme.accent);
                g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));

                // Initials Text
                g2.setColor(Color.WHITE);
                g2.setFont(theme.headerFont.deriveFont(Font.BOLD, 12f));
                String initials = "JD";
                int stringW = g2.getFontMetrics().stringWidth(initials);
                int stringH = g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent();
                g2.drawString(initials, (getWidth() - stringW) / 2, (getHeight() + stringH) / 2 + 1);
                g2.dispose();
            }
        };
        avatarPanel.setPreferredSize(new Dimension(32, 32));
        avatarPanel.setOpaque(false);
        rightControls.add(Box.createRigidArea(new Dimension(2, 0)));
        rightControls.add(avatarPanel);

        add(rightControls, BorderLayout.EAST);

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    public void setNavigationCallback(Consumer<String> callback) {
        this.navigationCallback = callback;
    }

    /**
     * Dynamic title updates when swapping content screens.
     *
     * @param title The text to display in the header.
     */
    public void setTitleText(String title) {
        titleLabel.setText(title);
        if (quizBtn != null) {
            quizBtn.setVisible(isDsaTopic(title));
        }
    }

    private boolean isDsaTopic(String title) {
        if (title == null) return false;
        switch (title) {
            case "Arrays":
            case "Sorting":
            case "Searching":
            case "Stack":
            case "Queue":
            case "Linked List":
            case "Tree":
            case "Graph":
            case "Recursion":
                return true;
            default:
                return false;
        }
    }

    private void applyTheme(Theme theme) {
        setBackground(theme.surface);
        
        // Text stylings
        titleLabel.setFont(theme.subtitleFont);
        titleLabel.setForeground(theme.textPrimary);

        // Bottom border line separating toolbar from dashboard body
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, theme.border));

        // Adjust icon colors for theme toggle and bell buttons
        themeToggleButton.setForeground(theme.textPrimary);
        bellBtn.setForeground(theme.textPrimary);
        
        if (quizBtn != null) {
            quizBtn.setFont(theme.headerFont.deriveFont(Font.BOLD, 12f));
            quizBtn.repaint();
        }
        
        repaint();
    }
}
