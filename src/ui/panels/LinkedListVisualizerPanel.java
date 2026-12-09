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
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Line2D;
import java.util.List;
import java.util.Random;

import model.AlgorithmState;
import animation.AnimationController;
import algorithms.linkedlist.LinkedListModel;
import algorithms.linkedlist.LinkedListModel.Node;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;

/**
 * Interactive visualizer panel for Singly Linked List operations.
 * Animates pointer adjustments, traversals, and node structural changes.
 */
public class LinkedListVisualizerPanel extends VisualizerPanel {

    private final LinkedListModel model;
    private final AnimationController animator;

    // Controls
    private JComboBox<String> opSelector;
    private JTextField inputField;
    private ModernButton runButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;

    // Execution highlighting pointers
    private volatile Node activeCurr = null;
    private volatile Node activePrev = null;
    private volatile Node activeNext = null;
    private volatile Node tempNode = null; // Node currently being inserted
    private volatile int searchTarget = -1;
    private volatile boolean searchSuccess = false;

    public LinkedListVisualizerPanel() {
        super(new AlgorithmState());
        this.model = new LinkedListModel();
        
        this.showComparisons = false;
        this.showSwaps = false;
        this.showOperations = true; // Size display

        this.animator = new AnimationController();
        this.animator.setStepCallback(this::repaint);
        this.animator.addStateListener(this::onAnimatorStateChanged);

        // Prepopulate with a few nodes
        Node n1 = new Node(12);
        Node n2 = new Node(35);
        Node n3 = new Node(88);
        n1.next = n2;
        n2.next = n3;
        model.setHead(n1);
        state.setOperations(3);

        initializeControls();
        updateActiveAlgorithmDetails();
    }

    private void initializeControls() {
        opSelector = new JComboBox<>(new String[]{
            "Insert Head", "Insert Tail", "Delete Value", "Search Value", "Reverse List"
        });
        opSelector.setPreferredSize(new Dimension(140, 36));
        opSelector.addActionListener(e -> updateActiveAlgorithmDetails());
        controlBar.add(opSelector);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        JLabel valLabel = new JLabel("Value: ");
        controlBar.add(valLabel);

        inputField = new JTextField(String.valueOf(new Random().nextInt(90) + 10));
        inputField.setPreferredSize(new Dimension(50, 36));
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
        resetButton.addActionListener(e -> resetListState());
        controlBar.add(resetButton);

        ThemeManager.addThemeChangeListener(t -> {
            valLabel.setFont(t.bodyFont);
            valLabel.setForeground(t.textSecondary);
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
        if (op != null && !op.equals("Reverse List")) {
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
        clearPointers();
        state.startTimer();

        final int finalVal = val;
        animator.start(() -> {
            try {
                if (op.equals("Insert Head")) {
                    runInsertHead(finalVal);
                } else if (op.equals("Insert Tail")) {
                    runInsertTail(finalVal);
                } else if (op.equals("Delete Value")) {
                    runDeleteValue(finalVal);
                } else if (op.equals("Search Value")) {
                    runSearchValue(finalVal);
                } else if (op.equals("Reverse List")) {
                    runReverseList();
                }
            } catch (InterruptedException e) {
                // Stopped/Interrupted
            }
        });
    }

    private void runInsertHead(int val) throws InterruptedException {
        logStep("Creating new Node with value " + val);
        highlightLine(8);
        tempNode = new Node(val);
        animator.checkPauseAndDelay();

        logStep("Setting node.next = head");
        highlightLine(9);
        tempNode.next = model.getHead();
        animator.checkPauseAndDelay();

        logStep("Updating head to point to the new Node");
        highlightLine(10);
        model.setHead(tempNode);
        tempNode = null;
        animator.checkPauseAndDelay();

        logStep("Insert Head completed successfully.");
        clearPointers();
    }

    private void runInsertTail(int val) throws InterruptedException {
        logStep("Creating new Node with value " + val);
        highlightLine(13);
        tempNode = new Node(val);
        animator.checkPauseAndDelay();

        highlightLine(14);
        animator.checkPauseAndDelay();
        if (model.getHead() == null) {
            logStep("List is empty. Setting head = node.");
            model.setHead(tempNode);
            tempNode = null;
            animator.checkPauseAndDelay();
            return;
        }

        logStep("Traversing list to find the tail node...");
        highlightLine(15);
        activeCurr = model.getHead();
        animator.checkPauseAndDelay();

        while (activeCurr.next != null) {
            highlightLine(16);
            activeCurr = activeCurr.next;
            logStep("Moved curr to value " + activeCurr.value);
            animator.checkPauseAndDelay();
        }

        logStep("Found tail: setting curr.next = node");
        highlightLine(17);
        activeCurr.next = tempNode;
        tempNode = null;
        animator.checkPauseAndDelay();

        logStep("Insert Tail completed successfully.");
        clearPointers();
    }

    private void runDeleteValue(int val) throws InterruptedException {
        highlightLine(20);
        animator.checkPauseAndDelay();
        if (model.getHead() == null) {
            logStep("List is empty. Nothing to delete.");
            return;
        }

        highlightLine(21);
        animator.checkPauseAndDelay();
        if (model.getHead().value == val) {
            logStep("Target matches head. Updating head = head.next.");
            activeCurr = model.getHead();
            animator.checkPauseAndDelay();
            model.setHead(model.getHead().next);
            animator.checkPauseAndDelay();
            logStep("Deleted head node containing " + val);
            clearPointers();
            return;
        }

        highlightLine(22);
        activeCurr = model.getHead();
        logStep("Setting curr = head");
        animator.checkPauseAndDelay();

        while (activeCurr.next != null && activeCurr.next.value != val) {
            highlightLine(23);
            activeCurr = activeCurr.next;
            logStep("Traversing: curr is at value " + activeCurr.value);
            animator.checkPauseAndDelay();
        }

        highlightLine(25);
        animator.checkPauseAndDelay();
        if (activeCurr.next != null) {
            logStep("Found value " + val + " at curr.next. Bypassing node: curr.next = curr.next.next.");
            activeNext = activeCurr.next; // highlight node to be deleted
            animator.checkPauseAndDelay();
            activeCurr.next = activeCurr.next.next;
            animator.checkPauseAndDelay();
            logStep("Deleted node containing " + val);
        } else {
            logStep("Target value " + val + " was not found in the list.");
        }
        clearPointers();
    }

    private void runSearchValue(int val) throws InterruptedException {
        searchTarget = val;
        searchSuccess = false;
        
        logStep("Initializing traversal pointer: curr = head");
        highlightLine(22);
        activeCurr = model.getHead();
        animator.checkPauseAndDelay();

        while (activeCurr != null) {
            logStep("Comparing curr.val (" + activeCurr.value + ") with target " + val);
            highlightLine(23);
            animator.checkPauseAndDelay();
            
            if (activeCurr.value == val) {
                logStep("Success! Found match at node " + activeCurr.value);
                searchSuccess = true;
                highlightLine(24);
                animator.checkPauseAndDelay();
                clearPointers();
                return;
            }

            logStep("Match not found, moving to curr.next");
            highlightLine(23);
            activeCurr = activeCurr.next;
            animator.checkPauseAndDelay();
        }

        logStep("Search completed. Target " + val + " was not found in the list.");
        clearPointers();
    }

    private void runReverseList() throws InterruptedException {
        logStep("Starting list reversal. Initializing pointers.");
        highlightLine(29);
        activePrev = null;
        activeCurr = model.getHead();
        activeNext = null;
        animator.checkPauseAndDelay();

        while (activeCurr != null) {
            logStep("Storing next node: next = curr.next");
            highlightLine(31);
            activeNext = activeCurr.next;
            animator.checkPauseAndDelay();

            logStep("Reversing connection: curr.next = prev");
            highlightLine(32);
            activeCurr.next = activePrev;
            animator.checkPauseAndDelay();

            logStep("Advancing pointers: prev = curr");
            highlightLine(33);
            activePrev = activeCurr;
            animator.checkPauseAndDelay();

            logStep("Advancing pointers: curr = next");
            highlightLine(34);
            activeCurr = activeNext;
            animator.checkPauseAndDelay();
        }

        logStep("Updating list head = prev");
        highlightLine(36);
        model.setHead(activePrev);
        animator.checkPauseAndDelay();

        logStep("Reversal complete!");
        clearPointers();
    }

    private void clearPointers() {
        activeCurr = null;
        activePrev = null;
        activeNext = null;
        tempNode = null;
        searchTarget = -1;
        searchSuccess = false;
        state.setOperations(model.size());
        repaint();
    }

    private void resetListState() {
        animator.stop();
        model.clear();
        clearPointers();
        bottomDetails.clearLog();
        state.reset();
        
        // Re-inject default list
        Node n1 = new Node(12);
        Node n2 = new Node(35);
        Node n3 = new Node(88);
        n1.next = n2;
        n2.next = n3;
        model.setHead(n1);
        state.setOperations(3);
        
        inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        repaint();
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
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
        String name = "Linked List";
        String explanationHtml = "<h3>Singly Linked List</h3>" +
                "<p>A Linked List is a linear data structure where elements are stored in nodes. " +
                "Each node contains a data value and a pointer reference to the next node in sequence.</p>";
        String pseudoCode = "class Node {\n" +
                "   int value\n" +
                "   Node next\n" +
                "}\n" +
                "\n" +
                "procedure insertHead(val)\n" +
                "   node = new Node(val)\n" +
                "   node.next = head\n" +
                "   head = node\n" +
                "end procedure";

        updateAlgorithmDetails(name, explanationHtml, pseudoCode,
                               "O(1)", "O(n)", "O(n)", "O(n)",
                               "Medium", "N/A", "Yes", getJavaCode());
    }

    private String getJavaCode() {
        return "public class LinkedList {\n" +
               "    Node head = null;\n" +
               "    \n" +
               "    public void insertHead(int val) {\n" +
               "        Node node = new Node(val);\n" +
               "        node.next = head;\n" +
               "        head = node;\n" +
               "    }\n" +
               "    \n" +
               "    public void insertTail(int val) {\n" +
               "        Node node = new Node(val);\n" +
               "        if (head == null) { head = node; return; }\n" +
               "        Node curr = head;\n" +
               "        while (curr.next != null) curr = curr.next;\n" +
               "        curr.next = node;\n" +
               "    }\n" +
               "    \n" +
               "    public void delete(int val) {\n" +
               "        if (head == null) return;\n" +
               "        if (head.value == val) { head = head.next; return; }\n" +
               "        Node curr = head;\n" +
               "        while (curr.next != null && curr.next.value != val) {\n" +
               "            curr = curr.next;\n" +
               "        }\n" +
               "        if (curr.next != null) curr.next = curr.next.next;\n" +
               "    }\n" +
               "    \n" +
               "    public void reverse() {\n" +
               "        Node prev = null, curr = head, next = null;\n" +
               "        while (curr != null) {\n" +
               "            next = curr.next;\n" +
               "            curr.next = prev;\n" +
               "            prev = curr;\n" +
               "            curr = next;\n" +
               "        }\n" +
               "        head = prev;\n" +
               "    }\n" +
               "}";
    }

    @Override
    protected void paintVisualizer(Graphics2D g2, int w, int h) {
        Theme theme = ThemeManager.getCurrentTheme();

        // Workspace background card
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        // Nodes parameters
        int nodeW = 60;
        int nodeH = 40;
        int gap = 45;
        
        int startX = 50;
        int startY = h / 2 - nodeH / 2;

        // Traverse & draw linked nodes
        Node head = model.getHead();
        Node curr = head;
        int count = 0;

        // If there's a floating tempNode being initialized, draw it above
        if (tempNode != null) {
            int tx = w / 2 - nodeW / 2;
            int ty = startY - 70;
            drawNodeCard(g2, tx, ty, nodeW, nodeH, tempNode.value, theme.info, "new node");
            
            // Draw connection line if tempNode.next is set
            if (tempNode.next != null) {
                // find index of head or target
                int targetX = startX;
                int targetY = startY;
                g2.setColor(theme.accent);
                g2.setStroke(new BasicStroke(2.0f));
                drawArrow(g2, tx + nodeW / 2, ty + nodeH, targetX + nodeW / 2, targetY);
            }
        }

        while (curr != null) {
            int nx = startX + count * (nodeW + gap);
            int ny = startY;

            // Decide background color based on pointer highlights
            Color bg = theme.surface.brighter();
            String label = "";

            if (curr == activeCurr) {
                bg = theme.warning; // amber for active curr
                label = "curr";
            }
            if (curr == activePrev) {
                bg = theme.accent; // indigo for prev
                label = "prev";
            }
            if (curr == activeNext) {
                bg = theme.danger; // red for next
                label = "next";
            }
            if (searchTarget != -1 && curr.value == searchTarget) {
                bg = searchSuccess ? theme.success : theme.warning;
                label = searchSuccess ? "MATCH!" : "comparing";
            }

            drawNodeCard(g2, nx, ny, nodeW, nodeH, curr.value, bg, label);

            // Draw link pointer arrow to next node
            if (curr.next != null) {
                int axStart = nx + nodeW;
                int ayStart = ny + nodeH / 2;
                int axEnd = nx + nodeW + gap;
                int ayEnd = ny + nodeH / 2;

                g2.setColor(theme.textSecondary);
                g2.setStroke(new BasicStroke(2.0f));
                drawArrow(g2, axStart, ayStart, axEnd, ayEnd);
            } else {
                // Draw NULL/Slash indicator
                g2.setColor(theme.danger);
                g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
                g2.drawString("NULL", nx + nodeW + 8, ny + nodeH / 2 + 4);
            }

            curr = curr.next;
            count++;
        }
        
        // Draw head label
        if (head != null) {
            g2.setColor(theme.success);
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
            g2.drawString("HEAD", startX + 10, startY - 8);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(startX + 25, startY - 6, startX + 25, startY);
        }
    }

    private void drawNodeCard(Graphics2D g2, int x, int y, int w, int h, int val, Color bg, String pointerLabel) {
        Theme theme = ThemeManager.getCurrentTheme();
        RoundRectangle2D.Double shape = new RoundRectangle2D.Double(x, y, w, h, 8, 8);

        g2.setColor(bg);
        g2.fill(shape);
        g2.setColor(theme.border);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(shape);

        // Draw value
        g2.setFont(theme.headerFont);
        g2.setColor(bg == theme.surface.brighter() ? theme.textPrimary : Color.WHITE);
        String valStr = String.valueOf(val);
        int tw = g2.getFontMetrics().stringWidth(valStr);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(valStr, x + (w - tw) / 2, y + (h + th) / 2 - 2);

        // Draw pointer label
        if (!pointerLabel.isEmpty()) {
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
            g2.setColor(theme.accent);
            g2.drawString(pointerLabel, x, y + h + 14);
        }
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        g2.drawLine(x1, y1, x2, y2);
        
        // Calculate arrow tip directions
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int barb = 8; // Size of arrow barbs
        
        int bx1 = (int) (x2 - barb * Math.cos(angle - Math.PI / 6));
        int by1 = (int) (y2 - barb * Math.sin(angle - Math.PI / 6));
        int bx2 = (int) (x2 - barb * Math.cos(angle + Math.PI / 6));
        int by2 = (int) (y2 - barb * Math.sin(angle + Math.PI / 6));
        
        g2.drawLine(x2, y2, bx1, by1);
        g2.drawLine(x2, y2, bx2, by2);
    }
}
