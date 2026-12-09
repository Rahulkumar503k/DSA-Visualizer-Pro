package auth;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Font;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * Animated full-frame Splash Screen component.
 * Plays a premium loading progress sequence over 2 seconds, then triggers transition callback.
 */
public class SplashPanel extends JPanel {

    private final Runnable onFinished;
    private int progress = 0;
    private final Timer timer;
    
    private final JLabel logoLabel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JLabel progressLabel;
    private final JLabel versionLabel;
    private final JPanel barPanel;

    public SplashPanel(Runnable onFinished) {
        this.onFinished = onFinished;
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

        // Center Content Container
        add(Box.createVerticalGlue());

        // 1. Logo Badge
        logoLabel = new JLabel("⚡", JLabel.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(logoLabel);
        add(Box.createRigidArea(new Dimension(0, 16)));

        // 2. Main Title
        titleLabel = new JLabel("DSA Visualizer Pro", JLabel.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 6)));

        // 3. Subtitle Description
        subtitleLabel = new JLabel("Interactive Workspace for Algorithms & Data Structures", JLabel.CENTER);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(subtitleLabel);
        add(Box.createRigidArea(new Dimension(0, 40)));

        // 4. Custom Rendered Progress Bar
        barPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();

                int w = getWidth();
                int h = 6;
                int yOffset = (getHeight() - h) / 2;

                // Track Track
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fill(new RoundRectangle2D.Double(0, yOffset, w, h, 3, 3));

                // Progress Fill
                g2.setColor(Color.WHITE);
                int progressW = w * progress / 100;
                g2.fill(new RoundRectangle2D.Double(0, yOffset, progressW, h, 3, 3));
                g2.dispose();
            }
        };
        barPanel.setPreferredSize(new Dimension(320, 12));
        barPanel.setMaximumSize(new Dimension(320, 12));
        barPanel.setOpaque(false);
        barPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(barPanel);

        // 5. Progress Percentage Label
        progressLabel = new JLabel("Loading modules... 0%", JLabel.CENTER);
        progressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_SM)));
        add(progressLabel);

        add(Box.createVerticalGlue());

        // 6. Version Info (Bottom)
        versionLabel = new JLabel("Version 1.0.0 (Production Core)", JLabel.CENTER);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(versionLabel);

        // Setup Swing Timer to count to 100 over 2 seconds (100 * 20ms = 2000ms)
        timer = new Timer(20, e -> updateProgress());
        timer.start();

        // Listen to Theme changes
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void updateProgress() {
        progress++;
        progressLabel.setText("Loading modules... " + progress + "%");
        barPanel.repaint();

        if (progress >= 100) {
            timer.stop();
            if (onFinished != null) {
                onFinished.run();
            }
        }
    }

    private void applyTheme(Theme theme) {
        titleLabel.setFont(theme.titleFont.deriveFont(Font.BOLD, 36f));
        titleLabel.setForeground(Color.WHITE);

        subtitleLabel.setFont(theme.bodyFont.deriveFont(14f));
        subtitleLabel.setForeground(new Color(230, 235, 255));

        progressLabel.setFont(theme.bodyFont.deriveFont(Font.BOLD, 12f));
        progressLabel.setForeground(new Color(210, 220, 255));

        versionLabel.setFont(theme.bodyFont.deriveFont(11f));
        versionLabel.setForeground(new Color(180, 195, 240));

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);
        Theme theme = ThemeManager.getCurrentTheme();

        // Beautiful deep gradient background matching the premium UI standard
        GradientPaint gp = new GradientPaint(
            0, 0, theme.accent,
            getWidth(), getHeight(), theme.sidebarBackground
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
