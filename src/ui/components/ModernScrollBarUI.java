package ui.components;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom scrollbar UI delegate that draws a sleek, flat, scrollbar thumb
 * without directional arrow buttons, conforming to modern UI aesthetics.
 */
public class ModernScrollBarUI extends BasicScrollBarUI {
    
    private static final int SCROLLBAR_WIDTH = 8;

    @Override
    protected void installComponents() {
        super.installComponents();
        // Hide standard arrow buttons
        if (incrButton != null) incrButton.setPreferredSize(new Dimension(0, 0));
        if (decrButton != null) decrButton.setPreferredSize(new Dimension(0, 0));
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createZeroButton();
    }

    private JButton createZeroButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // Do not paint a solid track background, keeping scrollbars minimalist and clean
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        Theme theme = ThemeManager.getCurrentTheme();
        
        // Select scroll thumb color: darken border slightly or highlight on hover
        Color thumbColor;
        if (isThumbRollover()) {
            thumbColor = theme.accent;
        } else {
            // A semi-translucent color that overlays nicely on slate backgrounds
            thumbColor = new Color(theme.border.getRed(), theme.border.getGreen(), theme.border.getBlue(), 160);
        }

        g2.setColor(thumbColor);

        // Adjust thumb bounds slightly to draw a slim capsule inside the scrollbar area
        int x = thumbBounds.x + 2;
        int y = thumbBounds.y + 2;
        int width = thumbBounds.width - 4;
        int height = thumbBounds.height - 4;

        if (scrollbar.getOrientation() == javax.swing.JScrollBar.VERTICAL) {
            // Force standard width
            width = SCROLLBAR_WIDTH - 4;
            x = thumbBounds.x + (thumbBounds.width - SCROLLBAR_WIDTH) / 2 + 2;
        } else {
            // Horizontal scrollbar
            height = SCROLLBAR_WIDTH - 4;
            y = thumbBounds.y + (thumbBounds.height - SCROLLBAR_WIDTH) / 2 + 2;
        }

        g2.fill(new RoundRectangle2D.Double(x, y, width, height, 4, 4));

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension dim = super.getPreferredSize(c);
        if (scrollbar.getOrientation() == javax.swing.JScrollBar.VERTICAL) {
            dim.width = SCROLLBAR_WIDTH;
        } else {
            dim.height = SCROLLBAR_WIDTH;
        }
        return dim;
    }
}
