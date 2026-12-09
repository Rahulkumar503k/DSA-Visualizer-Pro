package ui.components;

import javax.swing.JButton;
import javax.swing.BorderFactory;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.Color;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom Swing button designed with flat design aesthetics.
 * Supports primary accent-filled states and secondary outlined states, with smooth mouse-hover transitions.
 */
public class ModernButton extends JButton {
    
    /**
     * Style definitions for the button.
     */
    public enum Style {
        PRIMARY,   // Solid accent fill (e.g. Indigo)
        SECONDARY  // Outlined border with soft hover background
    }

    private final Style style;
    private int cornerRadius = 10;
    private boolean isHovered = false;
    private boolean isPressed = false;

    /**
     * Constructs a primary style ModernButton.
     *
     * @param text The button text.
     */
    public ModernButton(String text) {
        this(text, Style.PRIMARY);
    }

    /**
     * Constructs a ModernButton with a specified text and button style.
     *
     * @param text  The button text.
     * @param style The design style (PRIMARY or SECONDARY).
     */
    public ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        
        // Configure standard Swing settings for custom painting
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Add mouse adapters to track hover/press states
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    /**
     * Updates button colors based on the current theme.
     *
     * @param theme The current active theme.
     */
    private void applyTheme(Theme theme) {
        if (!isEnabled()) {
            setForeground(theme.textSecondary);
            return;
        }

        setFont(theme.bodyFont);

        if (style == Style.PRIMARY) {
            setForeground(Color.WHITE); // High-contrast text on solid fills
        } else {
            setForeground(theme.textPrimary);
        }
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        applyTheme(ThemeManager.getCurrentTheme());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        Theme theme = ThemeManager.getCurrentTheme();
        int width = getWidth();
        int height = getHeight();

        Color bgColor;
        Color borderColor = null;

        // Choose appropriate colors based on style, hover, and press states
        if (!isEnabled()) {
            bgColor = theme.border;
        } else if (style == Style.PRIMARY) {
            if (isPressed) {
                bgColor = theme.accentHover.darker();
            } else if (isHovered) {
                bgColor = theme.accentHover;
            } else {
                bgColor = theme.accent;
            }
        } else { // Style.SECONDARY
            if (isPressed) {
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 40);
                borderColor = theme.accent;
            } else if (isHovered) {
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 20);
                borderColor = theme.accent;
            } else {
                bgColor = new Color(0, 0, 0, 0); // Completely transparent background
                borderColor = theme.border;
            }
        }

        // Paint background shape
        g2.setColor(bgColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));

        // Paint border for outlined button
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new java.awt.BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, width - 1.5, height - 1.5, cornerRadius - 1, cornerRadius - 1));
        }

        g2.dispose();
        super.paintComponent(g); // Renders text and icon centered
    }

    // Getters and Setters
    public int getCornerRadius() { return cornerRadius; }
    public void setCornerRadius(int cornerRadius) { this.cornerRadius = cornerRadius; repaint(); }
}
