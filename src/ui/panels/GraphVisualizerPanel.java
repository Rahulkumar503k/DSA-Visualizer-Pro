package ui.panels;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JSlider;
import javax.swing.JOptionPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.geom.Ellipse2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Stack;

import model.AlgorithmState;
import animation.AnimationController;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import ui.components.ModernSliderUI;

/**
 * Interactive visualizer panel for Graph Algorithms (BFS and DFS).
 */
public class GraphVisualizerPanel extends VisualizerPanel {

    public static class Node {
        public String name;
        public int x, y;
        public Node(String name, int x, int y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    public static class Edge {
        public Node source;
        public Node destination;
        public int weight;
        public Edge(Node source, Node destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final AnimationController animator;

    // Controls
    private JComboBox<String> algoSelector;
    private JTextField startNodeField;
    private JComboBox<String> dirSelector;
    private JComboBox<String> weightSelector;
    private JSlider speedSlider;
    private ModernButton runButton;
    private ModernButton pauseButton;
    private ModernButton stepButton;
    private ModernButton resetButton;

    // Mouse Interaction
    private Node selectedNode = null;
    private Node drawingEdgeFrom = null;
    private Point dragPoint = null;

    // Highlight arrays for animation
    private volatile Node activeNode = null;
    private final Set<Node> visitedNodes = new HashSet<>();
    private volatile Edge activeEdge = null;
    private boolean isDirected = false;
    private boolean isWeighted = false;

    private static final int NODE_RADIUS = 20;

    public GraphVisualizerPanel() {
        super(new AlgorithmState());
        
        this.showComparisons = false;
        this.showSwaps = false;
        this.showOperations = true; // Shows visited count/steps

        this.animator = new AnimationController();
        this.animator.setStepCallback(this::repaint);
        this.animator.addStateListener(this::onAnimatorStateChanged);

        // Prepopulate with a default Graph (A, B, C, D, E)
        Node nA = new Node("A", 150, 150);
        Node nB = new Node("B", 350, 100);
        Node nC = new Node("C", 250, 250);
        Node nD = new Node("D", 100, 350);
        Node nE = new Node("E", 400, 300);
        nodes.add(nA);
        nodes.add(nB);
        nodes.add(nC);
        nodes.add(nD);
        nodes.add(nE);

        edges.add(new Edge(nA, nB, 4));
        edges.add(new Edge(nA, nC, 2));
        edges.add(new Edge(nB, nC, 1));
        edges.add(new Edge(nC, nD, 5));
        edges.add(new Edge(nC, nE, 3));
        edges.add(new Edge(nD, nE, 1));

        initializeControls();
        setupMouseListeners();
        updateActiveAlgorithmDetails();

        ThemeManager.addThemeChangeListener(t -> repaint());
    }

    private void initializeControls() {
        algoSelector = new JComboBox<>(new String[]{"BFS (Breadth First)", "DFS (Depth First)"});
        algoSelector.setPreferredSize(new Dimension(140, 36));
        algoSelector.addActionListener(e -> updateActiveAlgorithmDetails());
        controlBar.add(algoSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel startLabel = new JLabel("Start: ");
        controlBar.add(startLabel);

        startNodeField = new JTextField("A");
        startNodeField.setPreferredSize(new Dimension(30, 36));
        startNodeField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(startNodeField);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        dirSelector = new JComboBox<>(new String[]{"Undirected", "Directed"});
        dirSelector.setPreferredSize(new Dimension(100, 36));
        dirSelector.addActionListener(e -> {
            isDirected = dirSelector.getSelectedIndex() == 1;
            repaint();
        });
        controlBar.add(dirSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        weightSelector = new JComboBox<>(new String[]{"Unweighted", "Weighted"});
        weightSelector.setPreferredSize(new Dimension(100, 36));
        weightSelector.addActionListener(e -> {
            isWeighted = weightSelector.getSelectedIndex() == 1;
            repaint();
        });
        controlBar.add(weightSelector);
        controlBar.add(Box.createRigidArea(new Dimension(12, 0)));

        JLabel speedLabel = new JLabel("Delay: ");
        controlBar.add(speedLabel);

        speedSlider = new JSlider(JSlider.HORIZONTAL, 10, 1000, animator.getDelay());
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
        resetButton.addActionListener(e -> resetGraphState());
        controlBar.add(resetButton);

        ThemeManager.addThemeChangeListener(t -> {
            startLabel.setFont(t.bodyFont);
            startLabel.setForeground(t.textSecondary);
            speedLabel.setFont(t.bodyFont);
            speedLabel.setForeground(t.textSecondary);
            algoSelector.setFont(t.bodyFont);
            dirSelector.setFont(t.bodyFont);
            weightSelector.setFont(t.bodyFont);
            startNodeField.setFont(t.bodyFont);
        });
    }

    private void setupMouseListeners() {
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (animator.isRunning()) return;

                Node clicked = findNodeAt(e.getX(), e.getY());
                if (clicked != null) {
                    if (e.isShiftDown()) {
                        drawingEdgeFrom = clicked;
                        dragPoint = e.getPoint();
                    } else if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
                        // Delete Node
                        nodes.remove(clicked);
                        edges.removeIf(edge -> edge.source == clicked || edge.destination == clicked);
                        repaint();
                    } else {
                        selectedNode = clicked;
                    }
                } else {
                    if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
                        // Check if clicked on edge to delete
                        Edge edge = findEdgeAt(e.getX(), e.getY());
                        if (edge != null) {
                            edges.remove(edge);
                            repaint();
                        }
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (drawingEdgeFrom != null) {
                    Node dest = findNodeAt(e.getX(), e.getY());
                    if (dest != null && dest != drawingEdgeFrom) {
                        int weight = 1;
                        if (isWeighted) {
                            String weightStr = JOptionPane.showInputDialog(GraphVisualizerPanel.this, 
                                "Enter Edge Weight (1-99):", "Add Edge", JOptionPane.QUESTION_MESSAGE);
                            try {
                                if (weightStr != null) {
                                    weight = Integer.parseInt(weightStr.trim());
                                    if (weight < 1) weight = 1;
                                } else {
                                    drawingEdgeFrom = null;
                                    dragPoint = null;
                                    repaint();
                                    return;
                                }
                            } catch (NumberFormatException ex) {
                                weight = 1;
                            }
                        }
                        addEdge(drawingEdgeFrom, dest, weight);
                    }
                    drawingEdgeFrom = null;
                    dragPoint = null;
                    repaint();
                }
                selectedNode = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (animator.isRunning()) return;

                if (e.getClickCount() == 2 && javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    // Double click to add node
                    if (findNodeAt(e.getX(), e.getY()) == null) {
                        nodes.add(new Node(getNextNodeName(), e.getX(), e.getY()));
                        repaint();
                    }
                }
            }
        });

        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (animator.isRunning()) return;

                if (drawingEdgeFrom != null) {
                    dragPoint = e.getPoint();
                    repaint();
                } else if (selectedNode != null) {
                    selectedNode.x = Math.max(NODE_RADIUS, Math.min(canvas.getWidth() - NODE_RADIUS, e.getX()));
                    selectedNode.y = Math.max(NODE_RADIUS, Math.min(canvas.getHeight() - NODE_RADIUS, e.getY()));
                    repaint();
                }
            }
        });
    }

    private Node findNodeAt(int x, int y) {
        for (Node n : nodes) {
            if (Math.hypot(n.x - x, n.y - y) <= NODE_RADIUS) {
                return n;
            }
        }
        return null;
    }

    private Edge findEdgeAt(int x, int y) {
        for (Edge e : edges) {
            double dist = linePointDistance(e.source.x, e.source.y, e.destination.x, e.destination.y, x, y);
            if (dist < 8) {
                return e;
            }
        }
        return null;
    }

    private double linePointDistance(int x1, int y1, int x2, int y2, int px, int py) {
        double l2 = (x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2);
        if (l2 == 0) return Math.hypot(px - x1, py - y1);
        double t = ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / l2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(px - (x1 + t * (x2 - x1)), py - (y1 + t * (y2 - y1)));
    }

    private String getNextNodeName() {
        char c = 'A';
        while (true) {
            String name = String.valueOf(c);
            boolean exists = false;
            for (Node n : nodes) {
                if (n.name.equals(name)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) return name;
            c++;
            if (c > 'Z') {
                return "Node" + (nodes.size() + 1);
            }
        }
    }

    private void addEdge(Node source, Node dest, int weight) {
        for (Edge e : edges) {
            if ((e.source == source && e.destination == dest) ||
                (!isDirected && e.source == dest && e.destination == source)) {
                e.weight = weight;
                return;
            }
        }
        edges.add(new Edge(source, dest, weight));
    }

    private void startAlgorithm() {
        if (animator.isPaused()) {
            animator.resume();
            return;
        }

        String startName = startNodeField.getText().trim().toUpperCase();
        Node startNode = null;
        for (Node n : nodes) {
            if (n.name.equalsIgnoreCase(startName)) {
                startNode = n;
                break;
            }
        }

        if (startNode == null) {
            logStep("Error: Node " + startName + " not found!");
            return;
        }

        visitedNodes.clear();
        activeNode = null;
        activeEdge = null;
        state.reset();
        state.startTimer();
        bottomDetails.clearLog();

        final Node rootNode = startNode;
        animator.start(() -> {
            try {
                if (algoSelector.getSelectedIndex() == 0) {
                    runBFS(rootNode);
                } else {
                    runDFS(rootNode);
                }
            } catch (InterruptedException e) {
                // Terminated
            } finally {
                activeNode = null;
                activeEdge = null;
                repaint();
            }
        });
    }

    private void resetGraphState() {
        animator.stop();
        activeNode = null;
        activeEdge = null;
        visitedNodes.clear();
        state.reset();
        bottomDetails.clearLog();
        repaint();
    }

    private void runBFS(Node start) throws InterruptedException {
        highlightLine(2);
        logStep("Initializing BFS traversal queue & visited tracker.");
        Queue<Node> queue = new LinkedList<>();
        Set<Node> visited = new HashSet<>();
        step();

        highlightLine(4);
        logStep("Adding start node " + start.name + " to traversal queue.");
        queue.add(start);
        visited.add(start);
        visitedNodes.add(start);
        activeNode = start;
        step();

        while (!queue.isEmpty()) {
            highlightLine(6);
            step();

            highlightLine(7);
            Node curr = queue.poll();
            activeNode = curr;
            logStep("Dequed Node: " + curr.name);
            step();

            highlightLine(8);
            logStep("Visiting Node: " + curr.name);
            state.incrementOperations();
            step();

            for (Node neighbor : getNeighbors(curr)) {
                highlightLine(9);
                step();

                highlightLine(10);
                activeEdge = findEdge(curr, neighbor);
                step();

                if (!visited.contains(neighbor)) {
                    logStep("Neighbor " + neighbor.name + " is unvisited. Marking as visited and queueing.");
                    highlightLine(11);
                    visited.add(neighbor);
                    visitedNodes.add(neighbor);
                    step();

                    highlightLine(12);
                    queue.add(neighbor);
                    step();
                }
                activeEdge = null;
            }
        }
        highlightLine(16);
        logStep("BFS traversal completed.");
        step();
    }

    private void runDFS(Node start) throws InterruptedException {
        highlightLine(2);
        logStep("Initializing DFS traversal stack & visited tracker.");
        Stack<Node> stack = new Stack<>();
        Set<Node> visited = new HashSet<>();
        step();

        highlightLine(4);
        logStep("Pushing start node " + start.name + " onto stack.");
        stack.push(start);
        activeNode = start;
        step();

        while (!stack.isEmpty()) {
            highlightLine(5);
            step();

            highlightLine(6);
            Node curr = stack.pop();
            activeNode = curr;
            logStep("Popped Node: " + curr.name);
            step();

            highlightLine(7);
            step();
            if (!visited.contains(curr)) {
                highlightLine(8);
                visited.add(curr);
                visitedNodes.add(curr);
                logStep("Visiting Node: " + curr.name);
                state.incrementOperations();
                step();

                for (Node neighbor : getNeighbors(curr)) {
                    highlightLine(10);
                    step();

                    highlightLine(11);
                    activeEdge = findEdge(curr, neighbor);
                    step();

                    if (!visited.contains(neighbor)) {
                        logStep("Neighbor " + neighbor.name + " is unvisited. Pushing onto stack.");
                        highlightLine(12);
                        stack.push(neighbor);
                        step();
                    }
                    activeEdge = null;
                }
            }
        }
        highlightLine(17);
        logStep("DFS traversal completed.");
        step();
    }

    private List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();
        for (Edge e : edges) {
            if (e.source == node) {
                neighbors.add(e.destination);
            } else if (!isDirected && e.destination == node) {
                neighbors.add(e.source);
            }
        }
        return neighbors;
    }

    private Edge findEdge(Node src, Node dst) {
        for (Edge e : edges) {
            if (e.source == src && e.destination == dst) return e;
            if (!isDirected && e.source == dst && e.destination == src) return e;
        }
        return null;
    }

    private void step() throws InterruptedException {
        repaint();
        animator.checkPauseAndDelay();
    }

    private void onAnimatorStateChanged(boolean running, boolean paused) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            algoSelector.setEnabled(!running);
            dirSelector.setEnabled(!running);
            weightSelector.setEnabled(!running);
            startNodeField.setEnabled(!running);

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
        int idx = algoSelector.getSelectedIndex();
        if (idx == 0) {
            updateAlgorithmDetails(
                "Breadth First Search (BFS)",
                "BFS explores all nodes at the current depth level before moving to the next. It uses a Queue to keep track of frontier nodes.",
                "1. Initialize Queue Q and Visited Set V\n2. Add Start Node to Q and V\n3. While Q is not Empty:\n4.   Poll Node U\n5.   Visit U\n6.   For each unvisited neighbor W of U:\n7.     Mark W as Visited\n8.     Add W to Q",
                "O(V + E)", "O(V + E)", "O(V + E)", "O(V)", "Medium", "N/A", "Yes",
                "// Breadth-First Search (BFS)\n" +
                "void BFS(Node start) {\n" +
                "    Queue<Node> q = new LinkedList<>();\n" +
                "    Set<Node> visited = new HashSet<>();\n" +
                "    q.add(start); visited.add(start);\n" +
                "    while (!q.isEmpty()) {\n" +
                "        Node curr = q.poll();\n" +
                "        visit(curr);\n" +
                "        for (Node n : curr.neighbors) {\n" +
                "            if (!visited.contains(n)) {\n" +
                "                visited.add(n);\n" +
                "                q.add(n);\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}"
            );
        } else {
            updateAlgorithmDetails(
                "Depth First Search (DFS)",
                "DFS explores as deep as possible along each branch before backtracking. It uses a Stack (or function calls recursively) to track nodes.",
                "1. Initialize Stack S and Visited Set V\n2. Push Start Node onto S\n3. While S is not Empty:\n4.   Pop Node U\n5.   If U is not in V:\n6.     Add U to V and Visit U\n7.     For each unvisited neighbor W of U:\n8.       Push W onto S",
                "O(V + E)", "O(V + E)", "O(V + E)", "O(V)", "Medium", "N/A", "Yes",
                "// Depth-First Search (DFS)\n" +
                "void DFS(Node start) {\n" +
                "    Stack<Node> s = new Stack<>();\n" +
                "    Set<Node> visited = new HashSet<>();\n" +
                "    s.push(start);\n" +
                "    while (!s.isEmpty()) {\n" +
                "        Node curr = s.pop();\n" +
                "        if (!visited.contains(curr)) {\n" +
                "            visited.add(curr);\n" +
                "            visit(curr);\n" +
                "            for (Node n : curr.neighbors) {\n" +
                "                if (!visited.contains(n)) {\n" +
                "                    s.push(n);\n" +
                "                }\n" +
                "            }\n" +
                "        }\n" +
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

        // Draw helper instruction text at bottom
        g2.setColor(theme.textSecondary);
        g2.setFont(theme.bodyFont.deriveFont(11f));
        String instructions = "Double-click: Add Node | Shift+Drag Node: Add Edge | Right-click Node/Edge: Delete | Drag Node: Move Node";
        int strW = g2.getFontMetrics().stringWidth(instructions);
        g2.drawString(instructions, (w - strW) / 2, h - 15);

        // Draw temporary edge when dragging
        if (drawingEdgeFrom != null && dragPoint != null) {
            g2.setColor(theme.textSecondary);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{9}, 0));
            g2.drawLine(drawingEdgeFrom.x, drawingEdgeFrom.y, dragPoint.x, dragPoint.y);
        }

        // Draw edges
        g2.setStroke(new BasicStroke(2.5f));
        for (Edge e : edges) {
            Color edgeColor = theme.border;
            if (e == activeEdge) {
                edgeColor = theme.danger;
            }

            g2.setColor(edgeColor);

            int dx = e.destination.x - e.source.x;
            int dy = e.destination.y - e.source.y;
            double len = Math.hypot(dx, dy);

            if (len > 0) {
                double uX = dx / len;
                double uY = dy / len;

                int startX = (int) (e.source.x + uX * NODE_RADIUS);
                int startY = (int) (e.source.y + uY * NODE_RADIUS);
                int endX = (int) (e.destination.x - uX * NODE_RADIUS);
                int endY = (int) (e.destination.y - uY * NODE_RADIUS);

                if (isDirected) {
                    drawArrow(g2, startX, startY, endX, endY);
                } else {
                    g2.drawLine(startX, startY, endX, endY);
                }

                // Draw edge weight if applicable
                if (isWeighted) {
                    int midX = (startX + endX) / 2;
                    int midY = (startY + endY) / 2;
                    
                    // Small circular background for the weight label
                    g2.setColor(theme.surface);
                    g2.fillOval(midX - 10, midY - 10, 20, 20);
                    g2.setColor(theme.textSecondary);
                    g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
                    
                    String wStr = String.valueOf(e.weight);
                    int labelW = g2.getFontMetrics().stringWidth(wStr);
                    g2.drawString(wStr, midX - labelW / 2, midY + 4);
                }
            }
        }

        // Draw nodes
        for (Node n : nodes) {
            Color fill = theme.surface;
            Color border = theme.border;

            if (n == activeNode) {
                fill = theme.warning; // Currently processed
                border = theme.warning;
            } else if (visitedNodes.contains(n)) {
                fill = theme.success; // Visited
                border = theme.success;
            }

            g2.setColor(fill);
            g2.fillOval(n.x - NODE_RADIUS, n.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

            g2.setColor(border);
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawOval(n.x - NODE_RADIUS, n.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

            // Draw Label
            g2.setColor(fill == theme.surface ? theme.textPrimary : Color.WHITE);
            g2.setFont(theme.headerFont.deriveFont(java.awt.Font.BOLD, 12f));
            int nameW = g2.getFontMetrics().stringWidth(n.name);
            g2.drawString(n.name, n.x - nameW / 2, n.y + 4);
        }
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        g2.drawLine(x1, y1, x2, y2);

        double angle = Math.atan2(y2 - y1, x2 - x1);
        int arrowSize = 8;
        
        int x3 = (int) (x2 - arrowSize * Math.cos(angle - Math.PI / 6));
        int y3 = (int) (y2 - arrowSize * Math.sin(angle - Math.PI / 6));
        int x4 = (int) (x2 - arrowSize * Math.cos(angle + Math.PI / 6));
        int y4 = (int) (y2 - arrowSize * Math.sin(angle + Math.PI / 6));

        int[] xPoints = {x2, x3, x4};
        int[] yPoints = {y2, y3, y4};
        g2.fillPolygon(xPoints, yPoints, 3);
    }
}
