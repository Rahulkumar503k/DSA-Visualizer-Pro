package auth;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * Reusable static left-side brand presentation panel.
 * Features vector logo styling, SaaS headers, and dynamic themed gradient painting.
 */
public class BrandingPanel extends JPanel {

    private final JLabel logo;
    private final JLabel title;
    private final JLabel desc;
    private final JLabel version;

    public BrandingPanel() {
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(Theme.SPACING_SM, Theme.SPACING_XL, Theme.SPACING_SM, Theme.SPACING_XL);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        logo = new JLabel("⚡", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        logo.setForeground(Color.WHITE);

        title = new JLabel("DSA Visualizer Pro", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        desc = new JLabel(
                "<html><div style='text-align:center;'>"
                + "Learn Data Structures & Algorithms<br><br>"
                + "Visualize Sorting, Searching,<br>"
                + "Stacks, Queues, Trees, and Graphs<br>"
                + "with high-fidelity animations."
                + "</div></html>",
                SwingConstants.CENTER);
        desc.setForeground(new Color(230, 235, 255));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        gbc.gridy = 0;
        add(logo, gbc);

        gbc.gridy++;
        add(title, gbc);

        gbc.gridy++;
        add(desc, gbc);

        // Put version label at the bottom of the branding panel
        version = new JLabel("Version 1.0.0 (Production Core)", SwingConstants.CENTER);
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(180, 195, 240));
        
        gbc.gridy++;
        gbc.insets = new Insets(60, 20, 0, 20);
        add(version, gbc);

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void applyTheme(Theme theme) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);
        Theme theme = ThemeManager.getCurrentTheme();
        
        // Draw diagonal gradient fill matching Splash
        GradientPaint gp = new GradientPaint(
            0, 0, theme.accent,
            getWidth(), getHeight(), theme.sidebarBackground
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
