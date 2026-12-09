package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import model.AlgorithmState;
import animation.AnimationController;
import algorithms.tree.TreeModel;
import algorithms.tree.TreeModel.Node;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;

/**
 * Interactive visualizer panel for Binary Search Trees (BST) and self-balancing AVL Trees.
 */
public class BinaryTreeVisualizerPanel extends VisualizerPanel {

    private final TreeModel model;
    private final AnimationController animator;

    // Controls
    private JComboBox<String> modeSelector; // BST vs AVL
    private JComboBox<String> opSelector;   // Insert, Search, Traverse (In/Pre/Post)
    private JTextField inputField;
    private ModernButton runButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;

    // Highlighting variables
    private volatile Node activeNode = null;
    private volatile Node balanceCheckNode = null;
    private final List<Integer> traversalPath = new ArrayList<>();
    private boolean isAVLMode = false;

    public BinaryTreeVisualizerPanel() {
        super(new AlgorithmState());
        this.model = new TreeModel();
        
        this.showComparisons = true;
        this.showSwaps = false;
        this.showOperations = true; // Use operations for tree height

        this.animator = new AnimationController();
        this.animator.setStepCallback(this::repaint);
        this.animator.addStateListener(this::onAnimatorStateChanged);

        // Prepopulate with a balanced BST
        // 50, 30, 70, 20, 40, 60, 80
        model.setRoot(new Node(50));
        model.getRoot().left = new Node(30);
        model.getRoot().right = new Node(70);
        model.getRoot().left.left = new Node(20);
        model.getRoot().left.right = new Node(40);
        model.getRoot().right.left = new Node(60);
        model.getRoot().right.right = new Node(80);
        state.setOperations(3); // Height of tree is 3

        initializeControls();
        updateActiveAlgorithmDetails();
    }

    private void initializeControls() {
        modeSelector = new JComboBox<>(new String[]{"BST Mode", "AVL Mode"});
        modeSelector.setPreferredSize(new Dimension(100, 36));
        modeSelector.addActionListener(e -> {
            isAVLMode = modeSelector.getSelectedIndex() == 1;
            resetTreeState();
            updateActiveAlgorithmDetails();
        });
        controlBar.add(modeSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        opSelector = new JComboBox<>(new String[]{
            "Insert Node", "Search Node", "Inorder Traverse", "Preorder Traverse", "Postorder Traverse"
        });
        opSelector.setPreferredSize(new Dimension(140, 36));
        opSelector.addActionListener(e -> updateActiveAlgorithmDetails());
        controlBar.add(opSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel valLabel = new JLabel("Val: ");
        controlBar.add(valLabel);

        inputField = new JTextField(String.valueOf(new Random().nextInt(90) + 10));
        inputField.setPreferredSize(new Dimension(40, 36));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(inputField);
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
        resetButton.addActionListener(e -> resetTreeState());
        controlBar.add(resetButton);

        ThemeManager.addThemeChangeListener(t -> {
            valLabel.setFont(t.bodyFont);
            valLabel.setForeground(t.textSecondary);
            modeSelector.setFont(t.bodyFont);
            opSelector.setFont(t.bodyFont);
            inputField.setFont(t.bodyFont);
        });
    }

    private void startOperation() {
        if (animator.isPaused()) {
            animator.resume();
            return;
        }

        int val = -1;
        String op = (String) opSelector.getSelectedItem();
        if (op != null && !op.startsWith("Inorder") && !op.startsWith("Preorder") && !op.startsWith("Postorder")) {
            try {
                val = Integer.parseInt(inputField.getText().trim());
                if (val < 10 || val > 99) {
                    logStep("Value must be an integer between 10 and 99.");
                    return;
                }
            } catch (NumberFormatException e) {
                logStep("Please enter a valid integer (10-99).");
                return;
            }
        }

        bottomDetails.clearLog();
        traversalPath.clear();
        clearPointers();
        state.startTimer();

        final int finalVal = val;
        animator.start(() -> {
            try {
                if (op.equals("Insert Node")) {
                    if (isAVLMode) {
                        model.setRoot(runInsertAVL(model.getRoot(), finalVal));
                    } else {
                        model.setRoot(runInsertBST(model.getRoot(), finalVal));
                    }
                } else if (op.equals("Search Node")) {
                    runSearchBST(model.getRoot(), finalVal);
                } else if (op.startsWith("Inorder")) {
                    runInorder(model.getRoot());
                } else if (op.startsWith("Preorder")) {
                    runPreorder(model.getRoot());
                } else if (op.startsWith("Postorder")) {
                    runPostorder(model.getRoot());
                }
            } catch (InterruptedException e) {
                // Interrupted
            } finally {
                clearPointers();
            }
        });
    }

    private Node runInsertBST(Node node, int val) throws InterruptedException {
        highlightLine(4);
        if (node == null) {
            logStep("Target position is null. Creating new Node " + val);
            highlightLine(5);
            animator.checkPauseAndDelay();
            return new Node(val);
        }

        activeNode = node;
        logStep("Comparing node value " + node.value + " with insertion value " + val);
        state.incrementComparisons();
        animator.checkPauseAndDelay();

        if (val < node.value) {
            logStep(val + " < " + node.value + ". Traversing left child.");
            highlightLine(7);
            animator.checkPauseAndDelay();
            node.left = runInsertBST(node.left, val);
        } else if (val > node.value) {
            logStep(val + " > " + node.value + ". Traversing right child.");
            highlightLine(9);
            animator.checkPauseAndDelay();
            node.right = runInsertBST(node.right, val);
        } else {
            logStep("Value " + val + " already exists in the tree. Ignoring.");
        }
        
        return node;
    }

    private Node runInsertAVL(Node node, int val) throws InterruptedException {
        // Step 1: Standard BST insertion
        highlightLine(2);
        if (node == null) {
            logStep("Target position is null. Creating new Node " + val);
            animator.checkPauseAndDelay();
            return new Node(val);
        }

        activeNode = node;
        logStep("BST Step: Comparing node value " + node.value + " with insertion value " + val);
        state.incrementComparisons();
        animator.checkPauseAndDelay();

        if (val < node.value) {
            node.left = runInsertAVL(node.left, val);
        } else if (val > node.value) {
            node.right = runInsertAVL(node.right, val);
        } else {
            return node;
        }

        // Step 2: Update height
        node.height = Math.max(model.getHeight(node.left), model.getHeight(node.right)) + 1;
        
        // Step 3: Get Balance Factor
        balanceCheckNode = node;
        int balance = model.getBalanceFactor(node);
        logStep("Updating height of node " + node.value + " to " + node.height + ". Balance factor: " + balance);
        highlightLine(8);
        animator.checkPauseAndDelay();

        // 4 cases of rotation
        // Left Left Case
        if (balance > 1 && val < node.left.value) {
            logStep("Balance is " + balance + " (> 1) and value < node.left.value. Applying Single Right Rotation!");
            highlightLine(11);
            animator.checkPauseAndDelay();
            return model.rightRotate(node);
        }

        // Right Right Case
        if (balance < -1 && val > node.right.value) {
            logStep("Balance is " + balance + " (< -1) and value > node.right.value. Applying Single Left Rotation!");
            highlightLine(15);
            animator.checkPauseAndDelay();
            return model.leftRotate(node);
        }

        // Left Right Case
        if (balance > 1 && val > node.left.value) {
            logStep("Balance is " + balance + " (> 1) and value > node.left.value. Applying Double Left-Right Rotation!");
            highlightLine(19);
            animator.checkPauseAndDelay();
            node.left = model.leftRotate(node.left);
            animator.checkPauseAndDelay();
            return model.rightRotate(node);
        }

        // Right Left Case
        if (balance < -1 && val < node.right.value) {
            logStep("Balance is " + balance + " (< -1) and value < node.right.value. Applying Double Right-Left Rotation!");
            highlightLine(24);
            animator.checkPauseAndDelay();
            node.right = model.rightRotate(node.right);
            animator.checkPauseAndDelay();
            return model.leftRotate(node);
        }

        return node;
    }

    private boolean runSearchBST(Node node, int val) throws InterruptedException {
        highlightLine(4);
        if (node == null) {
            logStep("Reached null node. Target " + val + " not found.");
            animator.checkPauseAndDelay();
            return false;
        }

        activeNode = node;
        logStep("Comparing node " + node.value + " with target key " + val);
        state.incrementComparisons();
        animator.checkPauseAndDelay();

        if (node.value == val) {
            logStep("Success! Target key " + val + " found at node.");
            highlightLine(5);
            animator.checkPauseAndDelay();
            return true;
        }

        if (val < node.value) {
            logStep(val + " < " + node.value + ". Traversing left child.");
            highlightLine(7);
            animator.checkPauseAndDelay();
            return runSearchBST(node.left, val);
        } else {
            logStep(val + " > " + node.value + ". Traversing right child.");
            highlightLine(9);
            animator.checkPauseAndDelay();
            return runSearchBST(node.right, val);
        }
    }

    private void runInorder(Node node) throws InterruptedException {
        if (node == null) return;
        
        highlightLine(2); // inorder(left)
        runInorder(node.left);
        
        activeNode = node;
        logStep("Visiting node " + node.value + " (Inorder traversal)");
        highlightLine(3); // visit(node)
        traversalPath.add(node.value);
        animator.checkPauseAndDelay();
        
        highlightLine(4); // inorder(right)
        runInorder(node.right);
    }

    private void runPreorder(Node node) throws InterruptedException {
        if (node == null) return;
        
        activeNode = node;
        logStep("Visiting node " + node.value + " (Preorder traversal)");
        highlightLine(2); // visit(node)
        traversalPath.add(node.value);
        animator.checkPauseAndDelay();
        
        highlightLine(3); // preorder(left)
        runPreorder(node.left);
        
        highlightLine(4); // preorder(right)
        runPreorder(node.right);
    }

    private void runPostorder(Node node) throws InterruptedException {
        if (node == null) return;
        
        highlightLine(2); // postorder(left)
        runPostorder(node.left);
        
        highlightLine(3); // postorder(right)
        runPostorder(node.right);
        
        activeNode = node;
        logStep("Visiting node " + node.value + " (Postorder traversal)");
        highlightLine(4); // visit(node)
        traversalPath.add(node.value);
        animator.checkPauseAndDelay();
    }

    private void clearPointers() {
        activeNode = null;
        balanceCheckNode = null;
        state.setOperations(model.getHeight(model.getRoot()));
        repaint();
    }

    private void resetTreeState() {
        animator.stop();
        model.clear();
        clearPointers();
        traversalPath.clear();
        bottomDetails.clearLog();
        state.reset();

        // Default BST/AVL tree configurations
        if (isAVLMode) {
            model.setRoot(new Node(40));
            model.getRoot().left = new Node(20);
            model.getRoot().right = new Node(60);
        } else {
            model.setRoot(new Node(50));
            model.getRoot().left = new Node(30);
            model.getRoot().right = new Node(70);
            model.getRoot().left.left = new Node(20);
            model.getRoot().left.right = new Node(40);
            model.getRoot().right.left = new Node(60);
            model.getRoot().right.right = new Node(80);
        }
        state.setOperations(model.getHeight(model.getRoot()));
        inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        repaint();
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            modeSelector.setEnabled(!running);
            opSelector.setEnabled(!running);
            inputField.setEditable(!running);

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
        String name = isAVLMode ? "AVL Tree" : "Binary Search Tree";
        String explanationHtml = isAVLMode ?
                "<h3>AVL Tree (Self-Balancing BST)</h3>" +
                "<p>An AVL Tree maintains balance by ensuring that the difference in heights of left and right subtrees " +
                "of any node is at most 1. Rebalancing is achieved through Left and Right rotations.</p>" :
                "<h3>Binary Search Tree (BST)</h3>" +
                "<p>A Binary Search Tree is a node-based binary tree data structure where the left subtree contains " +
                "nodes with values less than the parent, and the right contains values greater.</p>";

        String pseudoCode = isAVLMode ?
                "procedure insertAVL(node, val)\n" +
                "   node = insertBST(node, val)\n" +
                "   balance = getBalance(node)\n" +
                "   if balance > 1 and val < node.left: rightRotate(node)\n" +
                "   if balance < -1 and val > node.right: leftRotate(node)\n" +
                "end procedure" :
                "procedure insertBST(node, val)\n" +
                "   if node is null: return new Node(val)\n" +
                "   if val < node.value: node.left = insertBST(node.left, val)\n" +
                "   else: node.right = insertBST(node.right, val)\n" +
                "   return node\n" +
                "end procedure";

        updateAlgorithmDetails(name, explanationHtml, pseudoCode,
                               isAVLMode ? "O(log n)" : "O(log n)",
                               isAVLMode ? "O(log n)" : "O(log n)",
                               isAVLMode ? "O(log n)" : "O(n)",
                               isAVLMode ? "O(n)" : "O(n)",
                               isAVLMode ? "Hard" : "Medium",
                               "N/A", "Yes", getJavaCode());
    }

    private String getJavaCode() {
        String op = (String) opSelector.getSelectedItem();
        if (op != null && op.contains("Traverse")) {
            return "public void inorder(Node node) {\n" +
                   "    if (node == null) return;\n" +
                   "    inorder(node.left);\n" +
                   "    visit(node.value);\n" +
                   "    inorder(node.right);\n" +
                   "}\n" +
                   "public void preorder(Node node) {\n" +
                   "    if (node == null) return;\n" +
                   "    visit(node.value);\n" +
                   "    preorder(node.left);\n" +
                   "    preorder(node.right);\n" +
                   "}\n" +
                   "public void postorder(Node node) {\n" +
                   "    if (node == null) return;\n" +
                   "    postorder(node.left);\n" +
                   "    postorder(node.right);\n" +
                   "    visit(node.value);\n" +
                   "}";
        }
        
        if (isAVLMode) {
            return "public Node insertAVL(Node node, int val) {\n" +
                   "    if (node == null) return new Node(val);\n" +
                   "    if (val < node.value) node.left = insertAVL(node.left, val);\n" +
                   "    else if (val > node.value) node.right = insertAVL(node.right, val);\n" +
                   "    else return node;\n" +
                   "    node.height = 1 + Math.max(height(node.left), height(node.right));\n" +
                   "    int balance = getBalanceFactor(node);\n" +
                   "    // Case 1: Left Left\n" +
                   "    if (balance > 1 && val < node.left.value)\n" +
                   "        return rightRotate(node);\n" +
                   "    // Case 2: Right Right\n" +
                   "    if (balance < -1 && val > node.right.value)\n" +
                   "        return leftRotate(node);\n" +
                   "    // Case 3: Left Right\n" +
                   "    if (balance > 1 && val > node.left.value) {\n" +
                   "        node.left = leftRotate(node.left);\n" +
                   "        return rightRotate(node);\n" +
                   "    }\n" +
                   "    // Case 4: Right Left\n" +
                   "    if (balance < -1 && val < node.right.value) {\n" +
                   "        node.right = rightRotate(node.right);\n" +
                   "        return leftRotate(node);\n" +
                   "    }\n" +
                   "    return node;\n" +
                   "}";
        } else {
            return "public Node insertBST(Node node, int val) {\n" +
                   "    if (node == null) {\n" +
                   "        return new Node(val);\n" +
                   "    }\n" +
                   "    if (val < node.value) {\n" +
                   "        node.left = insertBST(node.left, val);\n" +
                   "    } else if (val > node.value) {\n" +
                   "        node.right = insertBST(node.right, val);\n" +
                   "    }\n" +
                   "    return node;\n" +
                   "}";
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

        // Recursive tree rendering start
        Node root = model.getRoot();
        if (root != null) {
            int rootX = w / 2;
            int rootY = 70;
            int initialHGap = w / 4 - 10;
            int vGap = 55;
            
            drawTreeNodes(g2, root, rootX, rootY, initialHGap, vGap, theme);
        }

        // Draw traversal path values list at the bottom of the canvas
        if (!traversalPath.isEmpty()) {
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
            g2.setColor(theme.accent);
            g2.drawString("TRAVERSAL SEQUENCE:", 30, h - 35);
            
            g2.setFont(theme.headerFont.deriveFont(13f));
            g2.setColor(theme.textPrimary);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < traversalPath.size(); i++) {
                sb.append(traversalPath.get(i));
                if (i < traversalPath.size() - 1) sb.append(" ➔ ");
            }
            g2.drawString(sb.toString(), 200, h - 35);
        }
    }

    private void drawTreeNodes(Graphics2D g2, Node node, int x, int y, int hGap, int vGap, Theme theme) {
        if (node == null) return;

        int rad = 36;

        // Connections to children
        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(theme.textSecondary);

        if (node.left != null) {
            int lx = x - hGap;
            int ly = y + vGap;
            g2.drawLine(x, y + rad / 2, lx, ly - rad / 2);
            drawTreeNodes(g2, node.left, lx, ly, hGap / 2 + 5, vGap, theme);
        }

        if (node.right != null) {
            int rx = x + hGap;
            int ry = y + vGap;
            g2.drawLine(x, y + rad / 2, rx, ry - rad / 2);
            drawTreeNodes(g2, node.right, rx, ry, hGap / 2 + 5, vGap, theme);
        }

        // Determine node styling
        Color bg = theme.surface.brighter();
        Color outline = theme.border;
        Color text = theme.textPrimary;

        if (node == activeNode) {
            bg = theme.warning; // amber for active scan node
            text = Color.WHITE;
            RenderUtils.drawGlow(g2, new Ellipse2D.Double(x - rad/2, y - rad/2, rad, rad), theme.warning, 6);
        } else if (node == balanceCheckNode) {
            bg = theme.info; // cyan for balance calculations
            text = Color.WHITE;
        }

        // Draw node circle
        g2.setColor(bg);
        g2.fillOval(x - rad / 2, y - rad / 2, rad, rad);
        
        g2.setColor(outline);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(x - rad / 2, y - rad / 2, rad, rad);

        // Draw value inside
        g2.setFont(theme.headerFont.deriveFont(12f));
        g2.setColor(text);
        String valStr = String.valueOf(node.value);
        int tw = g2.getFontMetrics().stringWidth(valStr);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(valStr, x - tw / 2, y + th / 2 - 2);

        // AVL Height indicator above node
        if (isAVLMode) {
            g2.setFont(theme.bodyFont.deriveFont(9f));
            g2.setColor(theme.textSecondary);
            String htStr = "h=" + node.height;
            int hw = g2.getFontMetrics().stringWidth(htStr);
            g2.drawString(htStr, x - hw / 2, y - rad / 2 - 4);
        }
    }
}
