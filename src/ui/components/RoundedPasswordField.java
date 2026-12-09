package ui.components;

import javax.swing.JPasswordField;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom Swing JPasswordField with premium styling:
 * Rounded corners, focus border glow, placeholder text, and dynamic theme colors.
 */
public class RoundedPasswordField extends JPasswordField {

    private int cornerRadius = 10;
    private String placeholder = "";
    private boolean isFocused = false;

    /**
     * Constructs a default RoundedPasswordField.
     */
    public RoundedPasswordField() {
        this("");
    }

    /**
     * Constructs a RoundedPasswordField with a placeholder prompt.
     *
     * @param placeholder The placeholder prompt text.
     */
    public RoundedPasswordField(String placeholder) {
        this.placeholder = placeholder;

        // Custom Swing configs
        setOpaque(false);
        setSelectionColor(new Color(99, 102, 241, 100)); // semi-translucent Indigo selection
        
        // Add left/right spacing so input text does not run into the curved corners
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        // Add focus listener to repaint active glows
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

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void applyTheme(Theme theme) {
        setFont(theme.bodyFont);
        setForeground(theme.textPrimary);
        setCaretColor(theme.textPrimary); // Sync insertion cursor color
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        Theme theme = ThemeManager.getCurrentTheme();
        int width = getWidth();
        int height = getHeight();

        // 1. Draw Background Fill & Glow Border
        if (isFocused && isEnabled()) {
            // Draw a subtle soft glow around the text field outer edge
            Color glowColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 35);
            g2.setColor(glowColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));

            // Draw field internal background container
            g2.setColor(theme.surface);
            g2.fill(new RoundRectangle2D.Double(2, 2, width - 4, height - 4, cornerRadius - 2, cornerRadius - 2));

            // Draw active/focused border outline
            g2.setColor(theme.accent);
            g2.setStroke(new java.awt.BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(2.25, 2.25, width - 4.5, height - 4.5, cornerRadius - 2.5, cornerRadius - 2.5));
        } else {
            // Draw normal state container
            g2.setColor(theme.surface);
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));

            // Draw standard border outline
            g2.setColor(theme.border);
            g2.setStroke(new java.awt.BasicStroke(1.0f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 1.0, height - 1.0, cornerRadius - 0.5, cornerRadius - 0.5));
        }

        g2.dispose();

        // Let swing paint the caret, dots, and selection block
        super.paintComponent(g);

        // 2. Render Placeholder Text if empty and unfocused
        if (getPassword().length == 0 && !placeholder.isEmpty() && !isFocused) {
            Graphics2D gPlaceholder = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(gPlaceholder);
            
            gPlaceholder.setColor(theme.textSecondary);
            gPlaceholder.setFont(getFont());
            
            Insets insets = getInsets();
            int x = insets.left;
            // Vertically center the placeholder text
            int y = (height - gPlaceholder.getFontMetrics().getHeight()) / 2 + gPlaceholder.getFontMetrics().getAscent();
            
            gPlaceholder.drawString(placeholder, x, y);
            gPlaceholder.dispose();
        }
    }

    // Getters and Setters
    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }
}
