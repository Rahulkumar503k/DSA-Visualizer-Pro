package ui.theme;

import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * Manages the application's current theme.
 * Allows components to register for theme change notifications to dynamically repaint themselves.
 */
public class ThemeManager {
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    
    // Current application theme, loaded from preferences or default to DARK
    private static Theme currentTheme;
    
    static {
        String savedTheme = prefs.get("theme", Theme.DARK.name());
        try {
            currentTheme = Theme.valueOf(savedTheme);
        } catch (Exception e) {
            currentTheme = Theme.DARK;
        }
    }
    
    // List of listeners notified when the theme changes
    private static final List<ThemeChangeListener> listeners = new ArrayList<>();

    /**
     * Interface to receive notifications when the theme changes.
     */
    @FunctionalInterface
    public interface ThemeChangeListener {
        /**
         * Called when the active application theme is updated.
         *
         * @param newTheme The newly set active theme.
         */
        void onThemeChanged(Theme newTheme);
    }

    // Private constructor to prevent instantiation
    private ThemeManager() {}

    /**
     * Gets the currently active theme.
     *
     * @return The active Theme enum instance.
     */
    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Sets the active theme and notifies all registered listeners.
     *
     * @param theme The new theme to apply.
     */
    public static void setTheme(Theme theme) {
        if (theme == null || theme == currentTheme) {
            return;
        }
        currentTheme = theme;
        try {
            prefs.put("theme", theme.name());
        } catch (Exception e) {
            // Silence preferences saving exceptions
        }
        notifyListeners();
    }


    /**
     * Toggles between Dark and Light themes.
     */
    public static void toggleTheme() {
        if (currentTheme == Theme.DARK) {
            setTheme(Theme.LIGHT);
        } else {
            setTheme(Theme.DARK);
        }
    }

    /**
     * Registers a listener to be notified of theme updates.
     *
     * @param listener The listener to add.
     */
    public static synchronized void addThemeChangeListener(ThemeChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
            // Immediately trigger once to ensure the component is initialized with the current theme state
            listener.onThemeChanged(currentTheme);
        }
    }

    /**
     * Unregisters a theme change listener.
     *
     * @param listener The listener to remove.
     */
    public static synchronized void removeThemeChangeListener(ThemeChangeListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifies all registered listeners of a theme change.
     */
    private static synchronized void notifyListeners() {
        for (ThemeChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onThemeChanged(currentTheme);
            } catch (Exception e) {
                e.printStackTrace(); // Keep running even if one listener throws an error
            }
        }
    }

    /**
     * Helper to apply theme colors automatically to a standard panel.
     */
    public static void applyThemeToPanel(javax.swing.JPanel panel) {
        addThemeChangeListener(theme -> {
            panel.setBackground(theme.background);
            panel.setForeground(theme.textPrimary);
        });
    }

    /**
     * Helper to apply theme colors automatically to a standard label.
     */
    public static void applyThemeToLabel(javax.swing.JLabel label) {
        addThemeChangeListener(theme -> {
            label.setForeground(theme.textPrimary);
            label.setFont(theme.bodyFont);
        });
    }
}

