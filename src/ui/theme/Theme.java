package ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Represents the design system for DSAVisualizerPro.
 * Contains color definitions, font styles, and layouts for Dark and Light modes.
 */
public enum Theme {
    DARK(
        new Color(0x0F, 0x17, 0x2A), // background (Slate 900)
        new Color(0x1E, 0x29, 0x3B), // surface (Slate 800)
        new Color(0x0B, 0x0F, 0x19), // sidebarBackground
        new Color(0x63, 0x66, 0xF1), // accent (Indigo 500)
        new Color(0x4F, 0x46, 0xE5), // accentHover (Indigo 600)
        new Color(0xF8, 0xFA, 0xFC), // textPrimary (Slate 50)
        new Color(0x94, 0xA3, 0xB8), // textSecondary (Slate 400)
        new Color(0x33, 0x41, 0x55), // border (Slate 700)
        new Color(0x10, 0xB9, 0x81), // success/sorted (Emerald 500)
        new Color(0xF5, 0x9E, 0x0B), // warning/comparing (Amber 500)
        new Color(0xEF, 0x44, 0x44), // danger/swapping (Red 500)
        new Color(0x06, 0xB6, 0xD4)  // info (Cyan 500)
    ),
    LIGHT(
        new Color(0xF8, 0xFA, 0xFC), // background (Slate 50)
        new Color(0xFF, 0xFF, 0xFF), // surface (White)
        new Color(0xF1, 0xF5, 0xF9), // sidebarBackground (Slate 100)
        new Color(0x4F, 0x46, 0xE5), // accent (Indigo 600)
        new Color(0x43, 0x38, 0xCA), // accentHover (Indigo 700)
        new Color(0x0F, 0x17, 0x2A), // textPrimary (Slate 900)
        new Color(0x47, 0x55, 0x69), // textSecondary (Slate 600)
        new Color(0xE2, 0xE8, 0xF0), // border (Slate 200)
        new Color(0x05, 0x96, 0x69), // success/sorted (Emerald 600)
        new Color(0xD9, 0x77, 0x06), // warning/comparing (Amber 600)
        new Color(0xDC, 0x26, 0x26), // danger/swapping (Red 600)
        new Color(0x08, 0x91, 0xB2)  // info (Cyan 600)
    );

    // Color definitions
    public final Color background;
    public final Color surface;
    public final Color sidebarBackground;
    public final Color accent;
    public final Color accentHover;
    public final Color textPrimary;
    public final Color textSecondary;
    public final Color border;
    
    // Algorithm visualization-specific colors
    public final Color success;     // Sorted elements
    public final Color warning;     // Comparing / Pivot elements
    public final Color danger;      // Swapping / Active operation elements
    public final Color info;        // Visited / Helper elements

    // Typography
    public final Font titleFont;
    public final Font subtitleFont;
    public final Font headerFont;
    public final Font bodyFont;
    public final Font codeFont;

    // Spacing and Layout Tokens
    public static final int SPACING_XS = 4;
    public static final int SPACING_SM = 8;
    public static final int SPACING_MD = 12;
    public static final int SPACING_LG = 16;
    public static final int SPACING_XL = 24;
    public static final int SPACING_XXL = 32;
    public static final int SPACING_3XL = 48;

    // Corner Radius Tokens
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int RADIUS_LG = 16;
    public static final int RADIUS_XL = 24;
    public static final int RADIUS_PILL = 999;

    Theme(Color background, Color surface, Color sidebarBackground, Color accent, Color accentHover,
          Color textPrimary, Color textSecondary, Color border, Color success, Color warning, Color danger, Color info) {
        this.background = background;
        this.surface = surface;
        this.sidebarBackground = sidebarBackground;
        this.accent = accent;
        this.accentHover = accentHover;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
        this.border = border;
        this.success = success;
        this.warning = warning;
        this.danger = danger;
        this.info = info;

        // Base fonts with fallback hierarchy
        String sansSerif = "Segoe UI"; // Primary modern font for Windows, will fallback in system rendering
        this.titleFont = new Font(sansSerif, Font.BOLD, 24);
        this.subtitleFont = new Font(sansSerif, Font.BOLD, 18);
        this.headerFont = new Font(sansSerif, Font.BOLD, 14);
        this.bodyFont = new Font(sansSerif, Font.PLAIN, 13);
        this.codeFont = new Font("Consolas", Font.PLAIN, 12);
    }
}

