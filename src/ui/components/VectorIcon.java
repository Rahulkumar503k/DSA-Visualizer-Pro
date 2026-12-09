package ui.components;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Arc2D;
import java.awt.BasicStroke;
import java.awt.Color;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;

/**
 * A custom vector icon component drawn programmatically via Java2D paths.
 * Renders cleanly at any scale (High-DPI safe) and uses theme-aware color mapping.
 */
public class VectorIcon implements Icon {
    
    public enum Type {
        PLAY, PAUSE, STEP, RESET, GENERATE, THEME_TOGGLE, 
        DASHBOARD, ARRAY, SORT, SEARCH, STACK, QUEUE, 
        LINKED_LIST, TREE, GRAPH, RECURSION, HEAP, TRIE, HASHING, SPEED, INFO,
        PROGRESS, LEADERBOARD, SETTINGS, LOGOUT,
        BELL, CHEVRON_LEFT, CHEVRON_RIGHT, USER_AVATAR
    }

    private final Type type;
    private final int size;
    private Color customColor;

    /**
     * Constructs a VectorIcon of a specific type with a standard size (16px).
     *
     * @param type The type of icon to render.
     */
    public VectorIcon(Type type) {
        this(type, 16);
    }

    /**
     * Constructs a VectorIcon of a specific type and size.
     *
     * @param type The type of icon.
     * @param size The size of the icon (square bounding box).
     */
    public VectorIcon(Type type, int size) {
        this.type = type;
        this.size = size;
    }

    /**
     * Constructs a VectorIcon of a specific type, size, and custom color.
     *
     * @param type  The type of icon.
     * @param size  The size of the icon.
     * @param color The override color for the icon.
     */
    public VectorIcon(Type type, int size, Color color) {
        this(type, size);
        this.customColor = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        RenderUtils.applyAntiAliasing(g2);

        // Determine color: custom color override, component's foreground, or theme default
        Color iconColor = customColor;
        if (iconColor == null) {
            if (c != null && c.isEnabled()) {
                iconColor = c.getForeground();
            } else {
                iconColor = ThemeManager.getCurrentTheme().textSecondary;
            }
        }
        g2.setColor(iconColor);

        // Adjust coordinates to paint centered in case component layout adds buffer
        switch (type) {
            case PLAY:
                drawPlay(g2, x, y, size);
                break;
            case PAUSE:
                drawPause(g2, x, y, size);
                break;
            case RESET:
                drawReset(g2, x, y, size);
                break;
            case GENERATE:
                drawGenerate(g2, x, y, size);
                break;
            case THEME_TOGGLE:
                drawThemeToggle(g2, x, y, size);
                break;
            case DASHBOARD:
                drawDashboard(g2, x, y, size);
                break;
            case ARRAY:
                drawArray(g2, x, y, size);
                break;
            case SORT:
                drawSort(g2, x, y, size);
                break;
            case SEARCH:
                drawSearch(g2, x, y, size);
                break;
            case STACK:
                drawStack(g2, x, y, size);
                break;
            case QUEUE:
                drawQueue(g2, x, y, size);
                break;
            case LINKED_LIST:
                drawLinkedList(g2, x, y, size);
                break;
            case TREE:
                drawTree(g2, x, y, size);
                break;
            case GRAPH:
                drawGraph(g2, x, y, size);
                break;
            case RECURSION:
                drawRecursion(g2, x, y, size);
                break;
            case SPEED:
                drawSpeed(g2, x, y, size);
                break;
            case INFO:
                drawInfo(g2, x, y, size);
                break;
            case STEP:
                drawStep(g2, x, y, size);
                break;
            case HEAP:
                drawHeap(g2, x, y, size);
                break;
            case TRIE:
                drawTrie(g2, x, y, size);
                break;
            case HASHING:
                drawHashing(g2, x, y, size);
                break;
            case PROGRESS:
                drawProgress(g2, x, y, size);
                break;
            case LEADERBOARD:
                drawLeaderboard(g2, x, y, size);
                break;
            case SETTINGS:
                drawSettings(g2, x, y, size);
                break;
            case LOGOUT:
                drawLogout(g2, x, y, size);
                break;
            case BELL:
                drawBell(g2, x, y, size);
                break;
            case CHEVRON_LEFT:
                drawChevronLeft(g2, x, y, size);
                break;
            case CHEVRON_RIGHT:
                drawChevronRight(g2, x, y, size);
                break;
            case USER_AVATAR:
                drawUserAvatar(g2, x, y, size);
                break;
        }

        g2.dispose();
    }

    private void drawPlay(Graphics2D g2, int x, int y, int s) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.2, y + s * 0.15);
        path.lineTo(x + s * 0.85, y + s * 0.5);
        path.lineTo(x + s * 0.2, y + s * 0.85);
        path.closePath();
        g2.fill(path);
    }

    private void drawPause(Graphics2D g2, int x, int y, int s) {
        int w = (int) (s * 0.25);
        g2.fill(new RoundRectangle2D.Double(x + s * 0.15, y + s * 0.15, w, s * 0.7, s * 0.1, s * 0.1));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.6, y + s * 0.15, w, s * 0.7, s * 0.1, s * 0.1));
    }

    private void drawReset(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Draw partial circle
        g2.draw(new java.awt.geom.Arc2D.Double(x + s * 0.15, y + s * 0.15, s * 0.7, s * 0.7, 45, 270, java.awt.geom.Arc2D.OPEN));
        
        // Draw arrowhead
        Path2D.Double arrow = new Path2D.Double();
        double arrowX = x + s * 0.65;
        double arrowY = y + s * 0.15;
        arrow.moveTo(arrowX - s * 0.15, arrowY - s * 0.15);
        arrow.lineTo(arrowX + s * 0.1, arrowY);
        arrow.lineTo(arrowX - s * 0.15, arrowY + s * 0.15);
        g2.fill(arrow);
    }

    private void drawGenerate(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Magic Wand / Sparkles representation
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.2, y + s * 0.8, x + s * 0.7, y + s * 0.3));
        
        // Sparkle points
        g2.fill(new Ellipse2D.Double(x + s * 0.75, y + s * 0.15, s * 0.15, s * 0.15));
        g2.fill(new Ellipse2D.Double(x + s * 0.45, y + s * 0.1, s * 0.1, s * 0.1));
        g2.fill(new Ellipse2D.Double(x + s * 0.8, y + s * 0.45, s * 0.1, s * 0.1));
    }

    private void drawThemeToggle(Graphics2D g2, int x, int y, int s) {
        // Crescent Moon
        Path2D.Double moon = new Path2D.Double();
        moon.moveTo(x + s * 0.7, y + s * 0.15);
        moon.curveTo(x + s * 0.3, y + s * 0.15, x + s * 0.15, y + s * 0.4, x + s * 0.2, y + s * 0.75);
        moon.curveTo(x + s * 0.55, y + s * 0.9, x + s * 0.85, y + s * 0.75, x + s * 0.85, y + s * 0.55);
        moon.curveTo(x + s * 0.65, y + s * 0.55, x + s * 0.5, y + s * 0.4, x + s * 0.7, y + s * 0.15);
        moon.closePath();
        g2.fill(moon);
    }

    private void drawDashboard(Graphics2D g2, int x, int y, int s) {
        double blockSize = s * 0.38;
        double gap = s * 0.14;
        g2.fill(new RoundRectangle2D.Double(x, y, blockSize, blockSize, s * 0.08, s * 0.08));
        g2.fill(new RoundRectangle2D.Double(x + blockSize + gap, y, blockSize, blockSize, s * 0.08, s * 0.08));
        g2.fill(new RoundRectangle2D.Double(x, y + blockSize + gap, blockSize, blockSize, s * 0.08, s * 0.08));
        g2.fill(new RoundRectangle2D.Double(x + blockSize + gap, y + blockSize + gap, blockSize, blockSize, s * 0.08, s * 0.08));
    }

    private void drawSort(Graphics2D g2, int x, int y, int s) {
        double w = s * 0.22;
        double gap = s * 0.12;
        // 3 bar columns
        g2.fill(new RoundRectangle2D.Double(x, y + s * 0.5, w, s * 0.5, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + w + gap, y + s * 0.25, w, s * 0.75, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + (2 * (w + gap)), y, w, s, s * 0.05, s * 0.05));
    }

    private void drawSearch(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Lens circle
        double len = s * 0.55;
        g2.draw(new Ellipse2D.Double(x + s * 0.05, y + s * 0.05, len, len));
        // Handle line
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.5, y + s * 0.5, x + s * 0.9, y + s * 0.9));
    }

    private void drawStack(Graphics2D g2, int x, int y, int s) {
        double h = s * 0.22;
        double gap = s * 0.1;
        // Stack of 3 boxes
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05, y, s * 0.9, h, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05, y + h + gap, s * 0.9, h, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05, y + (2 * (h + gap)), s * 0.9, h, s * 0.05, s * 0.05));
    }

    private void drawQueue(Graphics2D g2, int x, int y, int s) {
        double w = s * 0.25;
        double gap = s * 0.07;
        // Horizontal list of boxes
        g2.fill(new RoundRectangle2D.Double(x, y + s * 0.2, w, s * 0.6, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + w + gap, y + s * 0.2, w, s * 0.6, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + 2 * (w + gap), y + s * 0.2, w, s * 0.6, s * 0.05, s * 0.05));
    }

    private void drawLinkedList(Graphics2D g2, int x, int y, int s) {
        double nodeSize = s * 0.35;
        // Draw 2 nodes
        g2.fill(new RoundRectangle2D.Double(x, y + s * 0.32, nodeSize, nodeSize, s * 0.06, s * 0.06));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.65, y + s * 0.32, nodeSize, nodeSize, s * 0.06, s * 0.06));
        
        // Connecting Arrow
        g2.setStroke(new BasicStroke(s * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x + nodeSize, y + s * 0.5, x + s * 0.62, y + s * 0.5));
        
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(x + s * 0.55, y + s * 0.42);
        arrow.lineTo(x + s * 0.65, y + s * 0.5);
        arrow.lineTo(x + s * 0.55, y + s * 0.58);
        g2.fill(arrow);
    }

    private void drawTree(Graphics2D g2, int x, int y, int s) {
        double rad = s * 0.24;
        
        // Root node
        double rootX = x + s * 0.38;
        double rootY = y;
        
        // Left node
        double leftX = x;
        double leftY = y + s * 0.6;
        
        // Right node
        double rightX = x + s * 0.76;
        double rightY = y + s * 0.6;
        
        // Connections
        g2.setStroke(new BasicStroke(s * 0.07f));
        g2.draw(new java.awt.geom.Line2D.Double(rootX + rad/2, rootY + rad, leftX + rad/2, leftY));
        g2.draw(new java.awt.geom.Line2D.Double(rootX + rad/2, rootY + rad, rightX + rad/2, rightY));
        
        // Circles
        g2.fill(new Ellipse2D.Double(rootX, rootY, rad, rad));
        g2.fill(new Ellipse2D.Double(leftX, leftY, rad, rad));
        g2.fill(new Ellipse2D.Double(rightX, rightY, rad, rad));
    }

    private void drawGraph(Graphics2D g2, int x, int y, int s) {
        double rad = s * 0.22;
        
        // Coordinates for 4 vertices
        double n1x = x + s * 0.1;  double n1y = y + s * 0.1;
        double n2x = x + s * 0.65; double n2y = y + s * 0.1;
        double n3x = x + s * 0.1;  double n3y = y + s * 0.65;
        double n4x = x + s * 0.65; double n4y = y + s * 0.65;
        
        // Draw edges
        g2.setStroke(new BasicStroke(s * 0.07f));
        g2.draw(new java.awt.geom.Line2D.Double(n1x + rad/2, n1y + rad/2, n2x + rad/2, n2y + rad/2));
        g2.draw(new java.awt.geom.Line2D.Double(n1x + rad/2, n1y + rad/2, n3x + rad/2, n3y + rad/2));
        g2.draw(new java.awt.geom.Line2D.Double(n2x + rad/2, n2y + rad/2, n4x + rad/2, n4y + rad/2));
        g2.draw(new java.awt.geom.Line2D.Double(n3x + rad/2, n3y + rad/2, n4x + rad/2, n4y + rad/2));
        g2.draw(new java.awt.geom.Line2D.Double(n2x + rad/2, n2y + rad/2, n3x + rad/2, n3y + rad/2)); // Diagonal edge
        
        // Draw vertices
        g2.fill(new Ellipse2D.Double(n1x, n1y, rad, rad));
        g2.fill(new Ellipse2D.Double(n2x, n2y, rad, rad));
        g2.fill(new Ellipse2D.Double(n3x, n3y, rad, rad));
        g2.fill(new Ellipse2D.Double(n4x, n4y, rad, rad));
    }

    private void drawRecursion(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Recursive nested spirals or loops
        Path2D.Double spiral = new Path2D.Double();
        spiral.moveTo(x + s * 0.5, y + s * 0.5);
        // Approximation of a square spiral
        spiral.lineTo(x + s * 0.5, y + s * 0.35);
        spiral.lineTo(x + s * 0.65, y + s * 0.35);
        spiral.lineTo(x + s * 0.65, y + s * 0.65);
        spiral.lineTo(x + s * 0.35, y + s * 0.65);
        spiral.lineTo(x + s * 0.35, y + s * 0.2);
        spiral.lineTo(x + s * 0.8, y + s * 0.2);
        spiral.lineTo(x + s * 0.8, y + s * 0.8);
        g2.draw(spiral);
    }

    private void drawSpeed(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Speed dial gauge
        g2.draw(new java.awt.geom.Arc2D.Double(x + s * 0.1, y + s * 0.2, s * 0.8, s * 0.8, 0, 180, java.awt.geom.Arc2D.OPEN));
        
        // Needle pointer
        g2.setStroke(new BasicStroke(s * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.5, y + s * 0.6, x + s * 0.75, y + s * 0.35));
        
        // Needle base node
        g2.fill(new Ellipse2D.Double(x + s * 0.43, y + s * 0.53, s * 0.14, s * 0.14));
    }

    private void drawInfo(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.1f));
        // Circle border
        g2.draw(new Ellipse2D.Double(x + s * 0.05, y + s * 0.05, s * 0.9, s * 0.9));
        
        // Dot of 'i'
        g2.fill(new Ellipse2D.Double(x + s * 0.44, y + s * 0.22, s * 0.12, s * 0.12));
        
        // Stem of 'i'
        g2.setStroke(new BasicStroke(s * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.5, y + s * 0.45, x + s * 0.5, y + s * 0.75));
    }

    private void drawStep(Graphics2D g2, int x, int y, int s) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.2, y + s * 0.25);
        path.lineTo(x + s * 0.6, y + s * 0.5);
        path.lineTo(x + s * 0.2, y + s * 0.75);
        path.closePath();
        g2.fill(path);
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.75, y + s * 0.25, x + s * 0.75, y + s * 0.75));
    }

    private void drawHeap(Graphics2D g2, int x, int y, int s) {
        double rad = s * 0.22;
        g2.setStroke(new BasicStroke(s * 0.07f));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.5, y + s*0.2, x + s*0.2, y + s*0.7));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.5, y + s*0.2, x + s*0.8, y + s*0.7));
        g2.fill(new Ellipse2D.Double(x + s*0.39, y + s*0.09, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.09, y + s*0.59, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.69, y + s*0.59, rad, rad));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.1, y + s*0.85, x + s*0.9, y + s*0.85));
    }

    private void drawTrie(Graphics2D g2, int x, int y, int s) {
        double rad = s * 0.16;
        g2.setStroke(new BasicStroke(s * 0.06f));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.5, y + s*0.15, x + s*0.25, y + s*0.45));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.5, y + s*0.15, x + s*0.75, y + s*0.45));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.25, y + s*0.45, x + s*0.15, y + s*0.75));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.75, y + s*0.45, x + s*0.85, y + s*0.75));
        g2.fill(new Ellipse2D.Double(x + s*0.42, y + s*0.07, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.17, y + s*0.37, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.67, y + s*0.37, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.07, y + s*0.67, rad, rad));
        g2.fill(new Ellipse2D.Double(x + s*0.77, y + s*0.67, rad, rad));
    }

    private void drawHashing(Graphics2D g2, int x, int y, int s) {
        double w = s * 0.28;
        double h = s * 0.2;
        double gap = s * 0.08;
        g2.fill(new RoundRectangle2D.Double(x, y + s*0.05, w, h, s*0.04, s*0.04));
        g2.fill(new RoundRectangle2D.Double(x, y + s*0.05 + h + gap, w, h, s*0.04, s*0.04));
        g2.fill(new RoundRectangle2D.Double(x, y + s*0.05 + 2*(h+gap), w, h, s*0.04, s*0.04));
        
        g2.setStroke(new BasicStroke(s * 0.06f));
        g2.draw(new java.awt.geom.Line2D.Double(x + w, y + s*0.15, x + s*0.6, y + s*0.15));
        g2.fill(new Ellipse2D.Double(x + s*0.6, y + s*0.07, s*0.16, s*0.16));
        
        g2.draw(new java.awt.geom.Line2D.Double(x + w, y + s*0.43, x + s*0.5, y + s*0.43));
        g2.fill(new Ellipse2D.Double(x + s*0.5, y + s*0.35, s*0.16, s*0.16));
        g2.draw(new java.awt.geom.Line2D.Double(x + s*0.66, y + s*0.43, x + s*0.82, y + s*0.43));
        g2.fill(new Ellipse2D.Double(x + s*0.82, y + s*0.35, s*0.16, s*0.16));
    }

    private void drawArray(Graphics2D g2, int x, int y, int s) {
        double w = s * 0.26;
        double gap = s * 0.08;
        g2.fill(new RoundRectangle2D.Double(x, y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
        g2.fill(new RoundRectangle2D.Double(x + w + gap, y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
        g2.fill(new RoundRectangle2D.Double(x + 2 * (w + gap), y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
        
        g2.setColor(ThemeManager.getCurrentTheme().border);
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(new RoundRectangle2D.Double(x, y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
        g2.draw(new RoundRectangle2D.Double(x + w + gap, y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
        g2.draw(new RoundRectangle2D.Double(x + 2 * (w + gap), y + s * 0.35, w, s * 0.3, s * 0.04, s * 0.04));
    }

    private void drawProgress(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Draw axis lines
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.15, y + s * 0.85, x + s * 0.15, y + s * 0.15));
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.15, y + s * 0.85, x + s * 0.85, y + s * 0.85));
        
        // Draw trend line
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.25, y + s * 0.75);
        path.lineTo(x + s * 0.45, y + s * 0.45);
        path.lineTo(x + s * 0.65, y + s * 0.55);
        path.lineTo(x + s * 0.85, y + s * 0.25);
        g2.draw(path);

        // Arrow head at trend tip
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(x + s * 0.7, y + s * 0.25);
        arrow.lineTo(x + s * 0.85, y + s * 0.25);
        arrow.lineTo(x + s * 0.85, y + s * 0.4);
        g2.draw(arrow);
    }

    private void drawLeaderboard(Graphics2D g2, int x, int y, int s) {
        double w = s * 0.22;
        double h1 = s * 0.45;
        double h2 = s * 0.75;
        double h3 = s * 0.35;
        double gap = s * 0.06;
        
        // Podium steps: left (h1), middle (h2), right (h3)
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05, y + s - h1 - s * 0.1, w, h1, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05 + w + gap, y + s - h2 - s * 0.1, w, h2, s * 0.05, s * 0.05));
        g2.fill(new RoundRectangle2D.Double(x + s * 0.05 + 2 * (w + gap), y + s - h3 - s * 0.1, w, h3, s * 0.05, s * 0.05));
        
        // Underline baseline
        g2.setStroke(new BasicStroke(s * 0.07f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.02, y + s - s * 0.1, x + s * 0.98, y + s - s * 0.1));
    }

    private void drawSettings(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.1f));
        double outerRadius = s * 0.46;
        double cx = x + s / 2.0;
        double cy = y + s / 2.0;
        g2.draw(new Ellipse2D.Double(cx - outerRadius / 2.0, cy - outerRadius / 2.0, outerRadius, outerRadius));
        g2.fill(new Ellipse2D.Double(cx - s * 0.09, cy - s * 0.09, s * 0.18, s * 0.18));
        
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0;
            double x1 = cx + (s * 0.16) * Math.cos(angle);
            double y1 = cy + (s * 0.16) * Math.sin(angle);
            double x2 = cx + (s * 0.4) * Math.cos(angle);
            double y2 = cy + (s * 0.4) * Math.sin(angle);
            g2.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
        }
    }

    private void drawLogout(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double door = new Path2D.Double();
        door.moveTo(x + s * 0.45, y + s * 0.12);
        door.lineTo(x + s * 0.15, y + s * 0.12);
        door.lineTo(x + s * 0.15, y + s * 0.88);
        door.lineTo(x + s * 0.45, y + s * 0.88);
        g2.draw(door);
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.35, y + s * 0.5, x + s * 0.85, y + s * 0.5));
        
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(x + s * 0.68, y + s * 0.32);
        arrow.lineTo(x + s * 0.85, y + s * 0.5);
        arrow.lineTo(x + s * 0.68, y + s * 0.68);
        g2.draw(arrow);
    }

    private void drawBell(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.3, y + s * 0.75);
        path.curveTo(x + s * 0.3, y + s * 0.3, x + s * 0.7, y + s * 0.3, x + s * 0.7, y + s * 0.75);
        g2.draw(path);
        g2.draw(new java.awt.geom.Line2D.Double(x + s * 0.2, y + s * 0.75, x + s * 0.8, y + s * 0.75));
        g2.fill(new Arc2D.Double(x + s * 0.42, y + s * 0.75, s * 0.16, s * 0.16, 180, 180, Arc2D.CHORD));
    }

    private void drawChevronLeft(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.6, y + s * 0.2);
        path.lineTo(x + s * 0.3, y + s * 0.5);
        path.lineTo(x + s * 0.6, y + s * 0.8);
        g2.draw(path);
    }

    private void drawChevronRight(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x + s * 0.4, y + s * 0.2);
        path.lineTo(x + s * 0.7, y + s * 0.5);
        path.lineTo(x + s * 0.4, y + s * 0.8);
        g2.draw(path);
    }

    private void drawUserAvatar(Graphics2D g2, int x, int y, int s) {
        g2.setStroke(new BasicStroke(s * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double headRad = s * 0.35;
        g2.draw(new Ellipse2D.Double(x + s * 0.5 - headRad / 2.0, y + s * 0.15, headRad, headRad));
        Path2D.Double shoulders = new Path2D.Double();
        shoulders.moveTo(x + s * 0.15, y + s * 0.85);
        shoulders.curveTo(x + s * 0.2, y + s * 0.58, x + s * 0.8, y + s * 0.58, x + s * 0.85, y + s * 0.85);
        g2.draw(shoulders);
    }
}


