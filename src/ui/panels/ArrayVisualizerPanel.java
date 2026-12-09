package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JSlider;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

import model.AlgorithmState;
import animation.AnimationController;
import algorithms.array.ArrayModel;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import ui.components.ModernSliderUI;

/**
 * Interactive visualization panel for standard Array operations.
 */
public class ArrayVisualizerPanel extends VisualizerPanel {

    private final ArrayModel model;
    private final AnimationController animator;

    // Controls
    private JComboBox<String> opSelector;
    private JTextField indexInputField;
    private JTextField valueInputField;
    private JSlider speedSlider;
    
    private ModernButton runButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;

    // Visual indicators
    private volatile int compareIdx = -1;
    private volatile int updateIdx = -1;
    private volatile int swapIdx1 = -1;
    private volatile int swapIdx2 = -1;
    
    // For Min/Max/Sum pointers
    private volatile int tempMaxIdx = -1;
    private volatile int tempMinIdx = -1;
    private volatile int runningSum = 0;
    private volatile int tempVal = -1; // Floating temp holder (e.g. temp in rotation)
    
    private final int defaultCapacity = 12;

    public ArrayVisualizerPanel() {
        super(new AlgorithmState());
        this.model = new ArrayModel(defaultCapacity);
        
        this.showComparisons = true;
        this.showSwaps = true;
        this.showOperations = true; // Use operations for current array size

        this.animator = new AnimationController();
        this.animator.setStepCallback(this::repaint);
        this.animator.addStateListener(this::onAnimatorStateChanged);

        // Pre-fill with a few elements
        model.setSize(6);
        model.rawSet(0, 24);
        model.rawSet(1, 45);
        model.rawSet(2, 88);
        model.rawSet(3, 12);
        model.rawSet(4, 56);
        model.rawSet(5, 33);
        state.setOperations(6);

        initializeControls();
        updateActiveAlgorithmDetails();
    }

    private void initializeControls() {
        opSelector = new JComboBox<>(new String[]{
            "Insert at Index", "Delete at Index", "Update Element", "Search Element", 
            "Reverse Array", "Rotate Left", "Rotate Right", "Find Maximum", 
            "Find Minimum", "Sum of Elements", "Create Array", "Randomize Array", "Manual Input"
        });
        opSelector.setPreferredSize(new Dimension(140, 36));
        opSelector.addActionListener(e -> updateActiveAlgorithmDetails());
        controlBar.add(opSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel idxLabel = new JLabel("Idx: ");
        controlBar.add(idxLabel);
        indexInputField = new JTextField("2");
        indexInputField.setPreferredSize(new Dimension(35, 36));
        indexInputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(indexInputField);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        JLabel valLabel = new JLabel("Val: ");
        controlBar.add(valLabel);
        valueInputField = new JTextField("99");
        valueInputField.setPreferredSize(new Dimension(70, 36));
        valueInputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(valueInputField);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel speedLabel = new JLabel("Delay: ");
        controlBar.add(speedLabel);
        speedSlider = new JSlider(JSlider.HORIZONTAL, 10, 800, animator.getDelay());
        speedSlider.setUI(new ModernSliderUI(speedSlider));
        speedSlider.setPreferredSize(new Dimension(90, 36));
        speedSlider.addChangeListener(e -> animator.setDelay(speedSlider.getValue()));
        controlBar.add(speedSlider);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        runButton = new ModernButton("Run");
        runButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
        runButton.addActionListener(e -> startOperation());
        controlBar.add(runButton);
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
        resetButton.addActionListener(e -> resetArrayState());
        controlBar.add(resetButton);

        ThemeManager.addThemeChangeListener(t -> {
            idxLabel.setFont(t.bodyFont);
            idxLabel.setForeground(t.textSecondary);
            valLabel.setFont(t.bodyFont);
            valLabel.setForeground(t.textSecondary);
            speedLabel.setFont(t.bodyFont);
            speedLabel.setForeground(t.textSecondary);
            opSelector.setFont(t.bodyFont);
            indexInputField.setFont(t.bodyFont);
            valueInputField.setFont(t.bodyFont);
        });
    }

    private void startOperation() {
        if (animator.isPaused()) {
            animator.resume();
            return;
        }

        String op = (String) opSelector.getSelectedItem();
        if (op == null) return;

        bottomDetails.clearLog();
        clearPointers();
        state.startTimer();

        animator.start(() -> {
            try {
                switch (op) {
                    case "Insert at Index":
                        runInsert();
                        break;
                    case "Delete at Index":
                        runDelete();
                        break;
                    case "Update Element":
                        runUpdate();
                        break;
                    case "Search Element":
                        runSearch();
                        break;
                    case "Reverse Array":
                        runReverse();
                        break;
                    case "Rotate Left":
                        runRotateLeft();
                        break;
                    case "Rotate Right":
                        runRotateRight();
                        break;
                    case "Find Maximum":
                        runFindMax();
                        break;
                    case "Find Minimum":
                        runFindMin();
                        break;
                    case "Sum of Elements":
                        runSum();
                        break;
                    case "Create Array":
                        runCreate();
                        break;
                    case "Randomize Array":
                        runRandomize();
                        break;
                    case "Manual Input":
                        runManual();
                        break;
                }
            } catch (InterruptedException e) {
                // Stopped/Interrupted
            } finally {
                clearPointers();
            }
        });
    }

    private int getIndexInput() {
        try {
            return Integer.parseInt(indexInputField.getText().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private int getValueInput() {
        try {
            return Integer.parseInt(valueInputField.getText().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private void runInsert() throws InterruptedException {
        int idx = getIndexInput();
        int val = getValueInput();
        int size = model.getSize();

        if (idx < 0 || idx > size || size >= model.getCapacity()) {
            logStep("Error: Invalid insertion index (" + idx + ") or array is full!");
            return;
        }

        logStep("Inserting " + val + " at index " + idx + ". Shifting elements to the right first.");
        highlightLine(1);
        animator.checkPauseAndDelay();

        for (int i = size - 1; i >= idx; i--) {
            highlightLine(2);
            compareIdx = i;
            logStep("Shifting value " + model.rawGet(i) + " from index " + i + " to index " + (i + 1));
            animator.checkPauseAndDelay();
            
            highlightLine(3);
            model.rawSet(i + 1, model.rawGet(i));
            updateIdx = i + 1;
            state.incrementSwaps();
            animator.checkPauseAndDelay();
        }

        logStep("Placing value " + val + " into target index " + idx);
        highlightLine(5);
        model.rawSet(idx, val);
        updateIdx = idx;
        model.setSize(size + 1);
        animator.checkPauseAndDelay();

        logStep("Insertion complete. New size: " + model.getSize());
        highlightLine(6);
        animator.checkPauseAndDelay();
    }

    private void runDelete() throws InterruptedException {
        int idx = getIndexInput();
        int size = model.getSize();

        if (idx < 0 || idx >= size || size == 0) {
            logStep("Error: Invalid deletion index (" + idx + ") or array is empty!");
            return;
        }

        logStep("Deleting element at index " + idx + ". Shifting elements to the left to fill gap.");
        highlightLine(1);
        animator.checkPauseAndDelay();

        for (int i = idx; i < size - 1; i++) {
            highlightLine(2);
            compareIdx = i + 1;
            logStep("Shifting value " + model.rawGet(i + 1) + " from index " + (i + 1) + " to index " + i);
            animator.checkPauseAndDelay();
            
            highlightLine(3);
            model.rawSet(i, model.rawGet(i + 1));
            updateIdx = i;
            state.incrementSwaps();
            animator.checkPauseAndDelay();
        }

        logStep("Clearing duplicate tail element at index " + (size - 1) + " and reducing size.");
        highlightLine(5);
        model.rawSet(size - 1, 0);
        model.setSize(size - 1);
        animator.checkPauseAndDelay();

        logStep("Deletion complete.");
    }

    private void runUpdate() throws InterruptedException {
        int idx = getIndexInput();
        int val = getValueInput();
        
        if (idx < 0 || idx >= model.getSize()) {
            logStep("Error: Update index " + idx + " out of bounds!");
            return;
        }

        logStep("Updating value at index " + idx + " to " + val);
        highlightLine(2);
        model.set(idx, val);
        updateIdx = idx;
        animator.checkPauseAndDelay();

        logStep("Update complete.");
    }

    private void runSearch() throws InterruptedException {
        int val = getValueInput();
        logStep("Searching for target key: " + val);
        highlightLine(1);
        animator.checkPauseAndDelay();

        for (int i = 0; i < model.getSize(); i++) {
            highlightLine(2);
            compareIdx = i;
            logStep("Comparing index " + i + " (Value: " + model.get(i) + ") with target " + val);
            state.incrementComparisons();
            animator.checkPauseAndDelay();

            if (model.get(i) == val) {
                logStep("Match found! Target " + val + " is at index " + i);
                highlightLine(3);
                updateIdx = i; // mark green success
                animator.checkPauseAndDelay();
                return;
            }
        }

        logStep("Target " + val + " not found in the array.");
        highlightLine(5);
        animator.checkPauseAndDelay();
    }

    private void runReverse() throws InterruptedException {
        int left = 0;
        int right = model.getSize() - 1;

        logStep("Reversing array. Initializing pointers left=" + left + ", right=" + right);
        highlightLine(2);
        animator.checkPauseAndDelay();

        while (left < right) {
            highlightLine(3);
            swapIdx1 = left;
            swapIdx2 = right;
            logStep("Swapping indices left=" + left + " (" + model.get(left) + ") and right=" + right + " (" + model.get(right) + ")");
            animator.checkPauseAndDelay();

            highlightLine(4);
            int temp = model.get(left);
            animator.checkPauseAndDelay();

            highlightLine(5);
            model.set(left, model.get(right));
            animator.checkPauseAndDelay();

            highlightLine(6);
            model.set(right, temp);
            state.incrementSwaps();
            animator.checkPauseAndDelay();

            highlightLine(7);
            left++;
            logStep("Incrementing left pointer to " + left);
            animator.checkPauseAndDelay();

            highlightLine(8);
            right--;
            logStep("Decrementing right pointer to " + right);
            animator.checkPauseAndDelay();
        }

        logStep("Reversal complete!");
    }

    private void runRotateLeft() throws InterruptedException {
        int size = model.getSize();
        if (size == 0) return;

        logStep("Left rotating array by 1 position. Saving head element.");
        highlightLine(2);
        tempVal = model.get(0);
        compareIdx = 0;
        animator.checkPauseAndDelay();

        for (int i = 0; i < size - 1; i++) {
            highlightLine(3);
            compareIdx = i + 1;
            logStep("Shifting index " + (i + 1) + " (" + model.get(i + 1) + ") to index " + i);
            animator.checkPauseAndDelay();
            
            highlightLine(4);
            model.rawSet(i, model.rawGet(i + 1));
            updateIdx = i;
            state.incrementSwaps();
            animator.checkPauseAndDelay();
        }

        logStep("Restoring saved head element " + tempVal + " to tail index " + (size - 1));
        highlightLine(6);
        model.rawSet(size - 1, tempVal);
        updateIdx = size - 1;
        animator.checkPauseAndDelay();

        logStep("Left rotation complete.");
    }

    private void runRotateRight() throws InterruptedException {
        int size = model.getSize();
        if (size == 0) return;

        logStep("Right rotating array by 1 position. Saving tail element.");
        highlightLine(2);
        tempVal = model.get(size - 1);
        compareIdx = size - 1;
        animator.checkPauseAndDelay();

        for (int i = size - 1; i > 0; i--) {
            highlightLine(3);
            compareIdx = i - 1;
            logStep("Shifting index " + (i - 1) + " (" + model.get(i - 1) + ") to index " + i);
            animator.checkPauseAndDelay();
            
            highlightLine(4);
            model.rawSet(i, model.rawGet(i - 1));
            updateIdx = i;
            state.incrementSwaps();
            animator.checkPauseAndDelay();
        }

        logStep("Restoring saved tail element " + tempVal + " to head index 0");
        highlightLine(6);
        model.rawSet(0, tempVal);
        updateIdx = 0;
        animator.checkPauseAndDelay();

        logStep("Right rotation complete.");
    }

    private void runFindMax() throws InterruptedException {
        int size = model.getSize();
        if (size == 0) return;

        logStep("Finding maximum element. Initializing max = index 0 (" + model.get(0) + ")");
        highlightLine(2);
        tempMaxIdx = 0;
        animator.checkPauseAndDelay();

        for (int i = 1; i < size; i++) {
            highlightLine(3);
            compareIdx = i;
            logStep("Comparing index " + i + " (" + model.get(i) + ") with current max " + model.get(tempMaxIdx));
            state.incrementComparisons();
            animator.checkPauseAndDelay();

            if (model.get(i) > model.get(tempMaxIdx)) {
                logStep("Found larger element: Updating max index to " + i);
                highlightLine(4);
                tempMaxIdx = i;
                animator.checkPauseAndDelay();
            }
        }

        logStep("Maximum element found: Value " + model.get(tempMaxIdx) + " at index " + tempMaxIdx);
        highlightLine(6);
        animator.checkPauseAndDelay();
    }

    private void runFindMin() throws InterruptedException {
        int size = model.getSize();
        if (size == 0) return;

        logStep("Finding minimum element. Initializing min = index 0 (" + model.get(0) + ")");
        highlightLine(2);
        tempMinIdx = 0;
        animator.checkPauseAndDelay();

        for (int i = 1; i < size; i++) {
            highlightLine(3);
            compareIdx = i;
            logStep("Comparing index " + i + " (" + model.get(i) + ") with current min " + model.get(tempMinIdx));
            state.incrementComparisons();
            animator.checkPauseAndDelay();

            if (model.get(i) < model.get(tempMinIdx)) {
                logStep("Found smaller element: Updating min index to " + i);
                highlightLine(4);
                tempMinIdx = i;
                animator.checkPauseAndDelay();
            }
        }

        logStep("Minimum element found: Value " + model.get(tempMinIdx) + " at index " + tempMinIdx);
        highlightLine(6);
        animator.checkPauseAndDelay();
    }

    private void runSum() throws InterruptedException {
        int size = model.getSize();
        runningSum = 0;

        logStep("Calculating sum of elements. Initializing sum = 0");
        highlightLine(2);
        animator.checkPauseAndDelay();

        for (int i = 0; i < size; i++) {
            highlightLine(3);
            compareIdx = i;
            runningSum += model.get(i);
            logStep("Adding index " + i + " (" + model.get(i) + "). Running Sum: " + runningSum);
            animator.checkPauseAndDelay();
        }

        logStep("Summation complete. Total Sum: " + runningSum);
        highlightLine(5);
        animator.checkPauseAndDelay();
    }

    private void runCreate() throws InterruptedException {
        int sz = getIndexInput();
        if (sz <= 0 || sz > model.getCapacity()) {
            logStep("Error: Creation size must be between 1 and " + model.getCapacity());
            return;
        }

        logStep("Creating new empty array of size: " + sz);
        model.clear();
        model.setSize(sz);
        state.setOperations(sz);
        animator.checkPauseAndDelay();
    }

    private void runRandomize() throws InterruptedException {
        int sz = model.getSize() == 0 ? 8 : model.getSize();
        logStep("Populating array of size " + sz + " with random values.");
        model.clear();
        model.setSize(sz);
        Random rand = new Random();
        for (int i = 0; i < sz; i++) {
            model.rawSet(i, rand.nextInt(90) + 10);
        }
        state.setOperations(sz);
        animator.checkPauseAndDelay();
    }

    private void runManual() throws InterruptedException {
        String inputStr = valueInputField.getText().trim();
        String[] tokens = inputStr.split(",");
        
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            logStep("Error: Please input manually comma separated integers in 'Val' (e.g. 10,20,30)");
            return;
        }

        int count = Math.min(tokens.length, model.getCapacity());
        logStep("Populating array manually with " + count + " elements.");
        model.clear();
        model.setSize(count);

        for (int i = 0; i < count; i++) {
            try {
                int val = Integer.parseInt(tokens[i].trim());
                model.rawSet(i, Math.max(10, Math.min(99, val)));
            } catch (Exception e) {
                model.rawSet(i, 10);
            }
        }
        state.setOperations(count);
        animator.checkPauseAndDelay();
    }

    private void clearPointers() {
        compareIdx = -1;
        updateIdx = -1;
        swapIdx1 = -1;
        swapIdx2 = -1;
        tempMaxIdx = -1;
        tempMinIdx = -1;
        tempVal = -1;
        state.setOperations(model.getSize());
        repaint();
    }

    private void resetArrayState() {
        animator.stop();
        clearPointers();
        bottomDetails.clearLog();
        state.reset();
        
        // Default seed setup
        model.clear();
        model.setSize(6);
        model.rawSet(0, 24);
        model.rawSet(1, 45);
        model.rawSet(2, 88);
        model.rawSet(3, 12);
        model.rawSet(4, 56);
        model.rawSet(5, 33);
        state.setOperations(6);

        updateActiveAlgorithmDetails();
        repaint();
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            opSelector.setEnabled(!running);
            indexInputField.setEditable(!running);
            valueInputField.setEditable(!running);

            if (running) {
                if (paused) {
                    runButton.setText("Resume");
                    runButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
                    runButton.setEnabled(true);
                    pauseButton.setEnabled(false);
                    stepButton.setEnabled(true);
                    state.pauseTimer();
                } else {
                    runButton.setText("Running");
                    runButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
                    runButton.setEnabled(false);
                    pauseButton.setEnabled(true);
                    stepButton.setEnabled(false);
                    state.resumeTimer();
                }
                resetButton.setEnabled(true);
            } else {
                runButton.setText("Run");
                runButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
                runButton.setEnabled(true);
                pauseButton.setEnabled(false);
                stepButton.setEnabled(false);
                resetButton.setEnabled(false);
            }
        });
    }

    private void updateActiveAlgorithmDetails() {
        String op = (String) opSelector.getSelectedItem();
        if (op == null) return;

        String name = op;
        String explanationHtml = "";
        String pseudoCode = "";
        String best = "O(1)";
        String avg = "O(1)";
        String worst = "O(1)";
        String space = "O(1)";
        String difficulty = "Easy";
        String stability = "N/A";
        String inPlace = "Yes";

        switch (op) {
            case "Insert at Index":
                explanationHtml = "<h3>Insert at Index</h3><p>Insifts elements to the right of index by one position to make room, then places value at index.</p>";
                pseudoCode = "procedure insert(arr, idx, val)\n  for i = size-1 down to idx\n    arr[i+1] = arr[i]\n  arr[idx] = val\n  size++\nend procedure";
                best = "O(1) <small>(at tail)</small>";
                avg = "O(n)";
                worst = "O(n) <small>(at head)</small>";
                break;
            case "Delete at Index":
                explanationHtml = "<h3>Delete at Index</h3><p>Shifts elements to the left to overwrite element at index, removing it.</p>";
                pseudoCode = "procedure delete(arr, idx)\n  for i = idx to size-2\n    arr[i] = arr[i+1]\n  size--\nend procedure";
                best = "O(1) <small>(at tail)</small>";
                avg = "O(n)";
                worst = "O(n) <small>(at head)</small>";
                break;
            case "Update Element":
                explanationHtml = "<h3>Update Element</h3><p>Replaces value of element at given index directly.</p>";
                pseudoCode = "procedure update(arr, idx, val)\n  arr[idx] = val\nend procedure";
                break;
            case "Search Element":
                explanationHtml = "<h3>Linear Search</h3><p>Checks every index sequentially to locate target value.</p>";
                pseudoCode = "procedure search(arr, val)\n  for i = 0 to size-1\n    if arr[i] == val return i\n  return -1\nend procedure";
                best = "O(1)";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Reverse Array":
                explanationHtml = "<h3>Reverse Array</h3><p>Swaps element at left index with right index, moving inward.</p>";
                pseudoCode = "procedure reverse(arr)\n  l = 0, r = size-1\n  while l < r\n    swap(arr[l], arr[r])\n    l++, r--\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Rotate Left":
                explanationHtml = "<h3>Rotate Left</h3><p>Shifts all elements left by one slot, wrapping head element to tail.</p>";
                pseudoCode = "procedure rotateLeft(arr)\n  temp = arr[0]\n  for i = 0 to size-2\n    arr[i] = arr[i+1]\n  arr[size-1] = temp\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Rotate Right":
                explanationHtml = "<h3>Rotate Right</h3><p>Shifts all elements right by one slot, wrapping tail element to head.</p>";
                pseudoCode = "procedure rotateRight(arr)\n  temp = arr[size-1]\n  for i = size-1 down to 1\n    arr[i] = arr[i-1]\n  arr[0] = temp\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Find Maximum":
                explanationHtml = "<h3>Find Maximum</h3><p>Scans the array to locate the element with the maximum value.</p>";
                pseudoCode = "procedure findMax(arr)\n  max = arr[0]\n  for i = 1 to size-1\n    if arr[i] > max: max = arr[i]\n  return max\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Find Minimum":
                explanationHtml = "<h3>Find Minimum</h3><p>Scans the array to locate the element with the minimum value.</p>";
                pseudoCode = "procedure findMin(arr)\n  min = arr[0]\n  for i = 1 to size-1\n    if arr[i] < min: min = arr[i]\n  return min\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            case "Sum of Elements":
                explanationHtml = "<h3>Sum of Elements</h3><p>Adds all values in the array to return the cumulative sum.</p>";
                pseudoCode = "procedure sum(arr)\n  total = 0\n  for i = 0 to size-1\n    total += arr[i]\n  return total\nend procedure";
                avg = "O(n)";
                worst = "O(n)";
                break;
            default:
                explanationHtml = "<h3>Create Array Utility</h3><p>Utility helpers to initialize array configurations.</p>";
                pseudoCode = "// Utility";
                break;
        }

        updateAlgorithmDetails(name, explanationHtml, pseudoCode,
                               best, avg, worst, space,
                               difficulty, stability, inPlace, getJavaCode());
    }

    private String getJavaCode() {
        String op = (String) opSelector.getSelectedItem();
        if (op == null) return "";

        switch (op) {
            case "Insert at Index":
                return "public void insert(int[] arr, int index, int val) {\n" +
                       "    // Shift elements right\n" +
                       "    for (int i = size - 1; i >= index; i--) {\n" +
                       "        arr[i + 1] = arr[i];\n" +
                       "    }\n" +
                       "    arr[index] = val;\n" +
                       "    size++;\n" +
                       "}";
            case "Delete at Index":
                return "public void delete(int[] arr, int index) {\n" +
                       "    // Shift elements left\n" +
                       "    for (int i = index; i < size - 1; i++) {\n" +
                       "        arr[i] = arr[i + 1];\n" +
                       "    }\n" +
                       "    size--;\n" +
                       "}";
            case "Update Element":
                return "public void update(int[] arr, int index, int val) {\n" +
                       "    arr[index] = val;\n" +
                       "}";
            case "Search Element":
                return "public int search(int[] arr, int target) {\n" +
                       "    for (int i = 0; i < size; i++) {\n" +
                       "        if (arr[i] == target) {\n" +
                       "            return i;\n" +
                       "        }\n" +
                       "    }\n" +
                       "    return -1;\n" +
                       "}";
            case "Reverse Array":
                return "public void reverse(int[] arr) {\n" +
                       "    int left = 0;\n" +
                       "    int right = size - 1;\n" +
                       "    while (left < right) {\n" +
                       "        int temp = arr[left];\n" +
                       "        arr[left] = arr[right];\n" +
                       "        arr[right] = temp;\n" +
                       "        left++;\n" +
                       "        right--;\n" +
                       "    }\n" +
                       "}";
            case "Rotate Left":
                return "public void rotateLeft(int[] arr) {\n" +
                       "    int temp = arr[0];\n" +
                       "    for (int i = 0; i < size - 1; i++) {\n" +
                       "        arr[i] = arr[i + 1];\n" +
                       "    }\n" +
                       "    arr[size - 1] = temp;\n" +
                       "}";
            case "Rotate Right":
                return "public void rotateRight(int[] arr) {\n" +
                       "    int temp = arr[size - 1];\n" +
                       "    for (int i = size - 1; i > 0; i--) {\n" +
                       "        arr[i] = arr[i - 1];\n" +
                       "    }\n" +
                       "    arr[0] = temp;\n" +
                       "}";
            case "Find Maximum":
                return "public int findMax(int[] arr) {\n" +
                       "    int max = arr[0];\n" +
                       "    for (int i = 1; i < size; i++) {\n" +
                       "        if (arr[i] > max) {\n" +
                       "            max = arr[i];\n" +
                       "        }\n" +
                       "    }\n" +
                       "    return max;\n" +
                       "}";
            case "Find Minimum":
                return "public int findMin(int[] arr) {\n" +
                       "    int min = arr[0];\n" +
                       "    for (int i = 1; i < size; i++) {\n" +
                       "        if (arr[i] < min) {\n" +
                       "            min = arr[i];\n" +
                       "        }\n" +
                       "    }\n" +
                       "    return min;\n" +
                       "}";
            case "Sum of Elements":
                return "public int sum(int[] arr) {\n" +
                       "    int total = 0;\n" +
                       "    for (int i = 0; i < size; i++) {\n" +
                       "        total += arr[i];\n" +
                       "    }\n" +
                       "    return total;\n" +
                       "}";
            default:
                return "// Select an operation to inspect source code.";
        }
    }

    @Override
    protected void paintVisualizer(Graphics2D g2, int w, int h) {
        Theme theme = ThemeManager.getCurrentTheme();

        // Workspace background card
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        int capacity = model.getCapacity();
        int size = model.getSize();

        // Calculate card positions: sequence of cells (boxes)
        int cellW = Math.min(48, (w - 60) / capacity);
        int gap = 6;
        int totalWidth = capacity * (cellW + gap) - gap;
        int startX = (w - totalWidth) / 2;
        int startY = h / 3 - cellW / 2; // Positioned in upper center

        g2.setStroke(new BasicStroke(1.5f));

        // 1. Draw Array Cells (Boxes)
        for (int i = 0; i < capacity; i++) {
            int bx = startX + i * (cellW + gap);
            int by = startY;

            RoundRectangle2D.Double cellRect = new RoundRectangle2D.Double(bx, by, cellW, cellW, 8, 8);

            Color cellBg = theme.surface.brighter();
            Color border = theme.border;
            Color textCol = theme.textPrimary;
            boolean isAssigned = (i < size);

            // Highlight rules
            if (isAssigned) {
                if (i == updateIdx) {
                    cellBg = theme.success;
                    textCol = Color.WHITE;
                    RenderUtils.drawGlow(g2, cellRect, theme.success, 6);
                } else if (i == compareIdx) {
                    cellBg = theme.warning;
                    textCol = Color.WHITE;
                    RenderUtils.drawGlow(g2, cellRect, theme.warning, 6);
                } else if (i == swapIdx1 || i == swapIdx2) {
                    cellBg = theme.danger;
                    textCol = Color.WHITE;
                    RenderUtils.drawGlow(g2, cellRect, theme.danger, 6);
                } else if (i == tempMaxIdx) {
                    cellBg = theme.info;
                    textCol = Color.WHITE;
                    border = theme.info;
                } else if (i == tempMinIdx) {
                    cellBg = theme.info;
                    textCol = Color.WHITE;
                    border = theme.info;
                } else {
                    cellBg = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 180);
                    textCol = Color.WHITE;
                }
            } else {
                // Unassigned buffer capacity cells (drawn dashed or dim)
                cellBg = new Color(theme.border.getRed(), theme.border.getGreen(), theme.border.getBlue(), 40);
                textCol = theme.textSecondary;
            }

            g2.setColor(cellBg);
            g2.fill(cellRect);

            g2.setColor(border);
            g2.draw(cellRect);

            // Draw Value
            g2.setFont(theme.headerFont.deriveFont(12f));
            g2.setColor(textCol);
            int val = model.rawGet(i);
            String valStr = isAssigned ? String.valueOf(val) : "-";
            int tw = g2.getFontMetrics().stringWidth(valStr);
            int th = g2.getFontMetrics().getAscent();
            g2.drawString(valStr, bx + (cellW - tw) / 2, by + (cellW + th) / 2 - 2);

            // Draw Index below
            g2.setFont(theme.bodyFont.deriveFont(10f));
            g2.setColor(theme.textSecondary);
            String idxStr = String.valueOf(i);
            int iw = g2.getFontMetrics().stringWidth(idxStr);
            g2.drawString(idxStr, bx + (cellW - iw) / 2, by + cellW + 16);
        }

        // 2. Draw Array Bars (Values as bar charts below)
        // Reserve area below boxes
        int chartY = startY + cellW + 45;
        int maxBarH = h - chartY - 24;

        g2.setColor(theme.border);
        g2.drawLine(startX, chartY + maxBarH, startX + totalWidth, chartY + maxBarH); // baseline

        // Find max element for scale
        int maxVal = 10;
        for (int i = 0; i < size; i++) {
            int val = model.rawGet(i);
            if (val > maxVal) maxVal = val;
        }

        for (int i = 0; i < size; i++) {
            int val = model.rawGet(i);
            double barHeightFactor = (double) val / maxVal;
            int barH = (int) (barHeightFactor * (maxBarH - 20)) + 5;
            
            int bx = startX + i * (cellW + gap);
            int by = chartY + maxBarH - barH;

            Color barColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 120);
            if (i == updateIdx) barColor = theme.success;
            else if (i == compareIdx) barColor = theme.warning;
            else if (i == swapIdx1 || i == swapIdx2) barColor = theme.danger;

            g2.setColor(barColor);
            g2.fillRect(bx + 2, by, cellW - 4, barH);
            g2.setColor(new Color(0, 0, 0, 30));
            g2.drawRect(bx + 2, by, cellW - 4, barH);
        }

        // Draw temporary floating value (used for rotates, etc.)
        if (tempVal != -1) {
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
            g2.setColor(theme.info);
            g2.drawString("temp = " + tempVal, startX + 10, startY - 20);
        }
        
        // Draw running sum if calculating sum
        String op = (String) opSelector.getSelectedItem();
        if (op != null && op.equals("Sum of Elements") && runningSum > 0) {
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
            g2.setColor(theme.success);
            g2.drawString("runningSum = " + runningSum, startX + 10, startY - 20);
        }
    }
}
