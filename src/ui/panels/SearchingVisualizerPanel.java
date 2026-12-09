package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Random;

import model.AlgorithmState;
import animation.AnimationController;
import algorithms.searching.*;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import ui.components.ModernSliderUI;

/**
 * Interactive visualization panel for searching algorithms.
 * Renders data as a horizontal row of indexed value cards,
 * allowing users to trace Linear and Binary search pathways.
 */
public class SearchingVisualizerPanel extends VisualizerPanel implements SearchVisualizerController {

    private final AnimationController animator;
    
    // Core data representations
    private int[] data;
    private final int arraySize = 20; // Fixed size to ensure numbers fit nicely in boxes
    private int searchTarget = 42;
    
    // Visual indicators
    private volatile int compareIdx = -1;
    private volatile int activeLow = -1;
    private volatile int activeHigh = -1;
    private volatile int successIdx = -1;

    // Supported Searching algorithms
    private final SearchAlgorithm[] algorithms = {
        new LinearSearch(),
        new BinarySearch()
    };
    
    // GUI Controls
    private JComboBox<String> algoSelector;
    private JTextField targetInputField;
    private JSlider speedSlider;
    private ModernButton playButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;
    private ModernButton generateButton;

    /**
     * Constructs the searching workspace panel.
     */
    public SearchingVisualizerPanel() {
        super(new AlgorithmState());
        
        // Show relevant statistics columns
        this.showComparisons = true;
        this.showSwaps = false; // Search has no swaps
        this.showOperations = true; // Use operations to show other details if needed

        animator = new AnimationController();
        animator.setStepCallback(this::repaint);
        animator.addStateListener(this::onAnimatorStateChanged);

        // Populate controls in the toolbar top layout
        initializeControls();
        
        // Initialize data array
        generateRandomData();

        // Register theme listeners
        ThemeManager.addThemeChangeListener(this::applyTheme);

        // Update default sidebar explanation text
        updateActiveAlgorithmDetails();
    }

    private void initializeControls() {
        // Algorithm Dropdown Selector
        String[] algoNames = new String[algorithms.length];
        for (int i = 0; i < algorithms.length; i++) {
            algoNames[i] = algorithms[i].getName();
        }
        algoSelector = new JComboBox<>(algoNames);
        algoSelector.setPreferredSize(new Dimension(140, 36));
        algoSelector.addActionListener(e -> {
            adjustDataForSelectedAlgorithm();
            updateActiveAlgorithmDetails();
        });
        controlBar.add(algoSelector);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        // Generate Random Data Button
        generateButton = new ModernButton("", ModernButton.Style.SECONDARY);
        generateButton.setIcon(new VectorIcon(VectorIcon.Type.GENERATE, 16));
        generateButton.setToolTipText("Generate Random Data");
        generateButton.setPreferredSize(new Dimension(40, 36));
        generateButton.addActionListener(e -> generateRandomData());
        controlBar.add(generateButton);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        // Target Input Field & Label
        JLabel targetLabel = new JLabel("Target: ");
        controlBar.add(targetLabel);

        targetInputField = new JTextField("42");
        targetInputField.setPreferredSize(new Dimension(50, 36));
        targetInputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(targetInputField);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        // Speed Slider Label
        JLabel speedLabel = new JLabel("Delay: ");
        controlBar.add(speedLabel);

        speedSlider = new JSlider(JSlider.HORIZONTAL, 10, 800, animator.getDelay());
        speedSlider.setUI(new ModernSliderUI(speedSlider));
        speedSlider.setPreferredSize(new Dimension(100, 36));
        speedSlider.addChangeListener(e -> animator.setDelay(speedSlider.getValue()));
        controlBar.add(speedSlider);
        controlBar.add(Box.createRigidArea(new Dimension(24, 0)));

        // Control playback buttons
        playButton = new ModernButton("Search");
        playButton.setIcon(new VectorIcon(VectorIcon.Type.SEARCH, 14, Color.WHITE));
        playButton.addActionListener(e -> {
            if (animator.isPaused()) {
                animator.resume();
            } else {
                startSearching();
            }
        });
        controlBar.add(playButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        pauseButton = new ModernButton("Pause", ModernButton.Style.SECONDARY);
        pauseButton.setIcon(new VectorIcon(VectorIcon.Type.PAUSE, 14));
        pauseButton.addActionListener(e -> animator.pause());
        controlBar.add(pauseButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        stepButton = new ModernButton("Step", ModernButton.Style.SECONDARY);
        stepButton.setIcon(new VectorIcon(VectorIcon.Type.STEP, 14));
        stepButton.addActionListener(e -> animator.step());
        controlBar.add(stepButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        resetButton = new ModernButton("Reset", ModernButton.Style.SECONDARY);
        resetButton.setIcon(new VectorIcon(VectorIcon.Type.RESET, 14));
        resetButton.addActionListener(e -> resetSearchingState());
        controlBar.add(resetButton);

        // Enforce font changes on control labels
        ThemeManager.addThemeChangeListener(t -> {
            targetLabel.setFont(t.bodyFont);
            targetLabel.setForeground(t.textSecondary);
            speedLabel.setFont(t.bodyFont);
            speedLabel.setForeground(t.textSecondary);
            algoSelector.setFont(t.bodyFont);
            targetInputField.setFont(t.bodyFont);
        });
    }

    private void generateRandomData() {
        data = new int[arraySize];
        
        Random rand = new Random();
        for (int i = 0; i < arraySize; i++) {
            data[i] = rand.nextInt(90) + 10; // Generate values 10 to 99
        }

        // Apply sort if currently using Binary Search
        adjustDataForSelectedAlgorithm();

        // Select a random value from the array as default target search
        searchTarget = data[rand.nextInt(data.length)];
        targetInputField.setText(String.valueOf(searchTarget));

        clearHighlights();
        state.reset();
        repaint();
    }

    private void adjustDataForSelectedAlgorithm() {
        if (data == null) return;
        int selectedIndex = algoSelector.getSelectedIndex();
        if (selectedIndex == 1) { // Binary Search index
            Arrays.sort(data);
        }
        repaint();
    }

    private void startSearching() {
        // Parse target value safely
        try {
            searchTarget = Integer.parseInt(targetInputField.getText().trim());
        } catch (NumberFormatException e) {
            state.setStatusMessage("Error: Invalid target integer!");
            repaint();
            return;
        }

        int selectedIndex = algoSelector.getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= algorithms.length) return;

        SearchAlgorithm searcher = algorithms[selectedIndex];

        state.reset();
        state.startTimer();
        state.setOperations(searchTarget); // Reusing operations count metric to display the search target in stats box!
        bottomDetails.clearLog();

        // Execute background thread
        animator.start(() -> {
            try {
                searcher.search(data, searchTarget, this);
            } catch (InterruptedException e) {
                // Search terminated or reset
            }
        });
    }

    private void resetSearchingState() {
        animator.stop();
        clearHighlights();
        state.reset();
        bottomDetails.clearLog();
        repaint();
    }

    private void updateActiveAlgorithmDetails() {
        int index = algoSelector.getSelectedIndex();
        if (index >= 0 && index < algorithms.length) {
            SearchAlgorithm active = algorithms[index];
            updateAlgorithmDetails(
                active.getName(),
                active.getExplanationHtml(),
                active.getPseudoCode(),
                active.getBestTime(),
                active.getAverageTime(),
                active.getWorstTime(),
                active.getSpaceComplexity(),
                active.getDifficulty(),
                active.getStability(),
                active.getInPlace(),
                active.getJavaCode()
            );
        }
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            algoSelector.setEnabled(!running);
            targetInputField.setEditable(!running);
            generateButton.setEnabled(!running);

            if (running) {
                if (paused) {
                    playButton.setText("Resume");
                    playButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
                    playButton.setEnabled(true);
                    pauseButton.setEnabled(false);
                    stepButton.setEnabled(true);
                    state.pauseTimer();
                } else {
                    playButton.setText("Searching");
                    playButton.setIcon(new VectorIcon(VectorIcon.Type.SEARCH, 14, Color.WHITE));
                    playButton.setEnabled(false);
                    pauseButton.setEnabled(true);
                    stepButton.setEnabled(false);
                    state.resumeTimer();
                }
                resetButton.setEnabled(true);
            } else {
                playButton.setText("Search");
                playButton.setIcon(new VectorIcon(VectorIcon.Type.SEARCH, 14, Color.WHITE));
                playButton.setEnabled(true);
                pauseButton.setEnabled(false);
                stepButton.setEnabled(false);
                resetButton.setEnabled(false);
            }
        });
    }

    private void applyTheme(Theme theme) {
        setBackground(theme.background);
        repaint();
    }

    // ----------------------------------------------------
    // SearchVisualizerController Interface Implementation
    // ----------------------------------------------------

    @Override
    public void highlightCompare(int index) {
        this.compareIdx = index;
    }

    @Override
    public void highlightSearchRange(int low, int high) {
        this.activeLow = low;
        this.activeHigh = high;
    }

    @Override
    public void highlightSuccess(int index) {
        this.successIdx = index;
    }

    @Override
    public void clearHighlights() {
        this.compareIdx = -1;
        this.activeLow = -1;
        this.activeHigh = -1;
        this.successIdx = -1;
    }

    @Override
    public void step() throws InterruptedException {
        repaint();
        animator.checkPauseAndDelay();
    }

    @Override
    public void incrementComparisons() {
        state.incrementComparisons();
    }

    @Override
    public void setStatus(String message) {
        state.setStatusMessage(message);
        javax.swing.SwingUtilities.invokeLater(() -> logStep(message));
    }

    @Override
    public void highlightLine(int line) {
        javax.swing.SwingUtilities.invokeLater(() -> super.highlightLine(line));
    }

    // ----------------------------------------------------
    // Painting / Canvas Rendering
    // ----------------------------------------------------

    @Override
    protected void paintVisualizer(Graphics2D g2, int w, int h) {
        if (data == null || data.length == 0) return;

        Theme theme = ThemeManager.getCurrentTheme();

        // Canvas container card
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        // Calculate box metrics
        int boxSize = Math.min(42, (w - 60) / data.length);
        int gap = 6;
        int totalWidth = data.length * (boxSize + gap) - gap;
        int startX = (w - totalWidth) / 2;
        int startY = h / 2 - boxSize / 2;

        // Draw each sequence card box
        for (int i = 0; i < data.length; i++) {
            int bx = startX + i * (boxSize + gap);
            int by = startY;

            RoundRectangle2D.Double cardRect = new RoundRectangle2D.Double(bx, by, boxSize, boxSize, 8, 8);

            // Determine if this element is active in search bounds
            boolean isOutOfRange = (activeLow != -1 && activeHigh != -1) && (i < activeLow || i > activeHigh);

            Color cardBg;
            Color cardText;
            Color cardBorder = theme.border;

            if (i == successIdx) {
                cardBg = theme.success; // Emerald green on match
                cardText = Color.WHITE;
                RenderUtils.drawGlow(g2, cardRect, theme.success, 6);
            } else if (i == compareIdx) {
                cardBg = theme.warning; // Amber on comparison scan
                cardText = Color.WHITE;
                RenderUtils.drawGlow(g2, cardRect, theme.warning, 6);
            } else if (isOutOfRange) {
                // Dim out of range items
                cardBg = new Color(theme.border.getRed(), theme.border.getGreen(), theme.border.getBlue(), 60);
                cardText = theme.textSecondary;
            } else {
                cardBg = theme.surface.brighter();
                cardText = theme.textPrimary;
                
                // Draw pivot outline (for binary search mid-point indicator)
                if (i == (activeLow + (activeHigh - activeLow) / 2) && activeLow != -1 && i != compareIdx) {
                    cardBorder = theme.info;
                }
            }

            // Fill card body
            g2.setColor(cardBg);
            g2.fill(cardRect);

            // Draw card outline
            g2.setColor(cardBorder);
            g2.setStroke(new java.awt.BasicStroke(cardBorder == theme.info ? 2.0f : 1.0f));
            g2.draw(cardRect);

            // Draw Value inside card center
            g2.setFont(theme.headerFont.deriveFont(12f));
            g2.setColor(cardText);
            String valStr = String.valueOf(data[i]);
            int textW = g2.getFontMetrics().stringWidth(valStr);
            int textH = g2.getFontMetrics().getAscent();
            g2.drawString(valStr, bx + (boxSize - textW) / 2, by + (boxSize + textH) / 2 - 2);

            // Draw Index Number above card
            g2.setFont(theme.bodyFont.deriveFont(10f));
            g2.setColor(theme.textSecondary);
            String idxStr = String.valueOf(i);
            int idxW = g2.getFontMetrics().stringWidth(idxStr);
            g2.drawString(idxStr, bx + (boxSize - idxW) / 2, by - 8);
        }

        // Draw targets visual reference info in canvas bottom area
        g2.setFont(theme.bodyFont.deriveFont(13f));
        g2.setColor(theme.textPrimary);
        String targetMsg = "Target Search Key: " + searchTarget;
        int msgW = g2.getFontMetrics().stringWidth(targetMsg);
        g2.drawString(targetMsg, (w - msgW) / 2, startY + boxSize + 48);
    }
}
