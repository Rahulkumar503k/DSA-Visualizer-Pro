package ui.components;

import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom slider UI delegate that replaces standard platform JSlider components
 * with a high-fidelity, interactive, modern slider styling.
 */
public class ModernSliderUI extends BasicSliderUI {

    /**
     * Constructs a ModernSliderUI for the target JSlider.
     *
     * @param slider The slider to delegate rendering for.
     */
    public ModernSliderUI(JSlider slider) {
        super(slider);
    }

    @Override
    public void paintFocus(Graphics g) {
        // Disable painting of the ugly dotted focus ring around sliders
    }

    @Override
    public void paintTrack(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        Theme theme = ThemeManager.getCurrentTheme();
        
        int trackHeight = 6;
        int trackWidth;
        int x, y;

        // Calculate positions based on slider orientation
        if (slider.getOrientation() == JSlider.HORIZONTAL) {
            x = trackRect.x;
            y = trackRect.y + (trackRect.height - trackHeight) / 2;
            trackWidth = trackRect.width;
            
            // Draw baseline background track (unfilled part)
            g2.setColor(theme.border);
            g2.fill(new RoundRectangle2D.Double(x, y, trackWidth, trackHeight, trackHeight, trackHeight));

            // Draw active track highlight (filled part from left to thumb position)
            int thumbX = thumbRect.x + thumbRect.width / 2;
            int filledWidth = thumbX - x;
            if (filledWidth > 0) {
                g2.setColor(theme.accent);
                g2.fill(new RoundRectangle2D.Double(x, y, filledWidth, trackHeight, trackHeight, trackHeight));
            }
        } else {
            // Vertical Slider
            x = trackRect.x + (trackRect.width - trackHeight) / 2;
            y = trackRect.y;
            int trackLen = trackRect.height;

            g2.setColor(theme.border);
            g2.fill(new RoundRectangle2D.Double(x, y, trackHeight, trackLen, trackHeight, trackHeight));

            // Draw active track highlight (filled part from bottom to thumb position)
            int thumbY = thumbRect.y + thumbRect.height / 2;
            int filledHeight = (y + trackLen) - thumbY;
            if (filledHeight > 0) {
                g2.setColor(theme.accent);
                g2.fill(new RoundRectangle2D.Double(x, thumbY, trackHeight, filledHeight, trackHeight, trackHeight));
            }
        }

        g2.dispose();
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        Theme theme = ThemeManager.getCurrentTheme();

        // Check if mouse is hovering over the thumb to render soft interaction highlights
        boolean isHovered = thumbRect.contains(slider.getMousePosition() != null ? slider.getMousePosition() : new java.awt.Point(-1, -1));

        int thumbSize = 16;
        int x = thumbRect.x + (thumbRect.width - thumbSize) / 2;
        int y = thumbRect.y + (thumbRect.height - thumbSize) / 2;

        Ellipse2D.Double thumbCircle = new Ellipse2D.Double(x, y, thumbSize, thumbSize);

        // Draw soft ambient hover ring if hovered
        if (isHovered && slider.isEnabled()) {
            Color hoverRing = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 40);
            g2.setColor(hoverRing);
            g2.setStroke(new BasicStroke(6f));
            g2.draw(new Ellipse2D.Double(x - 2, y - 2, thumbSize + 4, thumbSize + 4));
        }

        // Draw main thumb body
        g2.setColor(slider.isEnabled() ? theme.accent : theme.border);
        g2.fill(thumbCircle);

        // Draw center dot for subtle contrast depth
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(x + 5, y + 5, 6, 6));

        g2.dispose();
    }
}
