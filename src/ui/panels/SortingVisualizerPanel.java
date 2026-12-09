package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Random;

import model.AlgorithmState;
import animation.AnimationController;
import algorithms.sorting.*;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import ui.components.ModernSliderUI;

/**
 * Interactive visualization panel for sorting algorithms.
 * Renders data as vertical columns and controls execution thread parameters.
 */
public class SortingVisualizerPanel extends VisualizerPanel implements SortVisualizerController {

    private final AnimationController animator;
    
    // Core data representations
    private int[] data;
    private boolean[] isSorted;
    private int arraySize = 40;
    
    // Visual indicators
    private volatile int compareIdx1 = -1;
    private volatile int compareIdx2 = -1;
    private volatile int swapIdx1 = -1;
    private volatile int swapIdx2 = -1;
    private volatile int pivotIdx = -1;

    // Supported Sorting algorithms
    private final SortAlgorithm[] algorithms = {
        new BubbleSort(),
        new SelectionSort(),
        new InsertionSort(),
        new MergeSort(),
        new QuickSort(),
        new HeapSort()
    };
    
    // GUI Controls
    private JComboBox<String> algoSelector;
    private JSlider sizeSlider;
    private JSlider speedSlider;
    private ModernButton playButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;
    private ModernButton generateButton;

    /**
     * Constructs the sorting workspace panel.
     */
    public SortingVisualizerPanel() {
        super(new AlgorithmState());
        
        // Show all statistics columns in the overlay card
        this.showComparisons = true;
        this.showSwaps = true;
        this.showOperations = false; // Swaps and comparisons are sufficient for sorting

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
        algoSelector.addActionListener(e -> updateActiveAlgorithmDetails());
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

        // Array Size Slider Label
        JLabel sizeLabel = new JLabel("Size: ");
        controlBar.add(sizeLabel);

        sizeSlider = new JSlider(JSlider.HORIZONTAL, 10, 120, arraySize);
        sizeSlider.setUI(new ModernSliderUI(sizeSlider));
        sizeSlider.setPreferredSize(new Dimension(100, 36));
        sizeSlider.addChangeListener(e -> {
            if (!sizeSlider.getValueIsAdjusting() && !animator.isRunning()) {
                arraySize = sizeSlider.getValue();
                generateRandomData();
            }
        });
        controlBar.add(sizeSlider);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        // Speed Slider Label
        JLabel speedLabel = new JLabel("Delay: ");
        controlBar.add(speedLabel);

        // Maps delay inversely: 500ms (slow) down to 5ms (fast)
        speedSlider = new JSlider(JSlider.HORIZONTAL, 5, 500, animator.getDelay());
        speedSlider.setUI(new ModernSliderUI(speedSlider));
        speedSlider.setPreferredSize(new Dimension(100, 36));
        speedSlider.addChangeListener(e -> animator.setDelay(speedSlider.getValue()));
        controlBar.add(speedSlider);
        controlBar.add(Box.createRigidArea(new Dimension(24, 0)));

        // Control playback buttons
        playButton = new ModernButton("Sort");
        playButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
        playButton.addActionListener(e -> {
            if (animator.isPaused()) {
                animator.resume();
            } else {
                startSorting();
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
        resetButton.addActionListener(e -> resetSortingState());
        controlBar.add(resetButton);

        // Enforce font changes on control labels
        ThemeManager.addThemeChangeListener(t -> {
            sizeLabel.setFont(t.bodyFont);
            sizeLabel.setForeground(t.textSecondary);
            speedLabel.setFont(t.bodyFont);
            speedLabel.setForeground(t.textSecondary);
            algoSelector.setFont(t.bodyFont);
        });
    }

    private void generateRandomData() {
        data = new int[arraySize];
        isSorted = new boolean[arraySize];
        
        Random rand = new Random();
        for (int i = 0; i < arraySize; i++) {
            // Generate heights ranging from 5 to 100
            data[i] = rand.nextInt(95) + 5;
        }

        clearHighlights();
        state.reset();
        repaint();
    }

    private void startSorting() {
        int selectedIndex = algoSelector.getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= algorithms.length) return;

        SortAlgorithm sorter = algorithms[selectedIndex];

        state.reset();
        state.startTimer();
        bottomDetails.clearLog();
        
        // Execute background sorting thread
        animator.start(() -> {
            try {
                sorter.sort(data, this);
            } catch (InterruptedException e) {
                // Sorting halted or reset
            }
        });
    }

    private void resetSortingState() {
        animator.stop();
        generateRandomData();
        bottomDetails.clearLog();
    }

    private void updateActiveAlgorithmDetails() {
        int index = algoSelector.getSelectedIndex();
        if (index >= 0 && index < algorithms.length) {
            SortAlgorithm active = algorithms[index];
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
        // Safe updates on the Swing Event Dispatch Thread (EDT)
        javax.swing.SwingUtilities.invokeLater(() -> {
            algoSelector.setEnabled(!running);
            sizeSlider.setEnabled(!running);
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
                    playButton.setText("Sorting");
                    playButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
                    playButton.setEnabled(false);
                    pauseButton.setEnabled(true);
                    stepButton.setEnabled(false);
                    state.resumeTimer();
                }
                resetButton.setEnabled(true);
            } else {
                playButton.setText("Sort");
                playButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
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
    // SortVisualizerController Interface Implementation
    // ----------------------------------------------------

    @Override
    public void highlightCompare(int i, int j) {
        this.compareIdx1 = i;
        this.compareIdx2 = j;
    }

    @Override
    public void highlightSwap(int i, int j) {
        this.swapIdx1 = i;
        this.swapIdx2 = j;
    }

    @Override
    public void highlightPivot(int pivot) {
        this.pivotIdx = pivot;
    }

    @Override
    public void markSorted(int index, boolean sorted) {
        if (index >= 0 && index < isSorted.length) {
            isSorted[index] = sorted;
        }
    }

    @Override
    public void clearHighlights() {
        this.compareIdx1 = -1;
        this.compareIdx2 = -1;
        this.swapIdx1 = -1;
        this.swapIdx2 = -1;
        this.pivotIdx = -1;
    }

    @Override
    public void step() throws InterruptedException {
        // Redraw canvas with new highlighted values
        repaint();
        animator.checkPauseAndDelay();
    }

    @Override
    public void incrementComparisons() {
        state.incrementComparisons();
    }

    @Override
    public void incrementSwaps() {
        state.incrementSwaps();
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

        // Draw ambient card background for visualizer workspace
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        // Dimensions of the array bars
        double marginX = 24;
        double marginY = 24;
        
        // Reserve top area spacing so bars don't overlap the floating stats card
        double topSpacer = 80;
        
        double drawW = w - (2 * marginX);
        double drawH = h - (marginY + topSpacer);

        double barW = drawW / data.length;

        // Find max element height to scale appropriately
        int maxVal = 5;
        for (int val : data) {
            if (val > maxVal) maxVal = val;
        }

        // Draw each array bar
        for (int i = 0; i < data.length; i++) {
            double barH = (double) data[i] / maxVal * drawH;
            
            double x = marginX + (i * barW);
            double y = h - marginY - barH;

            // Select bar color based on active highlight index
            Color barColor;
            if (i == swapIdx1 || i == swapIdx2) {
                barColor = theme.danger; // Red for swaps
            } else if (i == compareIdx1 || i == compareIdx2) {
                barColor = theme.warning; // Amber for comparisons
            } else if (i == pivotIdx) {
                barColor = theme.info; // Cyan for pivots
            } else if (isSorted[i]) {
                barColor = theme.success; // Emerald for sorted elements
            } else {
                // Soft indigo fill for base unsorted array columns
                barColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 180);
            }

            g2.setColor(barColor);
            g2.fillRect((int) x + 1, (int) y, (int) barW - 2, (int) barH);

            g2.setColor(new Color(0, 0, 0, 30));
            g2.drawRect((int) x + 1, (int) y, (int) barW - 2, (int) barH);
        }
    }
}
