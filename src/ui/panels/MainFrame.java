package ui.panels;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Component;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.components.ModernCard;
import ui.components.VectorIcon;

/**
 * Main application frame containing the structural components of the GUI:
 * Sidebar, Header Toolbar, Status Footer, and CardLayout Central Content Panel.
 */
public class MainFrame extends JFrame {

    private SidebarPanel sidebarPanel;
    private ToolbarPanel toolbarPanel;
    private StatusPanel statusPanel;
    
    private JPanel centralCardPanel;
    private CardLayout cardLayout;
    private DashboardPanel dashboardPanel;
    private QuizPanel quizPanel;

    /**
     * Constructs the main application window and initiates panels.
     */
    public MainFrame() {
        setTitle("DSAVisualizerPro - Interactive Algorithms Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1200, 800);
        setLocationRelativeTo(null); // Center window on user screen

        // Initialize Layout Switcher
        cardLayout = new CardLayout();
        centralCardPanel = new JPanel(cardLayout);
        centralCardPanel.setOpaque(false);

        // Sidebar Panel - triggers card switching on menu click
        sidebarPanel = new SidebarPanel(this::navigateToScreen);

        // Toolbar Header Panel
        toolbarPanel = new ToolbarPanel();
        toolbarPanel.setNavigationCallback(this::navigateToScreen);

        // Status Footer Panel
        statusPanel = new StatusPanel();

        // Register default screens in CardLayout
        DashboardPanel dashboard = new DashboardPanel(this::navigateToScreen);
        dashboardPanel = dashboard;
        centralCardPanel.add(dashboard, "Dashboard");

        // Register Quiz Screen
        quizPanel = new QuizPanel(this::navigateToScreen);
        centralCardPanel.add(quizPanel, "Quiz");

        // Add placeholders for soon-to-be-implemented modules
        centralCardPanel.add(new ArrayVisualizerPanel(), "Arrays");
        centralCardPanel.add(new SortingVisualizerPanel(), "Sorting");
        centralCardPanel.add(new SearchingVisualizerPanel(), "Searching");
        centralCardPanel.add(new StackVisualizerPanel(), "Stack");
        centralCardPanel.add(new QueueVisualizerPanel(), "Queue");
        centralCardPanel.add(new LinkedListVisualizerPanel(), "Linked List");
        centralCardPanel.add(new BinaryTreeVisualizerPanel(), "Tree");
        centralCardPanel.add(new GraphVisualizerPanel(), "Graph");
        centralCardPanel.add(new RecursionVisualizerPanel(), "Recursion");

        // Student Portal Screens
        centralCardPanel.add(createPlaceholderPanel("Progress & Learning Path Tracker", "Analyze completions, streak days, and view recommendations for subsequent modules."), "Progress");
        centralCardPanel.add(createPlaceholderPanel("Student Leaderboard", "Compare scores, speed records, and rankings with peers in the algorithms curriculum."), "Leaderboard");
        centralCardPanel.add(createPlaceholderPanel("Application Settings", "Adjust animation speed defaults, graphics scale, code font sizing, and user account settings."), "Settings");

        // Outer layout nesting
        JPanel mainContentContainer = new JPanel(new BorderLayout());
        mainContentContainer.setOpaque(false);
        mainContentContainer.add(toolbarPanel, BorderLayout.NORTH);
        mainContentContainer.add(centralCardPanel, BorderLayout.CENTER);
        mainContentContainer.add(statusPanel, BorderLayout.SOUTH);

        // Bind Sidebar and Main Contents directly to the JFrame
        setLayout(new BorderLayout());
        add(sidebarPanel, BorderLayout.WEST);
        add(mainContentContainer, BorderLayout.CENTER);

        // Initialize Theme Hooks
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    /**
     * Swaps the active card screen and updates sidebar/header selectors in unison.
     *
     * @param screenName Key identifier of the targeted panel screen.
     */
    public void navigateToScreen(String screenName) {
        if ("Logout".equalsIgnoreCase(screenName)) {
            // Finalize any progress tracking active session
            utils.ProgressTracker.onDashboardOpened(); // transitions to idle
            // Close the main dashboard window and launch the login screen
            dispose();
            auth.LoginFrame.launch();
            return;
        }
        if (screenName.startsWith("Quiz")) {
            String topic = null;
            if (screenName.contains(":")) {
                topic = screenName.substring(screenName.indexOf(":") + 1);
            }
            if (topic != null && !topic.isEmpty()) {
                quizPanel.setCategory(topic);
            } else {
                quizPanel.resetToSetup();
            }
            cardLayout.show(centralCardPanel, "Quiz");
            toolbarPanel.setTitleText("Quiz");
            sidebarPanel.setSelectedItem("Quiz");
            statusPanel.setStatusText("Navigated to Quiz");
            utils.ProgressTracker.onDashboardOpened();
            return;
        }
        cardLayout.show(centralCardPanel, screenName);
        toolbarPanel.setTitleText(screenName);
        sidebarPanel.setSelectedItem(screenName);
        statusPanel.setStatusText("Navigated to " + screenName);

        // Progress Tracking screen transition logging
        if ("Dashboard".equalsIgnoreCase(screenName)) {
            utils.ProgressTracker.onDashboardOpened();
            if (dashboardPanel != null) {
                dashboardPanel.refreshData();
            }
        } else if ("Progress".equalsIgnoreCase(screenName) 
                || "Leaderboard".equalsIgnoreCase(screenName) 
                || "Settings".equalsIgnoreCase(screenName)) {
            utils.ProgressTracker.onDashboardOpened();
        } else {
            // It's a DSA Visualizer screen! Set category to screenName and get default algorithm
            String defaultAlgo = getDefaultAlgorithmForScreen(screenName);
            utils.ProgressTracker.onPanelOpened(screenName, defaultAlgo);
        }
    }

    private String getDefaultAlgorithmForScreen(String screenName) {
        if ("Arrays".equalsIgnoreCase(screenName)) return "Insert at Index";
        if ("Sorting".equalsIgnoreCase(screenName)) return "Bubble Sort";
        if ("Searching".equalsIgnoreCase(screenName)) return "Linear Search";
        if ("Stack".equalsIgnoreCase(screenName)) return "Stack Push";
        if ("Queue".equalsIgnoreCase(screenName)) return "Enqueue";
        if ("Linked List".equalsIgnoreCase(screenName)) return "Insert Head";
        if ("Tree".equalsIgnoreCase(screenName)) return "Insert Node";
        if ("Graph".equalsIgnoreCase(screenName)) return "Dijkstra";
        if ("Recursion".equalsIgnoreCase(screenName)) return "Fibonacci";
        return "None";
    }


    private void applyTheme(Theme theme) {
        getContentPane().setBackground(theme.background);
        // Refresh component layouts
        repaint();
    }

    /**
     * Builds a clean placeholder card panel to represent upcoming features.
     */
    private JPanel createPlaceholderPanel(String title, String details) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        ModernCard card = new ModernCard(new BorderLayout());
        card.setCornerRadius(20);
        card.setShadowSize(6);
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel innerContent = new JPanel();
        innerContent.setLayout(new BoxLayout(innerContent, BoxLayout.Y_AXIS));
        innerContent.setOpaque(false);

        JLabel infoIcon = new JLabel(new VectorIcon(VectorIcon.Type.INFO, 48));
        infoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContent.add(infoIcon);
        innerContent.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContent.add(titleLabel);
        innerContent.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel detailsLabel = new JLabel("<html><center>" + details + "</center></html>");
        detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContent.add(detailsLabel);
        innerContent.add(Box.createRigidArea(new Dimension(0, 24)));

        JLabel statusMsg = new JLabel("Status: Under Development (Approved Phase)");
        statusMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContent.add(statusMsg);

        card.add(innerContent, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);

        // Apply theme color transitions
        ThemeManager.addThemeChangeListener(theme -> {
            titleLabel.setFont(theme.subtitleFont);
            titleLabel.setForeground(theme.textPrimary);
            
            detailsLabel.setFont(theme.bodyFont.deriveFont(13f));
            detailsLabel.setForeground(theme.textSecondary);
            
            statusMsg.setFont(theme.bodyFont.deriveFont(java.awt.Font.BOLD, 12f));
            statusMsg.setForeground(theme.accent);
            
            infoIcon.setForeground(theme.accent);
        });

        return wrapper;
    }
}
