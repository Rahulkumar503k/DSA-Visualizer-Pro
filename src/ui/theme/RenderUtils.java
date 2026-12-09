package ui.theme;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/**
 * Utility functions for advanced Java2D painting.
 * Handles rendering hints, drop shadows, glowing effects, and smooth shapes.
 */
public class RenderUtils {

    // Private constructor to prevent instantiation
    private RenderUtils() {}

    /**
     * Applies high-quality rendering hints to a Graphics2D context,
     * including anti-aliasing, text anti-aliasing, and subpixel rendering.
     *
     * @param g2d The Graphics2D context to configure.
     */
    public static void applyAntiAliasing(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /**
     * Draws a rounded card background with a soft ambient drop shadow.
     *
     * @param g2d        The Graphics2D context.
     * @param x          The upper-left X coordinate of the card.
     * @param y          The upper-left Y coordinate of the card.
     * @param width      The width of the card.
     * @param height     The height of the card.
     * @param radius     The corner radius of the card.
     * @param bg         The card background color.
     * @param shadowSize The spread size of the drop shadow in pixels.
     */
    public static void drawRoundedCard(Graphics2D g2d, int x, int y, int width, int height, int radius, Color bg, int shadowSize) {
        applyAntiAliasing(g2d);

        // Draw shadow first if needed
        if (shadowSize > 0) {
            Color shadowColor = new Color(0, 0, 0, 15); // Ambient translucent black shadow
            for (int i = shadowSize; i > 0; i--) {
                // Outer shadows are more transparent, creating a soft falloff
                float opacity = 0.08f * (1.0f - ((float) i / shadowSize));
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
                
                // Draw nested rounded rectangles for shadow blur
                g2d.setColor(shadowColor);
                g2d.fill(new RoundRectangle2D.Double(
                    x - i + 1, 
                    y - i + 2, // Offset shadow slightly vertically for natural light angle
                    width + (2 * i) - 2, 
                    height + (2 * i) - 2, 
                    radius + i, 
                    radius + i
                ));
            }
            // Reset composite back to opaque
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        // Draw card body
        g2d.setColor(bg);
        g2d.fill(new RoundRectangle2D.Double(x, y, width, height, radius, radius));
    }

    /**
     * Draws a soft colored glow border around a specific vector shape.
     * Extremely useful for highlighting currently active, modified, or target nodes in trees/graphs.
     *
     * @param g2d       The Graphics2D context.
     * @param shape     The Shape to apply the glow to.
     * @param glowColor The base color of the glow.
     * @param size      The width/spread of the glow border.
     */
    public static void drawGlow(Graphics2D g2d, Shape shape, Color glowColor, int size) {
        if (size <= 0) return;
        
        applyAntiAliasing(g2d);
        Graphics2D gClone = (Graphics2D) g2d.create();
        
        // Draw nested strokes with decreasing opacity
        for (int i = size; i > 0; i--) {
            float opacity = 0.15f * (1.0f - ((float) i / size));
            gClone.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            gClone.setColor(glowColor);
            gClone.setStroke(new java.awt.BasicStroke(i * 1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            gClone.draw(shape);
        }
        
        gClone.dispose();
    }
}
