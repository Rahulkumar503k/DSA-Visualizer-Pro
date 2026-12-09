package ui.panels;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;

import ui.theme.Theme;
import ui.theme.ThemeManager;

/**
 * Status bar representing application health, algorithm operations status, and usage hints.
 */
public class StatusPanel extends JPanel {

    private final JLabel statusLabel;
    private final JLabel tipLabel;

    /**
     * Constructs the status bar.
     */
    public StatusPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 30));

        statusLabel = new JLabel("System Status: Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        add(statusLabel, BorderLayout.WEST);

        tipLabel = new JLabel("Tip: Double click node or links in Graphs to edit weight.");
        tipLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        add(tipLabel, BorderLayout.EAST);

        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    /**
     * Updates the text displayed in the status label.
     *
     * @param status The status text.
     */
    public void setStatusText(String status) {
        statusLabel.setText("System Status: " + status);
    }

    /**
     * Updates the text displayed in the tip/hint label.
     *
     * @param tip The tip text.
     */
    public void setTipText(String tip) {
        tipLabel.setText("Tip: " + tip);
    }

    private void applyTheme(Theme theme) {
        setBackground(theme.surface);
        
        statusLabel.setFont(theme.bodyFont.deriveFont(11f));
        statusLabel.setForeground(theme.textSecondary);
        
        tipLabel.setFont(theme.bodyFont.deriveFont(11f));
        tipLabel.setForeground(theme.textSecondary);

        // Top border line separating main content from statusbar
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, theme.border));
        
        repaint();
    }
}
