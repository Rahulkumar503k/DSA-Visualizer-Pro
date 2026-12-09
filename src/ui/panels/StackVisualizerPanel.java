package ui.panels;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Random;

import model.AlgorithmState;
import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;
import algorithms.stack.StackModel;

/**
 * Interactive visualization panel for Stack data structures (LIFO).
 * Animates pushes (sliding down from top) and pops (sliding out of top).
 */
public class StackVisualizerPanel extends VisualizerPanel {

    private final StackModel model;
    
    // Animation parameters
    private final Timer animationTimer;
    private float animationProgress = 1.0f; // 1.0 means idle / animation complete
    private boolean isPushing = false;
    private boolean isPopping = false;
    private int animatingValue = -1;
    private int animStartIndex = -1;

    // Peek highlight tracker
    private boolean isPeeking = false;
    private final Timer peekTimer;

    // Controls
    private JTextField inputField;
    private ModernButton pushButton;
    private ModernButton popButton;
    private ModernButton peekButton;
    private ModernButton clearButton;

    /**
     * Constructs the stack visualization panel.
     */
    public StackVisualizerPanel() {
        super(new AlgorithmState());
        
        // Setup base stats card overlays
        this.showComparisons = false;
        this.showSwaps = false;
        this.showOperations = true; // Use operations to show current size
        
        // Allow up to 7 elements so it fits neatly in standard screen heights
        this.model = new StackModel(7);
        state.setStatusMessage("Ready. Input integer (10-99) and click Push.");
        state.setOperations(0); // Set initial size as 0

        // Timer for smooth transitions (approx. 60 FPS)
        animationTimer = new Timer(16, e -> updateAnimationStep());
        
        // Timer to clear peek glow after 1.5 seconds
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
        JLabel valLabel = new JLabel("Value: ");
        controlBar.add(valLabel);

        inputField = new JTextField(String.valueOf(new Random().nextInt(90) + 10));
        inputField.setPreferredSize(new Dimension(50, 36));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        controlBar.add(inputField);
        controlBar.add(Box.createRigidArea(new Dimension(16, 0)));

        pushButton = new ModernButton("Push");
        pushButton.setIcon(new VectorIcon(VectorIcon.Type.PLAY, 14, Color.WHITE)); // Reuse play icon for push action arrow
        pushButton.addActionListener(e -> triggerPush());
        controlBar.add(pushButton);
        controlBar.add(Box.createRigidArea(new Dimension(8, 0)));

        popButton = new ModernButton("Pop", ModernButton.Style.SECONDARY);
        popButton.setIcon(new VectorIcon(VectorIcon.Type.RESET, 14)); // Pop visual arrow
        popButton.addActionListener(e -> triggerPop());
        controlBar.add(popButton);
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
        });
    }

    private void triggerPush() {
        if (animationProgress < 1.0f) return; // Busy animating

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

        if (model.isFull()) {
            logStep("Stack Overflow! Cannot push onto a full stack.");
            repaint();
            return;
        }

        highlightLine(5);
        
        // Set animating state
        isPushing = true;
        isPopping = false;
        animatingValue = val;
        animStartIndex = model.size();
        animationProgress = 0.0f;
        
        state.startTimer();
        logStep("Pushing value " + val + " onto the stack.");
        setButtonsEnabled(false);

        animationTimer.start();
    }

    private void triggerPop() {
        if (animationProgress < 1.0f) return; // Busy animating

        if (model.isEmpty()) {
            logStep("Stack Underflow! Cannot pop from an empty stack.");
            repaint();
            return;
        }

        highlightLine(9);

        isPushing = false;
        isPopping = true;
        animStartIndex = model.size() - 1;
        animatingValue = model.pop(); // Remove immediately from model to animate
        animationProgress = 0.0f;
        
        state.startTimer();
        logStep("Popping value " + animatingValue + " from the stack.");
        setButtonsEnabled(false);

        animationTimer.start();
    }

    private void triggerPeek() {
        if (animationProgress < 1.0f) return;
        if (model.isEmpty()) {
            logStep("Peek Result: Stack is empty.");
            repaint();
            return;
        }

        highlightLine(13);

        isPeeking = true;
        logStep("Peek Result: Top element value is " + model.peek());
        peekTimer.restart();
        repaint();
    }

    private void triggerClear() {
        if (animationProgress < 1.0f) return;
        model.clear();
        state.reset();
        state.setOperations(0);
        bottomDetails.clearLog();
        logStep("Stack cleared.");
        
        // Load random value in input
        inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        codeViewer.setCode(getJavaCode());
        repaint();
    }

    private void updateAnimationStep() {
        animationProgress += 0.06f; // Ticks step speed
        if (animationProgress >= 1.0f) {
            animationProgress = 1.0f;
            animationTimer.stop();
            
            // Finalize model pushes
            if (isPushing) {
                model.push(animatingValue);
            }
            
            isPushing = false;
            isPopping = false;
            state.updateTime();
            state.setOperations(model.size());
            logStep("Operation completed. Stack Size: " + model.size());
            setButtonsEnabled(true);
            
            // Set random input value for convenience
            inputField.setText(String.valueOf(new Random().nextInt(90) + 10));
        }
        repaint();
    }

    private void setButtonsEnabled(boolean enabled) {
        pushButton.setEnabled(enabled);
        popButton.setEnabled(enabled);
        peekButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        inputField.setEnabled(enabled);
    }

    private void updateActiveAlgorithmDetails() {
        String name = "Stack";
        String explanationHtml = "<h3>Stack Data Structure (LIFO)</h3>" +
                "<p>A Stack is a linear data structure that follows the <b>Last-In-First-Out (LIFO)</b> principle. " +
                "The element inserted last is the first one to be removed.</p>";
        String pseudoCode = "procedure push(stack, value)\n" +
                "   if stack is full return overflow\n" +
                "   stack[top++] = value\n" +
                "end procedure\n" +
                "\n" +
                "procedure pop(stack)\n" +
                "   if stack is empty return underflow\n" +
                "   return stack[--top]\n" +
                "end procedure";

        updateAlgorithmDetails(name, explanationHtml, pseudoCode, 
                               "O(1)", "O(1)", "O(1)", "O(n)", 
                               "Easy", "N/A", "Yes", getJavaCode());
    }

    private String getJavaCode() {
        return "public class Stack {\n" +
               "    private int[] elements = new int[7];\n" +
               "    private int top = -1;\n" +
               "    \n" +
               "    public void push(int value) {\n" +
               "        elements[++top] = value;\n" +
               "    }\n" +
               "    \n" +
               "    public int pop() {\n" +
               "        return elements[top--];\n" +
               "    }\n" +
               "    \n" +
               "    public int peek() {\n" +
               "        return elements[top];\n" +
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

        // Grid/Metrics sizes
        int boxWidth = 130;
        int boxHeight = 40;
        int capacity = model.getCapacity();
        int containerHeight = capacity * boxHeight + 10;
        
        int cx = (w - boxWidth) / 2;
        int cyBottom = h - 60;
        int cyTop = cyBottom - containerHeight;

        // 1. Draw "Glass Jar Container" (outline open at the top)
        g2.setColor(theme.border);
        g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // Left side line
        g2.drawLine(cx, cyTop, cx, cyBottom);
        // Right side line
        g2.drawLine(cx + boxWidth, cyTop, cx + boxWidth, cyBottom);
        // Bottom line
        g2.drawLine(cx, cyBottom, cx + boxWidth, cyBottom);

        // 2. Draw static elements from the model
        List<Integer> elements = model.getElements();
        g2.setStroke(new BasicStroke(1.5f));
        
        for (int i = 0; i < elements.size(); i++) {
            int val = elements.get(i);
            int bx = cx + 5;
            int by = cyBottom - (i + 1) * boxHeight;
            
            drawStackCard(g2, bx, by, boxWidth - 10, boxHeight - 5, val, i, false);
        }

        // 3. Draw animating elements
        if (isPushing && animatingValue != -1) {
            int bx = cx + 5;
            int targetY = cyBottom - (animStartIndex + 1) * boxHeight;
            int startY = cyTop - 80; // Start sliding from above the jar
            
            int currentY = (int) (startY + animationProgress * (targetY - startY));
            drawStackCard(g2, bx, currentY, boxWidth - 10, boxHeight - 5, animatingValue, animStartIndex, false);
        } else if (isPopping && animatingValue != -1) {
            int bx = cx + 5;
            int startY = cyBottom - (animStartIndex + 1) * boxHeight;
            int targetY = cyTop - 80; // Slide off the top of the canvas
            
            int currentY = (int) (startY + animationProgress * (targetY - startY));
            drawStackCard(g2, bx, currentY, boxWidth - 10, boxHeight - 5, animatingValue, animStartIndex, false);
        }

        // 4. Highlight top element if peeking
        if (isPeeking && !elements.isEmpty() && animationProgress == 1.0f) {
            int topIdx = elements.size() - 1;
            int bx = cx + 5;
            int by = cyBottom - (topIdx + 1) * boxHeight;
            
            // Draw a glowing border card on top
            drawStackCard(g2, bx, by, boxWidth - 10, boxHeight - 5, elements.get(topIdx), topIdx, true);
        }
    }

    private void drawStackCard(Graphics2D g2, int x, int y, int w, int h, int value, int index, boolean isHighlighted) {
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

        // Draw Value string in center
        g2.setFont(theme.headerFont);
        g2.setColor(cardText);
        String valStr = String.valueOf(value);
        int tw = g2.getFontMetrics().stringWidth(valStr);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(valStr, x + (w - tw) / 2, y + (h + th) / 2 - 2);

        // Draw index indicator to the left of the card
        g2.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 11f));
        g2.setColor(theme.textSecondary);
        String idxStr = "idx " + index;
        int idxW = g2.getFontMetrics().stringWidth(idxStr);
        g2.drawString(idxStr, x - idxW - 10, y + (h + th) / 2 - 2);
    }
}
