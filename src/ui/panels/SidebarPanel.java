package ui.panels;

import javax.swing.JPanel;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.VectorIcon;
import ui.components.RoundedButton;

/**
 * Sidebar navigation panel containing options to switch between different DSA visualizers.
 * Adapts styling dynamically to dark/light modes and supports collapse/expand states.
 */
public class SidebarPanel extends JPanel {
    
    private final Consumer<String> navigationCallback;
    private final List<SidebarItemButton> menuButtons = new ArrayList<>();
    private final List<JLabel> categoryHeaders = new ArrayList<>();
    private String selectedItem = "Dashboard";
    
    private JPanel logoRow;
    private JLabel logoLabel;
    private RoundedButton collapseBtn;
    private boolean isCollapsed = false;

    /**
     * Constructs the sidebar navigation panel.
     *
     * @param navigationCallback Callback executed when a navigation option is clicked.
     */
    public SidebarPanel(Consumer<String> navigationCallback) {
        this.navigationCallback = navigationCallback;
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getCurrentTheme().border),
            BorderFactory.createEmptyBorder(Theme.SPACING_XL, Theme.SPACING_MD, Theme.SPACING_XL, Theme.SPACING_MD)
        ));
        
        // Brand & Collapse Header Row
        logoRow = new JPanel(new BorderLayout());
        logoRow.setOpaque(false);
        logoRow.setMaximumSize(new Dimension(200, 36));
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoLabel = new JLabel("DSA Visualizer Pro");
        logoLabel.setFont(ThemeManager.getCurrentTheme().titleFont.deriveFont(18f));
        logoLabel.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        logoRow.add(logoLabel, BorderLayout.CENTER);

        collapseBtn = new RoundedButton("", RoundedButton.Style.SECONDARY);
        collapseBtn.setCornerRadius(Theme.RADIUS_SM);
        collapseBtn.setIcon(new VectorIcon(VectorIcon.Type.CHEVRON_LEFT, 12));
        collapseBtn.setPreferredSize(new Dimension(28, 28));
        collapseBtn.setToolTipText("Collapse Sidebar");
        collapseBtn.addActionListener(e -> toggleCollapse());
        logoRow.add(collapseBtn, BorderLayout.EAST);

        add(logoRow);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_MD)));

        // Category: GENERAL
        addCategoryHeader("General");
        addNavigationItem("Dashboard", VectorIcon.Type.DASHBOARD);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        
        // Category: ALGORITHMS
        addCategoryHeader("Algorithms");
        addNavigationItem("Arrays", VectorIcon.Type.ARRAY);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Sorting", VectorIcon.Type.SORT);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Searching", VectorIcon.Type.SEARCH);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Stack", VectorIcon.Type.STACK);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Queue", VectorIcon.Type.QUEUE);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Linked List", VectorIcon.Type.LINKED_LIST);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Tree", VectorIcon.Type.TREE);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Graph", VectorIcon.Type.GRAPH);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Recursion", VectorIcon.Type.RECURSION);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));

        // Category: STUDENT
        addCategoryHeader("Student");
        addNavigationItem("Progress", VectorIcon.Type.PROGRESS);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Leaderboard", VectorIcon.Type.LEADERBOARD);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Quiz", VectorIcon.Type.INFO);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));
        addNavigationItem("Settings", VectorIcon.Type.SETTINGS);
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_XS)));

        // Vertical Glue to push Logout to the bottom
        add(Box.createVerticalGlue());
        add(Box.createRigidArea(new Dimension(0, Theme.SPACING_MD)));
        addNavigationItem("Logout", VectorIcon.Type.LOGOUT);

        // Register to receive dynamic theme updates
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void toggleCollapse() {
        isCollapsed = !isCollapsed;
        int targetWidth = isCollapsed ? 64 : 220;

        // Toggle sizes
        setPreferredSize(new Dimension(targetWidth, getHeight()));
        setMinimumSize(new Dimension(targetWidth, 0));
        setMaximumSize(new Dimension(targetWidth, Integer.MAX_VALUE));

        // Update brand logo layout
        if (isCollapsed) {
            logoLabel.setVisible(false);
            logoRow.setMaximumSize(new Dimension(42, 36));
            logoRow.add(collapseBtn, BorderLayout.CENTER); // Center the button when logo is hidden
        } else {
            logoLabel.setVisible(true);
            logoRow.setMaximumSize(new Dimension(200, 36));
            logoRow.add(collapseBtn, BorderLayout.EAST);
        }

        // Hide/Show headers
        for (JLabel header : categoryHeaders) {
            header.setVisible(!isCollapsed);
        }

        // Update menu buttons layout
        for (SidebarItemButton btn : menuButtons) {
            btn.setCollapsed(isCollapsed);
        }

        // Toggle chevron icon
        collapseBtn.setIcon(new VectorIcon(isCollapsed ? VectorIcon.Type.CHEVRON_RIGHT : VectorIcon.Type.CHEVRON_LEFT, 12));
        collapseBtn.setToolTipText(isCollapsed ? "Expand Sidebar" : "Collapse Sidebar");

        // Refresh borders
        if (isCollapsed) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getCurrentTheme().border),
                BorderFactory.createEmptyBorder(Theme.SPACING_XL, Theme.SPACING_XS, Theme.SPACING_XL, Theme.SPACING_XS)
            ));
        } else {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getCurrentTheme().border),
                BorderFactory.createEmptyBorder(Theme.SPACING_XL, Theme.SPACING_MD, Theme.SPACING_XL, Theme.SPACING_MD)
            ));
        }

        revalidate();
        repaint();
        if (getParent() != null) {
            getParent().revalidate();
            getParent().repaint();
        }
    }

    private void addCategoryHeader(String title) {
        JLabel header = new JLabel(title.toUpperCase());
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        add(header);
        categoryHeaders.add(header);
        
        ThemeManager.addThemeChangeListener(theme -> {
            header.setFont(theme.bodyFont.deriveFont(Font.BOLD, 10f));
            header.setForeground(theme.textSecondary);
        });
    }

    private void addNavigationItem(String name, VectorIcon.Type iconType) {
        SidebarItemButton btn = new SidebarItemButton(name, iconType);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(btn);
        menuButtons.add(btn);
    }

    private void applyTheme(Theme theme) {
        setBackground(theme.sidebarBackground);
        logoLabel.setFont(theme.titleFont.deriveFont(18f));
        logoLabel.setForeground(theme.textPrimary);
        
        if (isCollapsed) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, theme.border),
                BorderFactory.createEmptyBorder(Theme.SPACING_XL, Theme.SPACING_XS, Theme.SPACING_XL, Theme.SPACING_XS)
            ));
        } else {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, theme.border),
                BorderFactory.createEmptyBorder(Theme.SPACING_XL, Theme.SPACING_MD, Theme.SPACING_XL, Theme.SPACING_MD)
            ));
        }
        
        repaint();
    }

    /**
     * Forces selection of a sidebar item programmatically.
     *
     * @param itemName Name of the menu item to select.
     */
    public void setSelectedItem(String itemName) {
        this.selectedItem = itemName;
        for (SidebarItemButton btn : menuButtons) {
            btn.updateSelectionState();
        }
        repaint();
    }

    /**
     * Custom flat button used exclusively for sidebar navigation.
     */
    private class SidebarItemButton extends JButton {
        private final String itemName;
        private final VectorIcon.Type iconType;
        private boolean isHovered = false;

        public SidebarItemButton(String itemName, VectorIcon.Type iconType) {
            super(itemName);
            this.itemName = itemName;
            this.iconType = iconType;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setHorizontalAlignment(JButton.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            // Set margins
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            setMaximumSize(new Dimension(220, 42));
            setPreferredSize(new Dimension(200, 42));

            setIcon(new VectorIcon(iconType, 18));
            setIconTextGap(14);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        setSelectedItem(itemName);
                        if (navigationCallback != null) {
                            navigationCallback.accept(itemName);
                        }
                    }
                }
            });

            ThemeManager.addThemeChangeListener(t -> {
                setFont(t.headerFont.deriveFont(java.awt.Font.PLAIN));
                updateSelectionState();
            });
        }

        public void setCollapsed(boolean collapsed) {
            if (collapsed) {
                setText("");
                setHorizontalAlignment(JButton.CENTER);
                setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
                setMaximumSize(new Dimension(42, 42));
                setPreferredSize(new Dimension(42, 42));
                setAlignmentX(Component.CENTER_ALIGNMENT);
            } else {
                setText(itemName);
                setHorizontalAlignment(JButton.LEFT);
                setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
                setMaximumSize(new Dimension(220, 42));
                setPreferredSize(new Dimension(200, 42));
                setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            revalidate();
            repaint();
        }

        public void updateSelectionState() {
            Theme theme = ThemeManager.getCurrentTheme();
            boolean isSelected = selectedItem.equals(itemName);

            if (isSelected) {
                setForeground(theme.accent);
                setIcon(new VectorIcon(iconType, 18, theme.accent));
            } else {
                setForeground(theme.textSecondary);
                setIcon(new VectorIcon(iconType, 18, theme.textSecondary));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);

            Theme theme = ThemeManager.getCurrentTheme();
            boolean isSelected = selectedItem.equals(itemName);
            
            int width = getWidth();
            int height = getHeight();

            if (isSelected) {
                g2.setColor(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 25));
                g2.fillRoundRect(0, 0, width, height, Theme.RADIUS_SM, Theme.RADIUS_SM);

                g2.setColor(theme.accent);
                g2.fillRoundRect(0, 4, 4, height - 8, 2, 2);
            } else if (isHovered) {
                g2.setColor(new Color(theme.textSecondary.getRed(), theme.textSecondary.getGreen(), theme.textSecondary.getBlue(), 15));
                g2.fillRoundRect(0, 0, width, height, Theme.RADIUS_SM, Theme.RADIUS_SM);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
