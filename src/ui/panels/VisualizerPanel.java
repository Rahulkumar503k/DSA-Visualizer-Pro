package ui.panels;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JSplitPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Component;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.JavaCodeViewer;
import ui.components.BottomDetailsPanel;
import ui.components.ModernCard;
import model.AlgorithmState;

/**
 * Base Abstract View for all visualizers.
 * Houses the custom graphics canvas, control bar container,
 * Java Code Viewer (right), and Bottom Details Panel (bottom).
 */
public abstract class VisualizerPanel extends JPanel {

    protected final AlgorithmState state;
    protected final JPanel canvas;
    protected final JPanel controlBar;
    
    // Modern components representing the Right and Bottom panels
    protected final JavaCodeViewer codeViewer;
    protected final BottomDetailsPanel bottomDetails;

    // Controls for visual overlays
    protected boolean showComparisons = false;
    protected boolean showSwaps = false;
    protected boolean showOperations = true;

    /**
     * Constructs a base VisualizerPanel.
     *
     * @param state The model containing algorithm metrics.
     */
    public VisualizerPanel(AlgorithmState state) {
        this.state = state;
        
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setOpaque(false);

        // 1. Control Bar Panel (North)
        controlBar = new JPanel();
        controlBar.setLayout(new BoxLayout(controlBar, BoxLayout.X_AXIS));
        controlBar.setOpaque(false);
        controlBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(controlBar, BorderLayout.NORTH);

        // 2. Central Graphics Canvas Panel (Center Left)
        canvas = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                
                // Invoke subclass painting implementation
                paintVisualizer(g2, getWidth(), getHeight());
                
                // Draw floating statistics overlay
                drawStatsOverlay(g2);
                
                g2.dispose();
            }
        };
        canvas.setOpaque(false);

        // Create Java Code Viewer
        codeViewer = new JavaCodeViewer();
        codeViewer.setPreferredSize(new Dimension(360, 0));

        // Center splitpane holding canvas and code viewer
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvas, codeViewer);
        centerSplit.setOpaque(false);
        centerSplit.setBorder(null);
        centerSplit.setResizeWeight(0.65); // 65% space for canvas, 35% for code viewer
        centerSplit.setDividerSize(8);
        add(centerSplit, BorderLayout.CENTER);

        // 3. Bottom Details Panel (South)
        bottomDetails = new BottomDetailsPanel();
        add(bottomDetails, BorderLayout.SOUTH);

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    /**
     * Updates details on bottom details panel and code viewer.
     */
    public void updateAlgorithmDetails(String name, String description, String pseudoCode, 
                                       String best, String avg, String worst, String space, 
                                       String difficulty, String stability, String inPlace, String javaCode) {
        bottomDetails.updateMetrics(best, avg, worst, space, difficulty, stability, inPlace);
        bottomDetails.setDetails(description, pseudoCode);
        codeViewer.setCode(javaCode);
        repaint();
    }

    /**
     * Highlights the executing line of code.
     *
     * @param lineNumber 1-indexed line number.
     */
    public void highlightLine(int lineNumber) {
        codeViewer.highlightLine(lineNumber);
    }

    /**
     * Logs a dry-run step message.
     */
    public void logStep(String message) {
        bottomDetails.logStep(message);
        state.setStatusMessage(message);
    }

    /**
     * Compatibility method to support existing calls without breaking compilation immediately.
     */
    public void updateDetails(String explanationHtml, String complexityHtml) {
        // Fallback placeholder logic
        bottomDetails.setDetails(explanationHtml.replaceAll("<[^>]*>", ""), "");
        bottomDetails.updateMetrics("O(1)", "O(n)", "O(n^2)", "O(1)", "Medium", "Stable", "Yes");
    }

    private void applyTheme(Theme theme) {
        repaint();
    }

    /**
     * Paint callback method for visualizer subclasses.
     *
     * @param g2d The graphics context.
     * @param w   Width of the canvas.
     * @param h   Height of the canvas.
     */
    protected abstract void paintVisualizer(Graphics2D g2d, int w, int h);

    /**
     * Renders a modern floating card directly overlaying the canvas containing statistics.
     */
    private void drawStatsOverlay(Graphics2D g2d) {
        Theme theme = ThemeManager.getCurrentTheme();
        
        int boxWidth = 200;
        int rowHeight = 22;
        int activeRows = 1 + (showComparisons ? 1 : 0) + (showSwaps ? 1 : 0) + (showOperations ? 1 : 0);
        int boxHeight = 24 + (activeRows * rowHeight);

        int padding = 15;
        int bx = padding;
        int by = padding;

        // Draw ambient rounded overlay panel
        RenderUtils.drawRoundedCard(g2d, bx, by, boxWidth, boxHeight, 12, theme.surface, 4);

        g2d.setColor(theme.accent);
        g2d.setFont(theme.headerFont.deriveFont(12f));
        g2d.drawString("METRICS", bx + 12, by + 20);

        g2d.setFont(theme.bodyFont.deriveFont(12f));
        int currY = by + 40;

        // Draw Execution Time (always present)
        g2d.setColor(theme.textSecondary);
        g2d.drawString("Time Elapsed:", bx + 12, currY);
        g2d.setColor(theme.textPrimary);
        g2d.drawString(state.getElapsedTimeMs() + " ms", bx + 120, currY);
        currY += rowHeight;

        if (showComparisons) {
            g2d.setColor(theme.textSecondary);
            g2d.drawString("Comparisons:", bx + 12, currY);
            g2d.setColor(theme.textPrimary);
            g2d.drawString(String.valueOf(state.getComparisons()), bx + 120, currY);
            currY += rowHeight;
        }

        if (showSwaps) {
            g2d.setColor(theme.textSecondary);
            g2d.drawString("Swaps / Swipes:", bx + 12, currY);
            g2d.setColor(theme.textPrimary);
            g2d.drawString(String.valueOf(state.getSwaps()), bx + 120, currY);
            currY += rowHeight;
        }

        if (showOperations) {
            g2d.setColor(theme.textSecondary);
            g2d.drawString("Operations:", bx + 12, currY);
            g2d.setColor(theme.textPrimary);
            g2d.drawString(String.valueOf(state.getOperations()), bx + 120, currY);
        }
    }
}
