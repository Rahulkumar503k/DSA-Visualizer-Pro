package ui.components;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.StyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.Element;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernButton;
import ui.components.VectorIcon;

/**
 * A professional read-only Java Code Viewer with syntax highlighting,
 * line numbering, copy capability, searching, collapsing, and execution line highlights.
 */
public class JavaCodeViewer extends JPanel {

    private final JTextPane textPane;
    private final JScrollPane scrollPane;
    private final LineNumberGutter gutter;
    
    private final JTextField searchField;
    private final ModernButton copyButton;
    private final ModernButton collapseButton;

    private String originalCode = "";
    private int currentHighlightedLine = -1;
    private boolean methodsCollapsed = false;

    // Attributes for syntax highlighting
    private SimpleAttributeSet keywordAttr;
    private SimpleAttributeSet stringAttr;
    private SimpleAttributeSet commentAttr;
    private SimpleAttributeSet numberAttr;
    private SimpleAttributeSet normalAttr;
    private SimpleAttributeSet executingLineAttr;

    public JavaCodeViewer() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Code Panel styling
        textPane = new JTextPane() {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                // Prevent line wrapping, allow horizontal scroll
                return getParent() == null || getUI().getPreferredSize(this).width <= getParent().getWidth();
            }
        };
        textPane.setEditable(false);
        textPane.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        gutter = new LineNumberGutter();
        scrollPane = new JScrollPane(textPane);
        scrollPane.setRowHeaderView(gutter);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Header controls (Search, Copy, Collapse)
        JPanel controlHeader = new JPanel(new BorderLayout());
        controlHeader.setOpaque(false);
        controlHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        JLabelSearch searchIcon = new JLabelSearch();
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(140, 28));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { performSearch(); }
            public void removeUpdate(DocumentEvent e) { performSearch(); }
            public void changedUpdate(DocumentEvent e) { performSearch(); }
        });
        searchPanel.add(searchIcon);
        searchPanel.add(searchField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        
        collapseButton = new ModernButton("Collapse Methods", ModernButton.Style.SECONDARY);
        collapseButton.setPreferredSize(new Dimension(130, 28));
        collapseButton.setFont(collapseButton.getFont().deriveFont(11f));
        collapseButton.addActionListener(e -> toggleCollapse());

        copyButton = new ModernButton("Copy", ModernButton.Style.SECONDARY);
        copyButton.setIcon(new VectorIcon(VectorIcon.Type.INFO, 12)); // Reuse info icon as placeholder
        copyButton.setPreferredSize(new Dimension(70, 28));
        copyButton.setFont(copyButton.getFont().deriveFont(11f));
        copyButton.addActionListener(e -> copyToClipboard());

        buttonPanel.add(collapseButton);
        buttonPanel.add(copyButton);

        controlHeader.add(searchPanel, BorderLayout.WEST);
        controlHeader.add(buttonPanel, BorderLayout.EAST);
        
        add(controlHeader, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        initializeStyles();
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void initializeStyles() {
        keywordAttr = new SimpleAttributeSet();
        stringAttr = new SimpleAttributeSet();
        commentAttr = new SimpleAttributeSet();
        numberAttr = new SimpleAttributeSet();
        normalAttr = new SimpleAttributeSet();
        executingLineAttr = new SimpleAttributeSet();
    }

    private void applyTheme(Theme theme) {
        textPane.setBackground(theme.surface);
        textPane.setForeground(theme.textPrimary);
        textPane.setFont(theme.codeFont);
        
        scrollPane.setBorder(BorderFactory.createLineBorder(theme.border));

        // Style colors configuration
        StyleConstants.setFontFamily(normalAttr, theme.codeFont.getFamily());
        StyleConstants.setFontSize(normalAttr, theme.codeFont.getSize());
        StyleConstants.setForeground(normalAttr, theme.textPrimary);

        StyleConstants.setFontFamily(keywordAttr, theme.codeFont.getFamily());
        StyleConstants.setFontSize(keywordAttr, theme.codeFont.getSize());
        StyleConstants.setBold(keywordAttr, true);
        StyleConstants.setForeground(keywordAttr, theme.accent); // Indigo/Accent for keywords

        StyleConstants.setFontFamily(stringAttr, theme.codeFont.getFamily());
        StyleConstants.setFontSize(stringAttr, theme.codeFont.getSize());
        StyleConstants.setForeground(stringAttr, theme.success); // Green for strings

        StyleConstants.setFontFamily(commentAttr, theme.codeFont.getFamily());
        StyleConstants.setFontSize(commentAttr, theme.codeFont.getSize());
        StyleConstants.setItalic(commentAttr, true);
        StyleConstants.setForeground(commentAttr, theme.textSecondary); // Muted gray/blue for comments

        StyleConstants.setFontFamily(numberAttr, theme.codeFont.getFamily());
        StyleConstants.setFontSize(numberAttr, theme.codeFont.getSize());
        StyleConstants.setForeground(numberAttr, theme.info); // Cyan for numbers

        // Executing line background color highlight (soft warning amber tint)
        StyleConstants.setBackground(executingLineAttr, new Color(theme.warning.getRed(), theme.warning.getGreen(), theme.warning.getBlue(), 50));

        searchField.setBackground(theme.surface);
        searchField.setForeground(theme.textPrimary);
        searchField.setBorder(BorderFactory.createLineBorder(theme.border));
        searchField.setFont(theme.bodyFont.deriveFont(12f));

        updateCodeFormatting();
        gutter.repaint();
    }

    public void setCode(String code) {
        this.originalCode = code;
        this.currentHighlightedLine = -1;
        updateCodeFormatting();
    }

    public String getCode() {
        return originalCode;
    }

    private void toggleCollapse() {
        methodsCollapsed = !methodsCollapsed;
        collapseButton.setText(methodsCollapsed ? "Expand Methods" : "Collapse Methods");
        updateCodeFormatting();
    }

    private void updateCodeFormatting() {
        String codeToDisplay = originalCode;
        if (methodsCollapsed) {
            codeToDisplay = collapseMethodBodies(originalCode);
        }

        textPane.setText(codeToDisplay);
        applySyntaxHighlighting(codeToDisplay);
        
        // Re-highlight line if valid
        if (currentHighlightedLine != -1) {
            highlightLine(currentHighlightedLine);
        }
    }

    private String collapseMethodBodies(String code) {
        // Simple brace balancer to collapse method bodies
        StringBuilder sb = new StringBuilder();
        int length = code.length();
        boolean insideMethod = false;
        int braceCount = 0;

        for (int i = 0; i < length; i++) {
            char c = code.charAt(i);
            if (c == '{' && i > 0 && code.substring(0, i).contains("void") && !insideMethod) {
                insideMethod = true;
                braceCount = 1;
                sb.append("{ ... }");
            } else if (insideMethod) {
                if (c == '{') braceCount++;
                else if (c == '}') {
                    braceCount--;
                    if (braceCount == 0) {
                        insideMethod = false;
                    }
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void applySyntaxHighlighting(String code) {
        StyledDocument doc = textPane.getStyledDocument();
        doc.setCharacterAttributes(0, code.length(), normalAttr, true);

        // Keywords regex
        Pattern keywordsPattern = Pattern.compile("\\b(public|protected|private|class|interface|enum|void|int|double|float|boolean|char|long|short|byte|static|final|volatile|transient|synchronized|native|strictfp|return|if|else|for|while|do|switch|case|default|break|continue|new|null|true|false|this|super|throw|throws|try|catch|finally|import|package)\\b");
        Matcher km = keywordsPattern.matcher(code);
        while (km.find()) {
            doc.setCharacterAttributes(km.start(), km.end() - km.start(), keywordAttr, false);
        }

        // Numbers regex
        Pattern numbersPattern = Pattern.compile("\\b\\d+\\b");
        Matcher nm = numbersPattern.matcher(code);
        while (nm.find()) {
            doc.setCharacterAttributes(nm.start(), nm.end() - nm.start(), numberAttr, false);
        }

        // Strings regex
        Pattern stringsPattern = Pattern.compile("\"([^\"\\\\]|\\\\.)*\"");
        Matcher sm = stringsPattern.matcher(code);
        while (sm.find()) {
            doc.setCharacterAttributes(sm.start(), sm.end() - sm.start(), stringAttr, false);
        }

        // Comments regex (single line & multi line)
        Pattern commentsPattern = Pattern.compile("//.*|/\\*(?s).*?\\*/");
        Matcher cm = commentsPattern.matcher(code);
        while (cm.find()) {
            doc.setCharacterAttributes(cm.start(), cm.end() - cm.start(), commentAttr, false);
        }
    }

    /**
     * Highlights a 1-indexed line in the Java Code Viewer.
     *
     * @param line 1-indexed line number.
     */
    public void highlightLine(int line) {
        this.currentHighlightedLine = line;
        
        StyledDocument doc = textPane.getStyledDocument();
        // Clear previous background highlight by re-applying base formatting
        applySyntaxHighlighting(textPane.getText());

        if (line <= 0) return;

        Element root = doc.getDefaultRootElement();
        int lineCount = root.getElementCount();
        if (line > lineCount) return;

        Element lineElement = root.getElement(line - 1);
        int start = lineElement.getStartOffset();
        int end = lineElement.getEndOffset();

        // Highlight line character block
        doc.setCharacterAttributes(start, end - start, executingLineAttr, false);

        // Auto-scroll highlighted line into view
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                Rectangle rect = textPane.modelToView2D(start).getBounds();
                // Expand box height slightly for better visual framing
                rect.height = rect.height * 2;
                textPane.scrollRectToVisible(rect);
            } catch (Exception e) {
                // ignore
            }
        });
        
        gutter.repaint();
    }

    private void performSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            updateCodeFormatting();
            return;
        }

        String text = textPane.getText().toLowerCase();
        StyledDocument doc = textPane.getStyledDocument();
        
        SimpleAttributeSet searchAttr = new SimpleAttributeSet();
        StyleConstants.setBackground(searchAttr, Color.YELLOW);
        StyleConstants.setForeground(searchAttr, Color.BLACK);

        int pos = 0;
        while ((pos = text.indexOf(query, pos)) >= 0) {
            doc.setCharacterAttributes(pos, query.length(), searchAttr, false);
            pos += query.length();
        }
    }

    private void copyToClipboard() {
        String code = textPane.getText();
        StringSelection selection = new StringSelection(code);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
    }

    private static class JLabelSearch extends javax.swing.JLabel {
        public JLabelSearch() {
            setPreferredSize(new Dimension(16, 16));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);
            Theme theme = ThemeManager.getCurrentTheme();
            g2.setColor(theme.textSecondary);
            g2.setStroke(new java.awt.BasicStroke(1.5f));
            g2.drawOval(2, 2, 8, 8);
            g2.drawLine(9, 9, 13, 13);
            g2.dispose();
        }
    }

    /**
     * Component that draws the line number gutter on the row header.
     */
    private class LineNumberGutter extends JComponent {

        public LineNumberGutter() {
            textPane.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { repaint(); }
                public void removeUpdate(DocumentEvent e) { repaint(); }
                public void changedUpdate(DocumentEvent e) { repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(40, textPane.getHeight());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Theme theme = ThemeManager.getCurrentTheme();
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);

            // Gutter background
            g2.setColor(theme.surface.darker());
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Right border line
            g2.setColor(theme.border);
            g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());

            g2.setFont(theme.codeFont.deriveFont(11f));
            StyledDocument doc = textPane.getStyledDocument();
            Element root = doc.getDefaultRootElement();
            int lineCount = root.getElementCount();

            for (int i = 0; i < lineCount; i++) {
                try {
                    Rectangle rect = textPane.modelToView2D(root.getElement(i).getStartOffset()).getBounds();
                    String lineStr = String.valueOf(i + 1);
                    
                    // Highlight numbers of currently executing line
                    if (i == currentHighlightedLine - 1) {
                        g2.setColor(theme.warning);
                        g2.setFont(theme.codeFont.deriveFont(java.awt.Font.BOLD, 11f));
                    } else {
                        g2.setColor(theme.textSecondary);
                        g2.setFont(theme.codeFont.deriveFont(java.awt.Font.PLAIN, 11f));
                    }

                    int textW = g2.getFontMetrics().stringWidth(lineStr);
                    int textY = rect.y + g2.getFontMetrics().getAscent() + (rect.height - g2.getFontMetrics().getHeight()) / 2;
                    g2.drawString(lineStr, getWidth() - textW - 8, textY);
                } catch (Exception e) {
                    // ignore
                }
            }
            g2.dispose();
        }
    }
}
