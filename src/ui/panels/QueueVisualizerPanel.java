package ui.panels;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.Timer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

import model.AlgorithmState;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import algorithms.queue.QueueModel;

/**
 * Interactive visualization panel for Queue data structures.
 * Supports both Linear Queue (FIFO pipe) and Circular Queue (ring buffer).
 */
public class QueueVisualizerPanel extends VisualizerPanel {

    private final QueueModel model;
    
    // Circular queue tracking pointers
    private int circularFront = 0;
    private int circularRear = 0;
    private Integer[] circularArray;
    private final int capacity = 7;

    // GUI Mode selector
    private JComboBox<String> modeSelector;
    private boolean isCircularMode = false;

    // Animation parameters
    private final Timer animationTimer;
    private float animationProgress = 1.0f; // 1.0 means idle
    private boolean isEnqueuing = false;
    private boolean isDequeuing = false;
    private int animatingValue = -1;
    private int animStartIndex = -1;

    // Peek highlight tracker
    private boolean isPeeking = false;
    private final Timer peekTimer;

    // Controls
    private JTextField inputField;
    private ModernButton enqueueButton;
    private ModernButton dequeueButton;
    private ModernButton peekButton;
    private ModernButton clearButton;

    /**
     * Constructs the queue visualization panel.
     */
    public QueueVisualizerPanel() {
        super(new AlgorithmState());

        // Setup base stats overlays
        this.showComparisons = false;
        this.showSwaps = false;
        this.showOperations = true; // Use operations to show current size
        
        this.model = new QueueModel(capacity);
        this.circularArray = new Integer[capacity];
        state.setStatusMessage("Ready. Input integer (10-99) and click Enqueue.");
        state.setOperations(0);

        animationTimer = new Timer(16, e -> updateAnimationStep());
        
        peekTimer = new Timer(1500, e -> {
            isPeeking = false;
            repaint();
        });
        peekTimer.setRepeats(false);

        initializeControls();
        updateActiveAlgorithmDetails();

        ThemeManager.addThemeChangeListener(t -> setBackground(t.background));
    }

    private void initializeControls() {
        modeSelector = new JComboBox<>(new String[]{"Linear Queue", "Circular Queue"});
        modeSelector.setPreferredSize(new Dimension(140, 36));
        modeSelector.addActionListener(e -> {
            isCircularMode = modeSelector.getSelectedIndex() == 1;
            triggerClear();
            updateActiveAlgorithmDetails();
        });
        controlBar.add(modeSelector);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        JLabel valLabel = new JLabel("Value: ");
        controlBar.add(valLabel);

        inputField = new JTextField(String.valueOf(new Random().nextInt(90) + 10));
        inputField.setPreferredSize(new Dimension(50, 36));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(inputField);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        enqueueButton = new ModernButton("Enqueue");
        enqueueButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE));
        enqueueButton.addActionListener(e -> triggerEnqueue());
        controlBar.add(enqueueButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        dequeueButton = new ModernButton("Dequeue", ModernButton.Style.SECONDARY);
        dequeueButton.setIcon(new VectorIcon(VectorIcon.Type.RESET, 14));
        dequeueButton.addActionListener(e -> triggerDequeue());
        controlBar.add(dequeueButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        peekButton = new ModernButton("Peek", ModernButton.Style.SECONDARY);
        peekButton.setIcon(new VectorIcon(VectorIcon.Type.INFO, 14));
        peekButton.addActionListener(e -> triggerPeek());
        controlBar.add(peekButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        clearButton = new ModernButton("Clear", ModernButton.Style.SECONDARY);
        clearButton.addActionListener(e -> triggerClear());
        controlBar.add(clearButton);

        ThemeManager.addThemeChangeListener(theme -> {
            valLabel.setFont(theme.bodyFont);
            valLabel.setForeground(theme.textSecondary);
            inputField.setFont(theme.bodyFont);
            modeSelector.setFont(theme.bodyFont);
        });
    }

    private void triggerEnqueue() {
        if (animationProgress < 1.0f) return;

        int val;
        try {
            val = Integer.parseInt(inputField.getText().trim());
            if (val < 10 || val > 99) {
                logStep("Oops! Input value must be between 10 and 99.");
                repaint();
                return;
            }
        } catch (NumberFormatException e) {
            logStep("Oops! Please enter a valid integer (10-99).");
            repaint();
            return;
        }

        if (isCircularMode) {
            int currentSize = getCircularSize();
            if (currentSize >= capacity) {
                logStep("Queue Overflow! Cannot enqueue into a full circular queue.");
                repaint();
                return;
            }
            highlightLine(7);
        } else {
            if (model.isFull()) {
                logStep("Queue Overflow! Cannot enqueue into a full queue.");
                repaint();
                return;
            }
            highlightLine(7);
        }

        isEnqueuing = true;
        isDequeuing = false;
        animatingValue = val;
        animStartIndex = isCircularMode ? circularRear : model.size();
        animationProgress = 0.0f;

        state.startTimer();
        logStep("Enqueuing value " + val + " to the rear.");
        setButtonsEnabled(false);

        animationTimer.start();
    }

    private void triggerDequeue() {
        if (animationProgress < 1.0f) return;

        if (isCircularMode) {
            int currentSize = getCircularSize();
            if (currentSize == 0) {
                logStep("Queue Underflow! Cannot dequeue from an empty circular queue.");
                repaint();
                return;
            }
            highlightLine(14);
            animatingValue = circularArray[circularFront];
            circularArray[circularFront] = null; // Clear slot
            animStartIndex = circularFront;
            circularFront = (circularFront + 1) % capacity;
        } else {
            if (model.isEmpty()) {
                logStep("Queue Underflow! Cannot dequeue from an empty queue.");
                repaint();
                return;
            }
            highlightLine(11);
            animatingValue = model.dequeue(); // Remove immediately to animate
            animStartIndex = 0;
        }

        isEnqueuing = false;
        isDequeuing = true;
        animationProgress = 0.0f;

        state.startTimer();
        logStep("Dequeuing value " + animatingValue + " from the front.");
        setButtonsEnabled(false);

        animationTimer.start();
    }

    private void triggerPeek() {
        if (animationProgress < 1.0f) return;
        
        if (isCircularMode) {
            if (getCircularSize() == 0) {
                logStep("Peek Result: Circular queue is empty.");
                repaint();
                return;
            }
            highlightLine(19);
            logStep("Peek Result: Front element value is " + circularArray[circularFront]);
        } else {
            if (model.isEmpty()) {
                logStep("Peek Result: Queue is empty.");
                repaint();
                return;
            }
            highlightLine(15);
            logStep("Peek Result: Front element value is " + model.peek());
        }

        isPeeking = true;
        peekTimer.restart();
        repaint();
    }

    private void triggerClear() {
        if (animationProgress < 1.0f) return;
        model.clear();
        circularFront = 0;
        circularRear = 0;
        for (int i = 0; i < capacity; i++) circularArray[i] = null;

        state.reset();
        state.setOperations(0);
        bottomDetails.clearLog();
        logStep("Queue cleared.");
        inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        updateActiveAlgorithmDetails();
        repaint();
    }

    private void updateAnimationStep() {
        animationProgress += 0.06f;
        if (animationProgress >= 1.0f) {
            animationProgress = 1.0f;
            animationTimer.stop();

            if (isEnqueuing) {
                if (isCircularMode) {
                    circularArray[circularRear] = animatingValue;
                    circularRear = (circularRear + 1) % capacity;
                } else {
                    model.enqueue(animatingValue);
                }
            }

            isEnqueuing = false;
            isDequeuing = false;
            state.updateTime();
            int currentSize = isCircularMode ? getCircularSize() : model.size();
            state.setOperations(currentSize);
            logStep("Operation completed. Queue Size: " + currentSize);
            setButtonsEnabled(true);

            inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        }
        repaint();
    }

    private int getCircularSize() {
        int count = 0;
        for (Integer val : circularArray) {
            if (val != null) count++;
        }
        return count;
    }

    private void setButtonsEnabled(boolean enabled) {
        enqueueButton.setEnabled(enabled);
        dequeueButton.setEnabled(enabled);
        peekButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        inputField.setEnabled(enabled);
        modeSelector.setEnabled(enabled);
    }

    private void updateActiveAlgorithmDetails() {
        String name = isCircularMode ? "Circular Queue" : "Linear Queue";
        String explanationHtml = isCircularMode ?
                "<h3>Circular Queue (Ring Buffer)</h3>" +
                "<p>A Circular Queue is a linear data structure in which the operations are performed based on FIFO " +
                "principle and the last position is connected back to the first position to make a circle.</p>" :
                "<h3>Linear Queue (FIFO)</h3>" +
                "<p>A Queue is a linear data structure that follows the <b>First-In-First-Out (FIFO)</b> principle. " +
                "The element inserted first is the first one to be removed.</p>";
        String pseudoCode = isCircularMode ?
                "procedure enqueue(value)\n" +
                "   if (rear + 1) % SIZE == front return overflow\n" +
                "   queue[rear] = value\n" +
                "   rear = (rear + 1) % SIZE\n" +
                "end procedure\n" +
                "\n" +
                "procedure dequeue()\n" +
                "   if front == rear return underflow\n" +
                "   value = queue[front]\n" +
                "   front = (front + 1) % SIZE\n" +
                "   return value\n" +
                "end procedure" :
                "procedure enqueue(value)\n" +
                "   if rear == SIZE return overflow\n" +
                "   queue[rear++] = value\n" +
                "end procedure\n" +
                "\n" +
                "procedure dequeue()\n" +
                "   if front == rear return underflow\n" +
                "   return queue[front++]\n" +
                "end procedure";

        updateAlgorithmDetails(name, explanationHtml, pseudoCode,
                               "O(1)", "O(1)", "O(1)", "O(n)",
                               "Easy", "N/A", "Yes", getJavaCode());
    }

    private String getJavaCode() {
        if (isCircularMode) {
            return "public class CircularQueue {\n" +
                   "    private int[] elements = new int[7];\n" +
                   "    private int front = 0;\n" +
                   "    private int rear = 0;\n" +
                   "    private int size = 0;\n" +
                   "    \n" +
                   "    public boolean enqueue(int value) {\n" +
                   "        if (size == 7) return false;\n" +
                   "        elements[rear] = value;\n" +
                   "        rear = (rear + 1) % 7;\n" +
                   "        size++;\n" +
                   "        return true;\n" +
                   "    }\n" +
                   "    \n" +
                   "    public int dequeue() {\n" +
                   "        if (size == 0) return -1;\n" +
                   "        int val = elements[front];\n" +
                   "        front = (front + 1) % 7;\n" +
                   "        size--;\n" +
                   "        return val;\n" +
                   "    }\n" +
                   "    \n" +
                   "    public int peek() {\n" +
                   "        return elements[front];\n" +
                   "    }\n" +
                   "}";
        } else {
            return "public class Queue {\n" +
                   "    private int[] elements = new int[7];\n" +
                   "    private int front = 0;\n" +
                   "    private int rear = 0;\n" +
                   "    \n" +
                   "    public boolean enqueue(int value) {\n" +
                   "        if (rear == 7) return false;\n" +
                   "        elements[rear++] = value;\n" +
                   "        return true;\n" +
                   "    }\n" +
                   "    \n" +
                   "    public int dequeue() {\n" +
                   "        if (front == rear) return -1;\n" +
                   "        return elements[front++];\n" +
                   "    }\n" +
                   "    \n" +
                   "    public int peek() {\n" +
                   "        return elements[front];\n" +
                   "    }\n" +
                   "}";
        }
    }

    @Override
    protected void paintVisualizer(Graphics2D g2, int w, int h) {
        Theme theme = ThemeManager.getCurrentTheme();

        // Workspace background
        g2.setColor(theme.surface);
        g2.fillRoundRect(0, 0, w, h, 16, 16);
        g2.setColor(theme.border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        if (isCircularMode) {
            paintCircularQueue(g2, w, h, theme);
        } else {
            paintLinearQueue(g2, w, h, theme);
        }
    }

    private void paintLinearQueue(Graphics2D g2, int w, int h, Theme theme) {
        int boxSize = 56;
        int gap = 8;
        int containerWidth = capacity * (boxSize + gap) - gap + 10;
        
        int cx = (w - containerWidth) / 2;
        int cy = h / 2 - boxSize / 2;

        // Pipe outlines
        g2.setColor(theme.border);
        g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy, cx + containerWidth, cy);
        g2.drawLine(cx, cy + boxSize, cx + containerWidth, cy + boxSize);

        List<Integer> elements = model.getElements();
        g2.setStroke(new BasicStroke(1.5f));

        // Draw elements
        if (isDequeuing) {
            for (int i = 0; i < elements.size(); i++) {
                int val = elements.get(i);
                int targetX = cx + 5 + i * (boxSize + gap);
                int startX = cx + 5 + (i + 1) * (boxSize + gap);
                int currentX = (int) (startX - animationProgress * (startX - targetX));
                drawQueueCard(g2, currentX, cy + 5, boxSize - 10, boxSize - 10, val, i, false);
            }
        } else {
            for (int i = 0; i < elements.size(); i++) {
                int val = elements.get(i);
                int bx = cx + 5 + i * (boxSize + gap);
                drawQueueCard(g2, bx, cy + 5, boxSize - 10, boxSize - 10, val, i, false);
            }
        }

        // Draw animating elements
        if (isEnqueuing && animatingValue != -1) {
            int targetX = cx + 5 + animStartIndex * (boxSize + gap);
            int startX = w - 80;
            int currentX = (int) (startX - animationProgress * (startX - targetX));
            drawQueueCard(g2, currentX, cy + 5, boxSize - 10, boxSize - 10, animatingValue, animStartIndex, false);
        } else if (isDequeuing && animatingValue != -1) {
            int startX = cx + 5;
            int targetX = cx - 80;
            int currentX = (int) (startX - animationProgress * (startX - targetX));
            drawQueueCard(g2, currentX, cy + 5, boxSize - 10, boxSize - 10, animatingValue, 0, false);
        }

        // Draw Peek Highlight
        if (isPeeking && !elements.isEmpty() && animationProgress == 1.0f) {
            int bx = cx + 5;
            drawQueueCard(g2, bx, cy + 5, boxSize - 10, boxSize - 10, elements.get(0), 0, true);
        }

        // Labels at ends of pipe
        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        g2.setColor(theme.accent);
        g2.drawString("FRONT (Exit)", cx - 110, cy + boxSize / 2 + 5);
        g2.drawString("REAR (Entry)", cx + containerWidth + 20, cy + boxSize / 2 + 5);
    }

    private void paintCircularQueue(Graphics2D g2, int w, int h, Theme theme) {
        int cx = w / 2;
        int cy = h / 2;
        int R = 110; // Radius of circular buffer ring
        int boxSize = 48;

        // Draw circular ring background
        g2.setColor(theme.border);
        g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(cx - R - boxSize/2 - 5, cy - R - boxSize/2 - 5, 2 * R + boxSize + 10, 2 * R + boxSize + 10);

        for (int i = 0; i < capacity; i++) {
            double angle = i * (2 * Math.PI / capacity) - Math.PI / 2; // Offset by -90 deg to put index 0 at top center
            int bx = (int) (cx + R * Math.cos(angle) - boxSize / 2);
            int by = (int) (cy + R * Math.sin(angle) - boxSize / 2);

            RoundRectangle2D.Double slotRect = new RoundRectangle2D.Double(bx, by, boxSize, boxSize, 12, 12);
            
            // Check state
            boolean isHighlighted = false;
            Integer val = circularArray[i];

            // If enqueuing onto this slot and currently animating
            if (isEnqueuing && i == animStartIndex && animationProgress < 1.0f) {
                // Animate entry from screen center
                int currentX = (int) (cx + animationProgress * (bx - cx));
                int currentY = (int) (cy + animationProgress * (by - cy));
                drawQueueCard(g2, currentX, currentY, boxSize, boxSize, animatingValue, i, false);
            } else if (isDequeuing && i == animStartIndex && animationProgress < 1.0f) {
                // Animate exit to screen center
                int currentX = (int) (bx + animationProgress * (cx - bx));
                int currentY = (int) (by + animationProgress * (cy - by));
                drawQueueCard(g2, currentX, currentY, boxSize, boxSize, animatingValue, i, false);
            }

            // Draw base slot structure
            if (val != null) {
                if (isPeeking && i == circularFront && animationProgress == 1.0f) {
                    isHighlighted = true;
                }
                drawQueueCard(g2, bx, by, boxSize, boxSize, val, i, isHighlighted);
            } else {
                // Empty slot representation
                g2.setColor(theme.surface.darker());
                g2.fill(slotRect);
                g2.setColor(theme.border);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(slotRect);
                
                // Draw slot index label inside
                g2.setFont(theme.bodyFont.deriveFont(10f));
                g2.setColor(theme.textSecondary);
                String idxStr = "[" + i + "]";
                int tw = g2.getFontMetrics().stringWidth(idxStr);
                g2.drawString(idxStr, bx + (boxSize - tw) / 2, by + boxSize / 2 + 5);
            }

            // Draw Front / Rear indicators
            g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
            if (i == circularFront) {
                g2.setColor(theme.success);
                int indX = (int) (cx + (R - 35) * Math.cos(angle));
                int indY = (int) (cy + (R - 35) * Math.sin(angle));
                g2.drawString("FRONT", indX - 15, indY + 4);
            }
            if (i == circularRear) {
                g2.setColor(theme.danger);
                int indX = (int) (cx + (R + 45) * Math.cos(angle));
                int indY = (int) (cy + (R + 45) * Math.sin(angle));
                g2.drawString("REAR", indX - 12, indY + 4);
            }
        }
    }

    private void drawQueueCard(Graphics2D g2, int x, int y, int w, int h, int value, int index, boolean isHighlighted) {
        Theme theme = ThemeManager.getCurrentTheme();
        RoundRectangle2D.Double cardShape = new RoundRectangle2D.Double(x, y, w, h, 8, 8);

        Color cardBg;
        Color cardText;

        if (isHighlighted) {
            cardBg = theme.success;
            cardText = Color.WHITE;
            RenderUtils.drawGlow(g2, cardShape, theme.success, 6);
        } else {
            cardBg = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 200);
            cardText = Color.WHITE;
        }

        g2.setColor(cardBg);
        g2.fill(cardShape);

        g2.setColor(theme.border);
        g2.draw(cardShape);

        // Draw Value
        g2.setFont(theme.headerFont);
        g2.setColor(cardText);
        String valStr = String.valueOf(value);
        int tw = g2.getFontMetrics().stringWidth(valStr);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(valStr, x + (w - tw) / 2, y + (h + th) / 2 - 2);

        // Draw Index Label below card
        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 10f));
        g2.setColor(theme.textSecondary);
        String idxStr = "[" + index + "]";
        int idxW = g2.getFontMetrics().stringWidth(idxStr);
        g2.drawString(idxStr, x + (w - idxW) / 2, y + h + 15);
    }
}
