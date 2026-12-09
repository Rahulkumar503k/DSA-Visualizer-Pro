package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import model.AlgorithmState;
import animation.AnimationController;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import ui.components.ModernSliderUI;

/**
 * Interactive visualizer panel for Recursion and Call Stack algorithms.
 */
public class RecursionVisualizerPanel extends VisualizerPanel {

    public static class StackFrame {
        public String name;
        public String val;
        public StackFrame(String name, String val) {
            this.name = name;
            this.val = val;
        }
    }

    public static class TreeNode {
        public String label;
        public String result = "";
        public List<TreeNode> children = new ArrayList<>();
        public boolean isActive = false;
        public boolean isVisited = false;
        
        public TreeNode(String label) {
            this.label = label;
        }
    }

    private final List<StackFrame> callStack = new ArrayList<>();
    private final AnimationController animator;

    // Controls
    private JComboBox<String> algoSelector;
    private JTextField inputField;
    private JSlider speedSlider;
    private ModernButton runButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;

    // Specific algorithm variables
    private volatile TreeNode fibTreeRoot = null;
    
    // Tower of Hanoi Pegs
    private final List<Integer>[] hanoiPegs = new ArrayList[3];
    private static final int HANOI_DISKS = 3;

    // Binary Search variables
    private final int[] binSearchArray = {5, 12, 18, 23, 35, 47, 50, 62, 75, 88};
    private int binSearchLow = -1;
    private int binSearchHigh = -1;
    private int binSearchMid = -1;
    private int binSearchKey = 47;

    public RecursionVisualizerPanel() {
        super(new AlgorithmState());
        
        this.showComparisons = false;
        this.showSwaps = false;
        this.showOperations = true; // Use operations to show stack depth or move count

        this.animator = new AnimationController();
        this.animator.setStepCallback(this::repaint);
        this.animator.addStateListener(this::onAnimatorStateChanged);

        hanoiPegs[0] = new ArrayList<>();
        hanoiPegs[1] = new ArrayList<>();
        hanoiPegs[2] = new ArrayList<>();

        initializeControls();
        resetHanoi();
        updateActiveAlgorithmDetails();

        ThemeManager.addThemeChangeListener(t -> repaint());
    }

    private void initializeControls() {
        algoSelector = new JComboBox<>(new String[]{
            "Factorial", "Fibonacci", "Tower of Hanoi", "Binary Search", "Merge Sort Tree", "Quick Sort Tree"
        });
        algoSelector.setPreferredSize(new Dimension(140, 36));
        algoSelector.addActionListener(e -> {
            resetState();
            updateActiveAlgorithmDetails();
        });
        controlBar.add(algoSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel valLabel = new JLabel("N / Key: ");
        controlBar.add(valLabel);

        inputField = new JTextField("4");
        inputField.setPreferredSize(new Dimension(40, 36));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(inputField);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel speedLabel = new JLabel("Delay: ");
        controlBar.add(speedLabel);

        speedSlider = new JSlider(JSlider.HORIZONTAL, 10, 1500, animator.getDelay());
        speedSlider.setUI(new ModernSliderUI(speedSlider));
        speedSlider.setPreferredSize(new Dimension(100, 36));
        speedSlider.addChangeListener(e -> animator.setDelay(speedSlider.getValue()));
        controlBar.add(speedSlider);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        runButton = new ModernButton("Run");
        runButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
        runButton.addActionListener(e -> startAlgorithm());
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
        resetButton.addActionListener(e -> resetState());
        controlBar.add(resetButton);

        ThemeManager.addThemeChangeListener(t -> {
            valLabel.setFont(t.bodyFont);
            valLabel.setForeground(t.textSecondary);
            speedLabel.setFont(t.bodyFont);
            speedLabel.setForeground(t.textSecondary);
            algoSelector.setFont(t.bodyFont);
            inputField.setFont(t.bodyFont);
        });
    }

    private void resetState() {
        animator.stop();
        callStack.clear();
        fibTreeRoot = null;
        binSearchLow = -1;
        binSearchHigh = -1;
        binSearchMid = -1;
        resetHanoi();
        state.reset();
        bottomDetails.clearLog();
        repaint();
    }

    private void resetHanoi() {
        hanoiPegs[0].clear();
        hanoiPegs[1].clear();
        hanoiPegs[2].clear();
        for (int i = HANOI_DISKS; i >= 1; i--) {
            hanoiPegs[0].add(i);
        }
    }

    private void startAlgorithm() {
        if (animator.isPaused()) {
            animator.resume();
            return;
        }

        int val = 4;
        try {
            val = Integer.parseInt(inputField.getText().trim());
        } catch (NumberFormatException e) {
            logStep("Using default value 4 due to invalid input.");
        }

        callStack.clear();
        fibTreeRoot = null;
        state.reset();
        state.startTimer();
        bottomDetails.clearLog();

        final int finalVal = val;
        String algo = (String) algoSelector.getSelectedItem();

        animator.start(() -> {
            try {
                if (algo != null) {
                    if (algo.startsWith("Factorial")) {
                        int finalN = Math.max(1, Math.min(8, finalVal));
                        runFactorial(finalN);
                    } else if (algo.startsWith("Fibonacci")) {
                        int finalN = Math.max(0, Math.min(5, finalVal));
                        fibTreeRoot = new TreeNode("F(" + finalN + ")");
                        runFibonacci(fibTreeRoot, finalN);
                    } else if (algo.startsWith("Tower of Hanoi")) {
                        resetHanoi();
                        runHanoi(HANOI_DISKS, 0, 2, 1);
                    } else if (algo.startsWith("Binary Search")) {
                        binSearchKey = finalVal;
                        runBinarySearch(0, binSearchArray.length - 1, binSearchKey);
                    } else if (algo.startsWith("Merge Sort Tree")) {
                        int[] arr = {38, 27, 43, 3, 9, 82, 10, 19};
                        fibTreeRoot = new TreeNode(arrayToString(arr));
                        runMergeSortTree(fibTreeRoot, arr);
                    } else if (algo.startsWith("Quick Sort Tree")) {
                        int[] arr = {38, 27, 43, 3, 9, 82, 10, 19};
                        fibTreeRoot = new TreeNode(arrayToString(arr));
                        runQuickSortTree(fibTreeRoot, arr);
                    }
                }
            } catch (InterruptedException e) {
                // Interrupted
            } finally {
                repaint();
            }
        });
    }

    private int runFactorial(int n) throws InterruptedException {
        StackFrame frame = new StackFrame("fact(" + n + ")", "?");
        callStack.add(frame);
        logStep("Entering fact(" + n + "). Checking base case.");
        highlightLine(2);
        step();

        if (n <= 1) {
            logStep("Base case reached: fact(" + n + ") returns 1.");
            frame.val = "1";
            highlightLine(3);
            step();
            callStack.remove(frame);
            return 1;
        }

        highlightLine(5);
        logStep("fact(" + n + ") calling fact(" + (n - 1) + ").");
        step();
        int subResult = runFactorial(n - 1);

        int result = n * subResult;
        frame.val = String.valueOf(result);
        logStep("Multiplying: " + n + " * fact(" + (n - 1) + ") = " + n + " * " + subResult + " = " + result);
        highlightLine(5);
        step();
        
        callStack.remove(frame);
        return result;
    }

    private int runFibonacci(TreeNode treeNode, int n) throws InterruptedException {
        StackFrame frame = new StackFrame("fib(" + n + ")", "?");
        callStack.add(frame);
        treeNode.isActive = true;
        logStep("Entering fib(" + n + "). Checking base case.");
        highlightLine(2);
        step();

        if (n <= 1) {
            logStep("Base case reached: fib(" + n + ") returns " + n);
            treeNode.result = String.valueOf(n);
            treeNode.isActive = false;
            treeNode.isVisited = true;
            frame.val = String.valueOf(n);
            highlightLine(3);
            step();
            callStack.remove(frame);
            return n;
        }

        TreeNode leftChild = new TreeNode("F(" + (n - 1) + ")");
        TreeNode rightChild = new TreeNode("F(" + (n - 2) + ")");
        treeNode.children.add(leftChild);
        treeNode.children.add(rightChild);

        highlightLine(5);
        logStep("fib(" + n + ") calls left sub-branch fib(" + (n - 1) + ").");
        step();
        int leftVal = runFibonacci(leftChild, n - 1);

        highlightLine(5);
        logStep("fib(" + n + ") calls right sub-branch fib(" + (n - 2) + ").");
        step();
        int rightVal = runFibonacci(rightChild, n - 2);

        int result = leftVal + rightVal;
        treeNode.result = String.valueOf(result);
        treeNode.isActive = false;
        treeNode.isVisited = true;
        frame.val = String.valueOf(result);
        logStep("Combining branch returns: fib(" + n + ") = " + leftVal + " + " + rightVal + " = " + result);
        highlightLine(5);
        step();

        callStack.remove(frame);
        return result;
    }

    private void runHanoi(int n, int from, int to, int aux) throws InterruptedException {
        StackFrame frame = new StackFrame("hanoi(" + n + "," + getPegChar(from) + "," + getPegChar(to) + ")", "?");
        callStack.add(frame);
        logStep("Hanoi recursive step: entering hanoi(n=" + n + ", from=" + getPegChar(from) + ", to=" + getPegChar(to) + ").");
        highlightLine(2);
        step();

        if (n == 1) {
            logStep("Base Case: Move disk 1 from Peg " + getPegChar(from) + " to Peg " + getPegChar(to));
            moveDisk(from, to);
            highlightLine(3);
            step();
            callStack.remove(frame);
            return;
        }

        highlightLine(6);
        step();
        runHanoi(n - 1, from, aux, to);

        logStep("Move disk " + n + " from Peg " + getPegChar(from) + " to Peg " + getPegChar(to));
        moveDisk(from, to);
        highlightLine(7);
        step();

        highlightLine(8);
        step();
        runHanoi(n - 1, aux, to, from);

        callStack.remove(frame);
    }

    private int runBinarySearch(int low, int high, int key) throws InterruptedException {
        StackFrame frame = new StackFrame("binSearch(" + low + "," + high + ")", "?");
        callStack.add(frame);

        this.binSearchLow = low;
        this.binSearchHigh = high;
        this.binSearchMid = -1;
        logStep("Binary Search boundary low=" + low + ", high=" + high + ". Checking bounds.");
        highlightLine(2);
        step();

        if (low > high) {
            logStep("Boundary crossed: low > high. Element not found.");
            frame.val = "-1";
            highlightLine(3);
            step();
            callStack.remove(frame);
            return -1;
        }

        int mid = low + (high - low) / 2;
        this.binSearchMid = mid;
        logStep("Computing mid: low + (high-low)/2 = " + mid + " (Value = " + binSearchArray[mid] + ").");
        highlightLine(4);
        step();

        if (binSearchArray[mid] == key) {
            logStep("Key found! " + binSearchArray[mid] + " == " + key + " at index " + mid);
            frame.val = String.valueOf(mid);
            highlightLine(5);
            step();
            callStack.remove(frame);
            return mid;
        }

        if (binSearchArray[mid] > key) {
            logStep("Mid element " + binSearchArray[mid] + " > " + key + ". Recursing to left half.");
            highlightLine(6);
            step();
            int res = runBinarySearch(low, mid - 1, key);
            frame.val = String.valueOf(res);
            callStack.remove(frame);
            return res;
        } else {
            logStep("Mid element " + binSearchArray[mid] + " < " + key + ". Recursing to right half.");
            highlightLine(7);
            step();
            int res = runBinarySearch(mid + 1, high, key);
            frame.val = String.valueOf(res);
            callStack.remove(frame);
            return res;
        }
    }

    private void runMergeSortTree(TreeNode treeNode, int[] subArray) throws InterruptedException {
        StackFrame frame = new StackFrame("mergeSort(" + subArray.length + ")", "?");
        callStack.add(frame);
        treeNode.isActive = true;
        logStep("mergeSort: split size " + subArray.length);
        highlightLine(2);
        step();

        if (subArray.length <= 1) {
            treeNode.isActive = false;
            treeNode.isVisited = true;
            frame.val = "sorted";
            highlightLine(3);
            step();
            callStack.remove(frame);
            return;
        }

        int mid = subArray.length / 2;
        int[] left = java.util.Arrays.copyOfRange(subArray, 0, mid);
        int[] right = java.util.Arrays.copyOfRange(subArray, mid, subArray.length);

        TreeNode leftChild = new TreeNode(arrayToString(left));
        TreeNode rightChild = new TreeNode(arrayToString(right));
        treeNode.children.add(leftChild);
        treeNode.children.add(rightChild);

        highlightLine(5);
        step();
        runMergeSortTree(leftChild, left);

        highlightLine(6);
        step();
        runMergeSortTree(rightChild, right);

        // Merge logic
        logStep("Merging sorted arrays " + arrayToString(left) + " and " + arrayToString(right));
        highlightLine(7);
        step();

        int[] merged = merge(left, right);
        treeNode.label = arrayToString(merged);
        treeNode.isActive = false;
        treeNode.isVisited = true;
        frame.val = "merged";
        step();
        callStack.remove(frame);
    }

    private void runQuickSortTree(TreeNode treeNode, int[] subArray) throws InterruptedException {
        StackFrame frame = new StackFrame("quickSort(" + subArray.length + ")", "?");
        callStack.add(frame);
        treeNode.isActive = true;
        logStep("quickSort: partition size " + subArray.length);
        highlightLine(2);
        step();

        if (subArray.length <= 1) {
            treeNode.isActive = false;
            treeNode.isVisited = true;
            frame.val = "sorted";
            highlightLine(3);
            step();
            callStack.remove(frame);
            return;
        }

        int pivotVal = subArray[subArray.length - 1];
        logStep("Quick Sort: Partition using pivot = " + pivotVal);
        highlightLine(5);
        step();

        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();
        for (int i = 0; i < subArray.length - 1; i++) {
            if (subArray[i] <= pivotVal) left.add(subArray[i]);
            else right.add(subArray[i]);
        }

        int[] leftArr = left.stream().mapToInt(Integer::intValue).toArray();
        int[] rightArr = right.stream().mapToInt(Integer::intValue).toArray();

        TreeNode leftChild = new TreeNode(arrayToString(leftArr));
        TreeNode pivotNode = new TreeNode("[" + pivotVal + "]");
        pivotNode.isVisited = true;
        TreeNode rightChild = new TreeNode(arrayToString(rightArr));

        if (leftArr.length > 0) treeNode.children.add(leftChild);
        treeNode.children.add(pivotNode);
        if (rightArr.length > 0) treeNode.children.add(rightChild);

        highlightLine(6);
        step();
        if (leftArr.length > 0) {
            runQuickSortTree(leftChild, leftArr);
        }

        highlightLine(7);
        step();
        if (rightArr.length > 0) {
            runQuickSortTree(rightChild, rightArr);
        }

        int[] sorted = java.util.Arrays.copyOf(subArray, subArray.length);
        java.util.Arrays.sort(sorted);

        treeNode.label = arrayToString(sorted);
        treeNode.isActive = false;
        treeNode.isVisited = true;
        frame.val = "sorted";
        step();
        callStack.remove(frame);
    }

    private int[] merge(int[] a, int[] b) {
        int[] result = new int[a.length + b.length];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length) {
            if (a[i] <= b[j]) result[k++] = a[i++];
            else result[k++] = b[j++];
        }
        while (i < a.length) result[k++] = a[i++];
        while (j < b.length) result[k++] = b[j++];
        return result;
    }

    private String arrayToString(int[] arr) {
        if (arr.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private char getPegChar(int idx) {
        return (char) ('A' + idx);
    }

    private void moveDisk(int from, int to) {
        if (!hanoiPegs[from].isEmpty()) {
            int disk = hanoiPegs[from].remove(hanoiPegs[from].size() - 1);
            hanoiPegs[to].add(disk);
            state.incrementOperations();
        }
    }

    private void step() throws InterruptedException {
        repaint();
        animator.checkPauseAndDelay();
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            algoSelector.setEnabled(!running);
            inputField.setEnabled(!running);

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
        String algo = (String) algoSelector.getSelectedItem();
        if (algo == null) return;

        if (algo.startsWith("Factorial")) {
            updateAlgorithmDetails(
                "Factorial calculation (n!)",
                "Factorial is the product of all positive integers less than or equal to n. Highly linear recursive pattern.",
                "1. If n <= 1:\n2.   Return 1\n3. Return n * fact(n - 1)",
                "O(n)", "O(n)", "O(n)", "O(n)", "Easy", "N/A", "Yes",
                "// Recursive Factorial\n" +
                "int fact(int n) {\n" +
                "    if (n <= 1) return 1;\n" +
                "    return n * fact(n - 1);\n" +
                "}"
            );
        } else if (algo.startsWith("Fibonacci")) {
            updateAlgorithmDetails(
                "Fibonacci calculation (fib(n))",
                "Calculates the n-th Fibonacci number. Generates a binary recursion tree branching out exponentially.",
                "1. If n <= 1:\n2.   Return n\n3. Return fib(n - 1) + fib(n - 2)",
                "O(2^n)", "O(2^n)", "O(2^n)", "O(n)", "Easy", "N/A", "Yes",
                "// Recursive Fibonacci\n" +
                "int fib(int n) {\n" +
                "    if (n <= 1) return n;\n" +
                "    return fib(n - 1) + fib(n - 2);\n" +
                "}"
            );
        } else if (algo.startsWith("Tower of Hanoi")) {
            updateAlgorithmDetails(
                "Tower of Hanoi",
                "Classic mathematical puzzle of pegs and disks. Displays dynamic disc movements between three peg columns.",
                "1. hanoi(n, source, target, auxiliary):\n2.   If n == 1:\n3.     Move disk 1 from source to target\n4.   hanoi(n-1, source, aux, target)\n5.   Move disk n from source to target\n6.   hanoi(n-1, aux, target, source)",
                "O(2^n)", "O(2^n)", "O(2^n)", "O(n)", "Medium", "N/A", "Yes",
                "// Tower of Hanoi\n" +
                "void hanoi(int n, char from, char to, char aux) {\n" +
                "    if (n == 1) {\n" +
                "        moveDisk(1, from, to);\n" +
                "        return;\n" +
                "    }\n" +
                "    hanoi(n - 1, from, aux, to);\n" +
                "    moveDisk(n, from, to);\n" +
                "    hanoi(n - 1, aux, to, from);\n" +
                "}"
            );
        } else if (algo.startsWith("Binary Search")) {
            updateAlgorithmDetails(
                "Binary Search",
                "Recursive divide-and-conquer search in a sorted array, shrinking bounds and tracking low, mid, high pointers.",
                "1. If low > high:\n2.   Return -1\n3. mid = low + (high-low)/2\n4. If arr[mid] == key: Return mid\n5. If arr[mid] > key: Return search(low, mid-1)\n6. Else: Return search(mid+1, high)",
                "O(log n)", "O(log n)", "O(log n)", "O(log n)", "Medium", "N/A", "Yes",
                "// Recursive Binary Search\n" +
                "int binarySearch(int[] arr, int low, int high, int key) {\n" +
                "    if (low > high) return -1;\n" +
                "    int mid = low + (high - low) / 2;\n" +
                "    if (arr[mid] == key) return mid;\n" +
                "    if (arr[mid] > key) return binarySearch(arr, low, mid - 1, key);\n" +
                "    return binarySearch(arr, mid + 1, high, key);\n" +
                "}"
            );
        } else if (algo.startsWith("Merge Sort Tree")) {
            updateAlgorithmDetails(
                "Merge Sort Tree",
                "Divide-and-conquer split and merge recursion tree representing the layout of array segments merging into a single sorted output.",
                "1. If size <= 1: Return\n2. mid = size/2\n3. mergeSort(leftHalf)\n4. mergeSort(rightHalf)\n5. merge(leftHalf, rightHalf)",
                "O(n log n)", "O(n log n)", "O(n log n)", "O(n)", "Medium", "Stable", "No",
                "// Merge Sort\n" +
                "void mergeSort(int[] arr) {\n" +
                "    if (arr.length <= 1) return;\n" +
                "    int mid = arr.length / 2;\n" +
                "    int[] left = splitLeft(arr, mid);\n" +
                "    int[] right = splitRight(arr, mid);\n" +
                "    mergeSort(left);\n" +
                "    mergeSort(right);\n" +
                "    merge(arr, left, right);\n" +
                "}"
            );
        } else if (algo.startsWith("Quick Sort Tree")) {
            updateAlgorithmDetails(
                "Quick Sort Tree",
                "Quick Sort recursive partition visualization, splitting segments using selected pivots and constructing a partition tree.",
                "1. If size <= 1: Return\n2. pivot = partition(arr)\n3. quickSort(leftOfPivot)\n4. quickSort(rightOfPivot)",
                "O(n log n)", "O(n log n)", "O(n^2)", "O(log n)", "Medium", "Unstable", "Yes",
                "// Quick Sort\n" +
                "void quickSort(int[] arr, int low, int high) {\n" +
                "    if (low < high) {\n" +
                "        int pIdx = partition(arr, low, high);\n" +
                "        quickSort(arr, low, pIdx - 1);\n" +
                "        quickSort(arr, pIdx + 1, high);\n" +
                "    }\n" +
                "}"
            );
        }
    }

    @Override
    protected void paintVisualizer(Graphics2D g2, int w, int h) {
        Theme theme = ThemeManager.getCurrentTheme();

        // Canvas container border
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        // Draw Call Stack on left side of Canvas
        drawCallStack(g2, w, h);

        // Draw Algorithm Specific Visualizer on right side of Canvas
        String algo = (String) algoSelector.getSelectedItem();
        if (algo != null) {
            int rightAreaX = 160;
            int rightAreaW = w - rightAreaX;
            
            if (algo.startsWith("Factorial")) {
                paintFactorial(g2, rightAreaX, 0, rightAreaW, h);
            } else if (algo.startsWith("Fibonacci") || algo.startsWith("Merge Sort Tree") || algo.startsWith("Quick Sort Tree")) {
                if (fibTreeRoot != null) {
                    drawTree(g2, fibTreeRoot, rightAreaX + rightAreaW / 2, 40, rightAreaW / 4);
                }
            } else if (algo.startsWith("Tower of Hanoi")) {
                paintHanoi(g2, rightAreaX, 0, rightAreaW, h);
            } else if (algo.startsWith("Binary Search")) {
                paintBinarySearch(g2, rightAreaX, 0, rightAreaW, h);
            }
        }
    }

    private void drawCallStack(Graphics2D g2, int w, int h) {
        Theme theme = ThemeManager.getCurrentTheme();
        int x = 16;
        int y = h - 60;
        int frameW = 120;
        int frameH = 26;
        int spacing = 5;
        
        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
        g2.setColor(theme.textSecondary);
        g2.drawString("RECURSIVE CALL STACK", x, h - 20);

        for (int i = 0; i < callStack.size() && i < 12; i++) {
            StackFrame frame = callStack.get(i);
            int fy = y - (i * (frameH + spacing));
            if (fy < 20) break;
            
            g2.setColor(theme.surface);
            g2.fillRoundRect(x, fy, frameW, frameH, 6, 6);
            
            g2.setColor(i == callStack.size() - 1 ? theme.accent : theme.border);
            g2.setStroke(new BasicStroke(i == callStack.size() - 1 ? 2.0f : 1.0f));
            g2.drawRoundRect(x, fy, frameW, frameH, 6, 6);
            
            g2.setColor(theme.textPrimary);
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
            g2.drawString(frame.name, x + 8, fy + 17);
            
            if (!frame.val.equals("?")) {
                g2.setColor(theme.success);
                g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 9f));
                int rw = g2.getFontMetrics().stringWidth(frame.val);
                g2.drawString(frame.val, x + frameW - rw - 8, fy + 17);
            }
        }
    }

    private void drawTree(Graphics2D g2, TreeNode node, int x, int y, int xOffset) {
        if (node == null) return;
        Theme theme = ThemeManager.getCurrentTheme();
        
        int childY = y + 42;
        int numChildren = node.children.size();
        for (int i = 0; i < numChildren; i++) {
            TreeNode child = node.children.get(i);
            int childX = x;
            if (numChildren == 2) {
                childX = (i == 0) ? x - xOffset : x + xOffset;
            } else if (numChildren > 2) {
                childX = x - xOffset + i * (xOffset * 2 / (numChildren - 1));
            }
            g2.setColor(theme.border);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(x, y, childX, childY);
            drawTree(g2, child, childX, childY, Math.max(20, xOffset / 2));
        }
        
        Color fill = theme.surface;
        Color text = theme.textPrimary;
        if (node.isActive) {
            fill = theme.warning;
            text = Color.WHITE;
        } else if (node.isVisited) {
            fill = theme.success;
            text = Color.WHITE;
        }
        
        g2.setColor(fill);
        g2.fillOval(x - 18, y - 18, 36, 36);
        
        g2.setColor(node.isActive ? theme.warning : theme.border);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(x - 18, y - 18, 36, 36);
        
        g2.setColor(text);
        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 9f));
        String textLabel = node.label;
        if (!node.result.isEmpty()) {
            textLabel += "=" + node.result;
        }
        int textW = g2.getFontMetrics().stringWidth(textLabel);
        g2.drawString(textLabel, x - textW / 2, y + 4);
    }

    private void paintFactorial(Graphics2D g2, int rx, int ry, int rw, int rh) {
        Theme theme = ThemeManager.getCurrentTheme();
        g2.setColor(theme.textPrimary);
        g2.setFont(theme.subtitleFont);
        g2.drawString("Visualizing Stack Accumulation", rx + 30, ry + 50);

        int cy = ry + 120;
        g2.setFont(theme.headerFont);
        
        for (int i = 0; i < callStack.size(); i++) {
            StackFrame frame = callStack.get(i);
            String name = frame.name;
            int n = Integer.parseInt(name.substring(name.indexOf('(') + 1, name.indexOf(')')));
            
            g2.setColor(theme.surface);
            g2.fill(new RoundRectangle2D.Double(rx + 50, cy + i * 36, rw - 100, 30, 8, 8));
            g2.setColor(theme.border);
            g2.draw(new RoundRectangle2D.Double(rx + 50, cy + i * 36, rw - 100, 30, 8, 8));
            
            g2.setColor(theme.textPrimary);
            g2.drawString("Level " + i + ": Value of n = " + n, rx + 70, cy + i * 36 + 20);
        }
    }

    private void paintHanoi(Graphics2D g2, int rx, int ry, int rw, int rh) {
        Theme theme = ThemeManager.getCurrentTheme();
        int baseWidth = rw - 60;
        int bx = rx + 30;
        int by = ry + rh - 60;

        // Draw Base
        g2.setColor(theme.border);
        g2.fillRect(bx, by, baseWidth, 10);

        // Draw 3 Pegs
        int pegSpacing = baseWidth / 4;
        int[] pegX = {bx + pegSpacing, bx + pegSpacing * 2, bx + pegSpacing * 3};
        int pegHeight = 120;
        
        g2.setColor(theme.border);
        for (int i = 0; i < 3; i++) {
            g2.fillRect(pegX[i] - 4, by - pegHeight, 8, pegHeight);
            g2.drawString(String.valueOf(getPegChar(i)), pegX[i] - 5, by + 25);
        }

        // Draw Disks
        int diskHeight = 14;
        for (int p = 0; p < 3; p++) {
            List<Integer> pegDisks = hanoiPegs[p];
            for (int d = 0; d < pegDisks.size(); d++) {
                int diskSize = pegDisks.get(d);
                int diskW = 30 + diskSize * 22;
                int dx = pegX[p] - diskW / 2;
                int dy = by - (d + 1) * diskHeight - d * 2;

                g2.setColor(theme.accent);
                g2.fillRoundRect(dx, dy, diskW, diskHeight, 6, 6);
                
                g2.setColor(theme.textPrimary);
                g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 9f));
                String sizeLabel = String.valueOf(diskSize);
                int labelW = g2.getFontMetrics().stringWidth(sizeLabel);
                g2.drawString(sizeLabel, pegX[p] - labelW / 2, dy + 11);
            }
        }
    }

    private void paintBinarySearch(Graphics2D g2, int rx, int ry, int rw, int rh) {
        Theme theme = ThemeManager.getCurrentTheme();
        int arrayY = ry + rh / 2 - 20;
        int cellW = Math.min(45, (rw - 80) / binSearchArray.length);
        int cellH = 30;
        int startX = rx + (rw - (binSearchArray.length * cellW)) / 2;

        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));

        for (int i = 0; i < binSearchArray.length; i++) {
            int cx = startX + i * cellW;
            boolean inBounds = (i >= binSearchLow && i <= binSearchHigh);
            
            Color bg = theme.surface;
            Color text = theme.textPrimary;
            Color border = theme.border;

            if (i == binSearchMid) {
                bg = theme.warning;
                text = Color.WHITE;
                border = theme.warning;
            } else if (!inBounds && binSearchLow != -1) {
                bg = new Color(theme.surface.getRed(), theme.surface.getGreen(), theme.surface.getBlue(), 60);
                text = theme.textSecondary;
                border = new Color(theme.border.getRed(), theme.border.getGreen(), theme.border.getBlue(), 60);
            }

            g2.setColor(bg);
            g2.fillRect(cx, arrayY, cellW - 2, cellH);
            g2.setColor(border);
            g2.drawRect(cx, arrayY, cellW - 2, cellH);

            g2.setColor(text);
            String valStr = String.valueOf(binSearchArray[i]);
            int labelW = g2.getFontMetrics().stringWidth(valStr);
            g2.drawString(valStr, cx + (cellW - labelW) / 2, arrayY + 18);

            // Draw index labels below
            g2.setColor(theme.textSecondary);
            String idxStr = String.valueOf(i);
            int idxW = g2.getFontMetrics().stringWidth(idxStr);
            g2.drawString(idxStr, cx + (cellW - idxW) / 2, arrayY + cellH + 15);

            // Draw Low, High, Mid Pointer pointers
            if (i == binSearchLow) {
                g2.setColor(theme.accent);
                g2.drawString("L", cx + (cellW - 5) / 2, arrayY - 10);
            }
            if (i == binSearchHigh) {
                g2.setColor(theme.danger);
                g2.drawString("H", cx + (cellW - 5) / 2, arrayY - 24);
            }
            if (i == binSearchMid) {
                g2.setColor(theme.warning);
                g2.drawString("M", cx + (cellW - 5) / 2, arrayY - 38);
            }
        }

        // Draw Key label
        g2.setColor(theme.textPrimary);
        g2.setFont(theme.headerFont);
        g2.drawString("Searching for key: " + binSearchKey, rx + 40, ry + 40);
    }
}
