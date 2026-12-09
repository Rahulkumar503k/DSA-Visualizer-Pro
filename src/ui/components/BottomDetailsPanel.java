package ui.components;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.components.ModernCard;
import ui.components.ModernScrollBarUI;

/**
 * A highly polished, IDE-style footer panel displaying complexities,
 * algorithm descriptions, pseudo-code, and a live dry-run execution trace.
 */
public class BottomDetailsPanel extends JPanel {

    // Metrics elements
    private final JLabel bestTimeVal;
    private final JLabel avgTimeVal;
    private final JLabel worstTimeVal;
    private final JLabel spaceVal;
    private final JLabel difficultyVal;
    private final JLabel stableVal;
    private final JLabel inPlaceVal;

    // Tabs
    private final JTabbedPane tabbedPane;
    private final JTextArea descriptionText;
    private final JTextArea pseudoCodeText;
    
    // Dry Run Log
    private final JTextArea dryRunLog;
    private final JScrollPane logScroll;
    private final List<String> logMessages = new ArrayList<>();

    public BottomDetailsPanel() {
        setLayout(new GridLayout(1, 3, 16, 0));
        setOpaque(false);
        setPreferredSize(new Dimension(0, 200));

        // Column 1: Complexity Info (Modern Card)
        ModernCard metricsCard = new ModernCard(new BorderLayout());
        metricsCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel metricsTitle = new JLabel("ALGORITHM PROPERTIES");
        
        JPanel gridPanel = new JPanel(new GridLayout(7, 2, 8, 4));
        gridPanel.setOpaque(false);

        gridPanel.add(new JLabel("Best Time:"));
        bestTimeVal = new JLabel("---");
        gridPanel.add(bestTimeVal);

        gridPanel.add(new JLabel("Avg Time:"));
        avgTimeVal = new JLabel("---");
        gridPanel.add(avgTimeVal);

        gridPanel.add(new JLabel("Worst Time:"));
        worstTimeVal = new JLabel("---");
        gridPanel.add(worstTimeVal);

        gridPanel.add(new JLabel("Space Complexity:"));
        spaceVal = new JLabel("---");
        gridPanel.add(spaceVal);

        gridPanel.add(new JLabel("Difficulty:"));
        difficultyVal = new JLabel("---");
        gridPanel.add(difficultyVal);

        gridPanel.add(new JLabel("Stability:"));
        stableVal = new JLabel("---");
        gridPanel.add(stableVal);

        gridPanel.add(new JLabel("In Place:"));
        inPlaceVal = new JLabel("---");
        gridPanel.add(inPlaceVal);

        metricsCard.add(metricsTitle, BorderLayout.NORTH);
        metricsCard.add(gridPanel, BorderLayout.CENTER);
        add(metricsCard);

        // Column 2: Description & Pseudo-code (Modern Card with tabbed pane)
        ModernCard infoCard = new ModernCard(new BorderLayout());
        infoCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabbedPane = new JTabbedPane();
        
        descriptionText = new JTextArea();
        descriptionText.setEditable(false);
        descriptionText.setLineWrap(true);
        descriptionText.setWrapStyleWord(true);
        descriptionText.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane descScroll = new JScrollPane(descriptionText);
        descScroll.setBorder(null);
        descScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        
        pseudoCodeText = new JTextArea();
        pseudoCodeText.setEditable(false);
        pseudoCodeText.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane pseudoScroll = new JScrollPane(pseudoCodeText);
        pseudoScroll.setBorder(null);
        pseudoScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());

        tabbedPane.addTab("Description", descScroll);
        tabbedPane.addTab("Pseudo Code", pseudoScroll);

        infoCard.add(tabbedPane, BorderLayout.CENTER);
        add(infoCard);

        // Column 3: Live Dry Run Log (Modern Card)
        ModernCard traceCard = new ModernCard(new BorderLayout());
        traceCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel traceTitle = new JLabel("LIVE DRY RUN TRACE");
        
        dryRunLog = new JTextArea();
        dryRunLog.setEditable(false);
        dryRunLog.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        
        logScroll = new JScrollPane(dryRunLog);
        logScroll.setBorder(null);
        logScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());

        traceCard.add(traceTitle, BorderLayout.NORTH);
        traceCard.add(logScroll, BorderLayout.CENTER);
        add(traceCard);

        // Apply theme hook
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void applyTheme(Theme theme) {
        // Headers and titles styling
        // Sub-elements formatting
        for (java.awt.Component c : getComponents()) {
            if (c instanceof ModernCard) {
                ModernCard card = (ModernCard) c;
                for (java.awt.Component inner : card.getComponents()) {
                    if (inner instanceof JLabel && ((JLabel) inner).getText().endsWith("PROPERTIES")) {
                        JLabel label = (JLabel) inner;
                        label.setFont(theme.headerFont.deriveFont(java.awt.Font.BOLD, 12f));
                        label.setForeground(theme.accent);
                        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
                    }
                    if (inner instanceof JLabel && ((JLabel) inner).getText().endsWith("TRACE")) {
                        JLabel label = (JLabel) inner;
                        label.setFont(theme.headerFont.deriveFont(java.awt.Font.BOLD, 12f));
                        label.setForeground(theme.accent);
                        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
                    }
                }
            }
        }

        // Apply background/foreground inside JTabbedPane
        tabbedPane.setFont(theme.headerFont.deriveFont(11f));
        tabbedPane.setBackground(theme.surface);
        tabbedPane.setForeground(theme.textSecondary);

        descriptionText.setBackground(theme.surface);
        descriptionText.setForeground(theme.textPrimary);
        descriptionText.setFont(theme.bodyFont.deriveFont(12f));

        pseudoCodeText.setBackground(theme.surface);
        pseudoCodeText.setForeground(theme.textPrimary);
        pseudoCodeText.setFont(theme.codeFont.deriveFont(11f));

        dryRunLog.setBackground(theme.surface);
        dryRunLog.setForeground(theme.textPrimary);
        dryRunLog.setFont(theme.codeFont.deriveFont(11f));

        // Styling for labels inside grid
        bestTimeVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        bestTimeVal.setForeground(theme.textPrimary);
        avgTimeVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        avgTimeVal.setForeground(theme.textPrimary);
        worstTimeVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        worstTimeVal.setForeground(theme.textPrimary);
        spaceVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        spaceVal.setForeground(theme.textPrimary);
        
        difficultyVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        difficultyVal.setForeground(theme.info);
        stableVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        stableVal.setForeground(theme.textPrimary);
        inPlaceVal.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
        inPlaceVal.setForeground(theme.textPrimary);
    }

    public void updateMetrics(String best, String avg, String worst, String space, String difficulty, String stability, String inPlace) {
        bestTimeVal.setText(best);
        avgTimeVal.setText(avg);
        worstTimeVal.setText(worst);
        spaceVal.setText(space);
        difficultyVal.setText(difficulty);
        
        Theme theme = ThemeManager.getCurrentTheme();
        if (difficulty.equalsIgnoreCase("easy")) {
            difficultyVal.setForeground(theme.success);
        } else if (difficulty.equalsIgnoreCase("medium")) {
            difficultyVal.setForeground(theme.warning);
        } else {
            difficultyVal.setForeground(theme.danger);
        }
        
        stableVal.setText(stability);
        inPlaceVal.setText(inPlace);
    }

    public void setDetails(String description, String pseudoCode) {
        descriptionText.setText(description);
        pseudoCodeText.setText(pseudoCode);
        descriptionText.setCaretPosition(0);
        pseudoCodeText.setCaretPosition(0);
    }

    public void clearLog() {
        logMessages.clear();
        dryRunLog.setText("");
    }

    public void logStep(String message) {
        logMessages.add(message);
        if (logMessages.size() > 50) {
            logMessages.remove(0); // Cap at 50 logs for rendering speed
        }
        StringBuilder sb = new StringBuilder();
        for (String msg : logMessages) {
            sb.append("> ").append(msg).append("\n");
        }
        dryRunLog.setText(sb.toString());
        
        // Auto scroll to bottom
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                int len = dryRunLog.getDocument().getLength();
                dryRunLog.setCaretPosition(len);
            } catch (Exception e) {
                // ignore
            }
        });
    }
}
