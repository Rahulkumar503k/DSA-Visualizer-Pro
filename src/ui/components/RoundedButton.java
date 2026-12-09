package ui.components;

import javax.swing.JButton;
import javax.swing.BorderFactory;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.Color;
import java.awt.Insets;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A highly reusable, premium rounded button Swing component.
 * Extends JButton, adheres to the dynamic application Theme, supports hover, press, and keyboard focus states,
 * and features customizable corner radiuses (defaulting to a sleek pill shape).
 */
public class RoundedButton extends JButton {

    public enum Style {
        PRIMARY,   // Filled solid accent color
        SECONDARY  // Outlined accent border, transparent center
    }

    private Style style;
    private int cornerRadius = -1; // -1 indicates dynamic pill shape (height / 2)
    private boolean isHovered = false;
    private boolean isPressed = false;
    private boolean isFocused = false;

    /**
     * Constructs a primary style RoundedButton with pill shaping.
     *
     * @param text The button label.
     */
    public RoundedButton(String text) {
        this(text, Style.PRIMARY);
    }

    /**
     * Constructs a RoundedButton with custom style and text.
     *
     * @param text  The button label.
     * @param style The styling option (PRIMARY or SECONDARY).
     */
    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;

        // Custom Swing configs
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Consistent padding
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Setup mouse listener for hover and click feedback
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

        // Setup focus listener for accessibility focus glow
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });

        // Adapt dynamically to light/dark themes
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void applyTheme(Theme theme) {
        if (!isEnabled()) {
            setForeground(theme.textSecondary);
            return;
        }

        setFont(theme.headerFont); // Bold, professional header font

        if (style == Style.PRIMARY) {
            setForeground(Color.WHITE); // High contrast white text on accent backgrounds
        } else {
            setForeground(theme.accent); // Accent colored text on secondary outline buttons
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

        // Calculate dynamic pill radius if requested
        int r = (cornerRadius == -1) ? height : cornerRadius;

        Color bgColor;
        Color borderColor = null;

        // Choose appropriate theme colors based on state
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
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 35);
                borderColor = theme.accent;
            } else if (isHovered) {
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 20);
                borderColor = theme.accent;
            } else {
                bgColor = new Color(0, 0, 0, 0); // Transparent center
                borderColor = theme.border;
            }
        }

        // Draw keyboard accessibility glow around the button
        if (isFocused && isEnabled()) {
            Color glowColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 60);
            g2.setColor(glowColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, r, r));
            
            // Deflate slightly for the actual button fill to leave space for focus outline
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(2, 2, width - 4, height - 4, r - 4, r - 4));
            
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new java.awt.BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(2.75, 2.75, width - 5.5, height - 5.5, r - 5.5, r - 5.5));
            }
        } else {
            // Draw standard button fill
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, r, r));
            
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new java.awt.BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(0.75, 0.75, width - 1.5, height - 1.5, r - 1.5, r - 1.5));
            }
        }

        g2.dispose();
        super.paintComponent(g); // Draw centered text / icon labels
    }

    // Getters and Setters
    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public Style getStyle() {
        return style;
    }

    public void setStyle(Style style) {
        this.style = style;
        applyTheme(ThemeManager.getCurrentTheme());
        repaint();
    }
}
