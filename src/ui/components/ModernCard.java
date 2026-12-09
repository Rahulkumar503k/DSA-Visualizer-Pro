package ui.components;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom Swing panel that renders as a modern rounded card with a soft drop shadow.
 * Dynamically adjusts its styling based on the active Theme.
 */
public class ModernCard extends JPanel {
    private int cornerRadius = 16;
    private int shadowSize = 6;
    private boolean drawShadow = true;

    /**
     * Constructs a default ModernCard with a BorderLayout.
     */
    public ModernCard() {
        this(new BorderLayout());
    }

    /**
     * Constructs a ModernCard with a specific layout manager.
     *
     * @param layout The layout manager to apply.
     */
    public ModernCard(LayoutManager layout) {
        super(layout);
        setOpaque(false); // Enable transparency so the rounded corners paint correctly
        
        // Listen to theme changes to dynamically update colors
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    /**
     * Constructs a ModernCard with specified corner radius, shadow configurations.
     *
     * @param cornerRadius The corner radius.
     * @param shadowSize   The size of the shadow.
     * @param drawShadow   True to paint drop shadow.
     */
    public ModernCard(int cornerRadius, int shadowSize, boolean drawShadow) {
        this();
        this.cornerRadius = cornerRadius;
        this.shadowSize = shadowSize;
        this.drawShadow = drawShadow;
    }

    /**
     * Configures the styling properties of the card based on the active theme.
     *
     * @param theme The current active theme.
     */
    private void applyTheme(Theme theme) {
        setBackground(theme.surface);
        setForeground(theme.textPrimary);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        
        // Calculate dimensions accounting for the drop shadow spacing
        int x = drawShadow ? shadowSize : 0;
        int y = drawShadow ? shadowSize : 0;
        int width = getWidth() - (drawShadow ? (2 * shadowSize) : 0);
        int height = getHeight() - (drawShadow ? (2 * shadowSize) : 0);
        
        // Render the card background with drop shadow
        RenderUtils.drawRoundedCard(g2, x, y, width, height, cornerRadius, getBackground(), drawShadow ? shadowSize : 0);
        
        g2.dispose();
        super.paintComponent(g);
    }

    // Getters and Setters
    public int getCornerRadius() { return cornerRadius; }
    public void setCornerRadius(int cornerRadius) { this.cornerRadius = cornerRadius; repaint(); }

    public int getShadowSize() { return shadowSize; }
    public void setShadowSize(int shadowSize) { this.shadowSize = shadowSize; repaint(); }

    public boolean isDrawShadow() { return drawShadow; }
    public void setDrawShadow(boolean drawShadow) { this.drawShadow = drawShadow; repaint(); }
}
