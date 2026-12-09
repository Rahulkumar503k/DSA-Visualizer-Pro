package ui.panels;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;
import java.util.function.Consumer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import entity.User;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernCard;
import ui.components.VectorIcon;
import ui.components.RoundedButton;
import ui.components.ModernScrollBarUI;

/**
 * Premium student dashboard serving as an interactive SaaS hub.
 * Displays progress trackers, custom bezier data charts, revision schedules, and category shortcuts.
 */
public class DashboardPanel extends JPanel {

    private final Consumer<String> navigationCallback;

    private JLabel welcomeTitleLabel;
    private JLabel studyTimeLabel;
    private JLabel progressPercentLabel;
    private JLabel completedAlgosLabel;
    private JLabel streakLabel;
    
    private JPanel continueGridPanel;
    private JPanel timelineContainerPanel;

    private JLabel valTotalQuizzes;
    private JLabel valHighestScore;
    private JLabel valAvgScore;
    private JLabel valQuizProgress;
    private JLabel valLastQuiz;

    public DashboardPanel(Consumer<String> navigationCallback) {
        this.navigationCallback = navigationCallback;
        
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(Theme.SPACING_SM, Theme.SPACING_MD, Theme.SPACING_SM, Theme.SPACING_MD));

        // Main content panel using GridBagLayout
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // 1. Welcome Card (Indigo-Purple Gradient Header)
        ModernCard welcomeCard = new ModernCard(Theme.RADIUS_LG, 4, true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();
                
                int x = isDrawShadow() ? getShadowSize() : 0;
                int y = isDrawShadow() ? getShadowSize() : 0;
                int width = getWidth() - (isDrawShadow() ? (2 * getShadowSize()) : 0);
                int height = getHeight() - (isDrawShadow() ? (2 * getShadowSize()) : 0);

                if (isDrawShadow() && getShadowSize() > 0) {
                    RenderUtils.drawRoundedCard(g2, x, y, width, height, getCornerRadius(), theme.surface, getShadowSize());
                }

                // Smooth premium gradient background
                GradientPaint gp = new GradientPaint(
                    x, y, theme.accent,
                    x + width, y + height, new Color(139, 92, 246) // Purple-500
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(x, y, width, height, getCornerRadius(), getCornerRadius()));
                g2.dispose();
            }
        };
        welcomeCard.setLayout(new BorderLayout());
        welcomeCard.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel welcomeInfo = new JPanel();
        welcomeInfo.setLayout(new BoxLayout(welcomeInfo, BoxLayout.Y_AXIS));
        welcomeInfo.setOpaque(false);

        JLabel welcomeTitle = new JLabel("Welcome back, Learner! 👋");
        welcomeTitleLabel = welcomeTitle;
        welcomeTitle.setForeground(Color.WHITE);
        JLabel welcomeSub = new JLabel("Ready to master data structures? Pick up where you left off to maintain your streak.");
        welcomeSub.setForeground(new Color(233, 225, 255));

        welcomeInfo.add(welcomeTitle);
        welcomeInfo.add(Box.createVerticalStrut(2));
        welcomeInfo.add(welcomeSub);

        JPanel welcomeAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        welcomeAction.setOpaque(false);
        RoundedButton continueBtn = new RoundedButton("Continue: Merge Sort", RoundedButton.Style.PRIMARY);
        continueBtn.setCornerRadius(Theme.RADIUS_MD);
        continueBtn.setForeground(ThemeManager.getCurrentTheme().accent);
        continueBtn.setBackground(Color.WHITE);
        continueBtn.addActionListener(e -> {
            try {
                User currentUser = service.AuthenticationService.getLoggedInUser();
                int userId = (currentUser != null) ? currentUser.getId() : 1;
                String query = "SELECT category FROM user_progress WHERE user_id = ? ORDER BY id DESC LIMIT 1";
                try (Connection conn = database.DatabaseManager.getConnection();
                     PreparedStatement ps = conn.prepareStatement(query)) {
                     ps.setInt(1, userId);
                     try (ResultSet rs = ps.executeQuery()) {
                         if (rs.next()) {
                             String cat = rs.getString("category");
                             if (!"Dashboard".equalsIgnoreCase(cat)) {
                                 navigationCallback.accept(cat);
                                 return;
                             }
                         }
                     }
                 }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            navigationCallback.accept("Sorting");
        });
        welcomeAction.add(continueBtn);

        welcomeCard.add(welcomeInfo, BorderLayout.CENTER);
        welcomeCard.add(welcomeAction, BorderLayout.EAST);

        gbc.gridy = 0;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 8, 0);
        contentPanel.add(welcomeCard, gbc);

        // 2. Metrics Quick Grid (4 Columns)
        JPanel metricsGrid = new JPanel(new GridLayout(1, 4, Theme.SPACING_MD, Theme.SPACING_MD));
        metricsGrid.setOpaque(false);
        metricsGrid.setPreferredSize(new Dimension(0, 60));

        metricsGrid.add(createMetricCard("0.0 hrs", "Total Study Time", VectorIcon.Type.SPEED, 1));
        metricsGrid.add(createMetricCard("0%", "Progress %", VectorIcon.Type.PROGRESS, 2));
        metricsGrid.add(createMetricCard("0 / 45", "Algorithms Completed", VectorIcon.Type.INFO, 3));
        metricsGrid.add(createMetricCard("0 Days", "Daily Streak 🔥", VectorIcon.Type.PLAY, 4));

        gbc.gridy = 1;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 8, 0);
        contentPanel.add(metricsGrid, gbc);

        // 3. Continue Learning Section (Dynamic modules with progress bars)
        JLabel continueTitle = new JLabel("Continue Learning");
        continueTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        gbc.gridy = 2;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 4, 0);
        contentPanel.add(continueTitle, gbc);

        JPanel continueGrid = new JPanel(new GridLayout(1, 3, Theme.SPACING_MD, Theme.SPACING_MD));
        continueGridPanel = continueGrid;
        continueGrid.setOpaque(false);
        continueGrid.setPreferredSize(new Dimension(0, 75));

        gbc.gridy = 3;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 8, 0);
        contentPanel.add(continueGrid, gbc);

        // 4. Two-Column Dashboard Split
        JPanel columnsPanel = new JPanel(new GridLayout(1, 2, Theme.SPACING_LG, Theme.SPACING_LG));
        columnsPanel.setOpaque(false);

        // Left Column: Progress Chart & Quick launch
        JPanel leftCol = new JPanel(new GridBagLayout());
        leftCol.setOpaque(false);
        GridBagConstraints gbcL = new GridBagConstraints();
        gbcL.gridx = 0;
        gbcL.fill = GridBagConstraints.BOTH;
        gbcL.weightx = 1.0;

        ModernCard chartCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        chartCard.setLayout(new BorderLayout());
        chartCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel chartTitle = new JLabel("Weekly Activity & Progress");
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(new MiniProgressChart(), BorderLayout.CENTER);
        
        gbcL.gridy = 0;
        gbcL.weighty = 0.55;
        gbcL.insets = new Insets(0, 0, 8, 0);
        leftCol.add(chartCard, gbcL);

        ModernCard launchCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        launchCard.setLayout(new BorderLayout());
        launchCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel launchTitle = new JLabel("Quick Launch Modules");
        launchCard.add(launchTitle, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        String[] modules = {"Arrays", "Sorting", "Searching", "Stack", "Queue", "Linked List", "Tree", "Graph", "Recursion"};
        for (String mod : modules) {
            RoundedButton modBtn = new RoundedButton(mod, RoundedButton.Style.SECONDARY);
            modBtn.setCornerRadius(Theme.RADIUS_MD);
            modBtn.addActionListener(e -> navigationCallback.accept(mod));
            buttonsPanel.add(modBtn);
        }
        launchCard.add(buttonsPanel, BorderLayout.CENTER);
        
        gbcL.gridy = 1;
        gbcL.weighty = 0.45;
        gbcL.insets = new Insets(0, 0, 0, 0);
        leftCol.add(launchCard, gbcL);

        // Right Column: Recent Activity (Timeline style) & Revision Calendar
        JPanel rightCol = new JPanel(new GridBagLayout());
        rightCol.setOpaque(false);
        GridBagConstraints gbcR = new GridBagConstraints();
        gbcR.gridx = 0;
        gbcR.fill = GridBagConstraints.BOTH;
        gbcR.weightx = 1.0;

        ModernCard recentCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        recentCard.setLayout(new BorderLayout());
        recentCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel recentTitle = new JLabel("Recent Activity Timeline");
        recentCard.add(recentTitle, BorderLayout.NORTH);

        JPanel timelineContainer = createTimelinePanel();
        timelineContainerPanel = timelineContainer;
        timelineContainer.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        recentCard.add(timelineContainer, BorderLayout.CENTER);
        
        gbcR.gridy = 0;
        gbcR.weighty = 0.55;
        gbcR.insets = new Insets(0, 0, 8, 0);
        rightCol.add(recentCard, gbcR);

        ModernCard quizAnalyticsCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        quizAnalyticsCard.setLayout(new BorderLayout());
        quizAnalyticsCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel quizAnalyticsTitle = new JLabel("Quiz Performance Analytics");
        quizAnalyticsCard.add(quizAnalyticsTitle, BorderLayout.NORTH);

        JPanel quizAnalyticsList = new JPanel();
        quizAnalyticsList.setLayout(new BoxLayout(quizAnalyticsList, BoxLayout.Y_AXIS));
        quizAnalyticsList.setOpaque(false);
        quizAnalyticsList.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        valTotalQuizzes = new JLabel("0");
        valHighestScore = new JLabel("0.0%");
        valAvgScore = new JLabel("0.0%");
        valQuizProgress = new JLabel("0 / 9 Topics");
        valLastQuiz = new JLabel("None");

        quizAnalyticsList.add(createAnalyticRow("Total Quizzes Attempted", valTotalQuizzes));
        quizAnalyticsList.add(Box.createVerticalStrut(4));
        quizAnalyticsList.add(createAnalyticRow("Highest Score %", valHighestScore));
        quizAnalyticsList.add(Box.createVerticalStrut(4));
        quizAnalyticsList.add(createAnalyticRow("Average Score %", valAvgScore));
        quizAnalyticsList.add(Box.createVerticalStrut(4));
        quizAnalyticsList.add(createAnalyticRow("Topics Attempted", valQuizProgress));
        quizAnalyticsList.add(Box.createVerticalStrut(4));
        quizAnalyticsList.add(createAnalyticRow("Last Quiz Attempt", valLastQuiz));

        quizAnalyticsCard.add(quizAnalyticsList, BorderLayout.CENTER);
        
        gbcR.gridy = 1;
        gbcR.weighty = 0.45;
        gbcR.insets = new Insets(0, 0, 0, 0);
        rightCol.add(quizAnalyticsCard, gbcR);

        columnsPanel.add(leftCol);
        columnsPanel.add(rightCol);

        gbc.gridy = 4;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(columnsPanel, gbc);

        add(contentPanel, BorderLayout.CENTER);

        // Dynamic theme styling mappings
        ThemeManager.addThemeChangeListener(theme -> {
            setBackground(theme.background);
            
            welcomeTitleLabel.setFont(theme.titleFont.deriveFont(Font.BOLD, 22f));
            continueBtn.setFont(theme.headerFont.deriveFont(Font.BOLD, 12f));
            continueTitle.setFont(theme.subtitleFont.deriveFont(15f));
            continueTitle.setForeground(theme.textPrimary);

            chartTitle.setFont(theme.headerFont.deriveFont(14f));
            chartTitle.setForeground(theme.textPrimary);

            launchTitle.setFont(theme.headerFont.deriveFont(14f));
            launchTitle.setForeground(theme.textPrimary);

            recentTitle.setFont(theme.headerFont.deriveFont(14f));
            recentTitle.setForeground(theme.textPrimary);

            quizAnalyticsTitle.setFont(theme.headerFont.deriveFont(14f));
            quizAnalyticsTitle.setForeground(theme.textPrimary);
            
            repaint();
        });
    }

    private JPanel createMetricCard(String value, String label, VectorIcon.Type iconType, int cardType) {
        ModernCard card = new ModernCard(Theme.RADIUS_MD, 4, true);
        card.setLayout(new BorderLayout(8, 0));
        card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel iconLabel = new JLabel(new VectorIcon(iconType, 22));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel valLabel = new JLabel(value);
        JLabel lblLabel = new JLabel(label);
        
        if (cardType == 1) studyTimeLabel = valLabel;
        else if (cardType == 2) progressPercentLabel = valLabel;
        else if (cardType == 3) completedAlgosLabel = valLabel;
        else if (cardType == 4) streakLabel = valLabel;
        
        textPanel.add(valLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(lblLabel);

        card.add(textPanel, BorderLayout.CENTER);

        ThemeManager.addThemeChangeListener(theme -> {
            valLabel.setFont(theme.headerFont.deriveFont(Font.BOLD, 17f));
            valLabel.setForeground(theme.textPrimary);
            lblLabel.setFont(theme.bodyFont.deriveFont(11f));
            lblLabel.setForeground(theme.textSecondary);
            iconLabel.setForeground(theme.accent);
        });

        return card;
    }

    private JPanel createContinueCard(String title, String category, int percentage, String stepInfo) {
        ModernCard card = new ModernCard(Theme.RADIUS_LG, 4, true);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        // Top Row
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel catLabel = new JLabel(category.toUpperCase());
        JLabel stepLabel = new JLabel(stepInfo);
        topPanel.add(catLabel, BorderLayout.WEST);
        topPanel.add(stepLabel, BorderLayout.EAST);
        card.add(topPanel, BorderLayout.NORTH);

        // Center Row
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        JLabel percentLabel = new JLabel(percentage + "%");
        centerPanel.add(titleLabel, BorderLayout.WEST);
        centerPanel.add(percentLabel, BorderLayout.EAST);
        card.add(centerPanel, BorderLayout.CENTER);

        // Bottom progress bar track
        JPanel progressWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();

                int w = getWidth();
                int h = 4;
                int yOffset = (getHeight() - h) / 2;

                // Track Background
                g2.setColor(theme.border);
                g2.fill(new RoundRectangle2D.Double(0, yOffset, w, h, 3, 3));

                // Progress Track
                g2.setColor(theme.accent);
                int progressW = w * percentage / 100;
                g2.fill(new RoundRectangle2D.Double(0, yOffset, progressW, h, 3, 3));
                g2.dispose();
            }
        };
        progressWrapper.setPreferredSize(new Dimension(0, 6));
        progressWrapper.setOpaque(false);
        card.add(progressWrapper, BorderLayout.SOUTH);

        // Styling transitions
        ThemeManager.addThemeChangeListener(theme -> {
            catLabel.setFont(theme.bodyFont.deriveFont(Font.BOLD, 9f));
            catLabel.setForeground(theme.textSecondary);
            stepLabel.setFont(theme.bodyFont.deriveFont(11f));
            stepLabel.setForeground(theme.textSecondary);
            titleLabel.setFont(theme.headerFont.deriveFont(14f));
            titleLabel.setForeground(theme.textPrimary);
            percentLabel.setFont(theme.headerFont.deriveFont(Font.BOLD, 13f));
            percentLabel.setForeground(theme.accent);
        });

        // Click target to visualizer
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                navigationCallback.accept(category);
            }
        });

        return card;
    }

    private JPanel createTimelinePanel() {
        JPanel container = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();

                // Draw vertical line offset to line up with circular nodes
                g2.setColor(theme.border);
                g2.setStroke(new BasicStroke(2.0f));
                int x = 20; // coordinate matching the circular node
                g2.draw(new java.awt.geom.Line2D.Double(x, 15, x, getHeight() - 15));
                g2.dispose();
            }
        };
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);
        return container;
    }

    private JPanel createTimelineRow(String title, String status, String time, Color nodeColor) {
        JPanel row = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);
                Theme theme = ThemeManager.getCurrentTheme();

                // Draw circular node outline & solid center fill
                int cy = getHeight() / 2;
                int cx = 20;
                int rad = 8;
                g2.setColor(theme.surface);
                g2.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
                
                g2.setColor(nodeColor);
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
                
                g2.fill(new Ellipse2D.Double(cx - 3, cy - 3, 6, 6));
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 42, 3, 12));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel desc = new JLabel("<html><b>" + title + "</b></html>");
        JLabel statusLabel = new JLabel(status);

        textPanel.add(desc);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(statusLabel);

        row.add(textPanel, BorderLayout.CENTER);

        JLabel timeLabel = new JLabel(time);
        row.add(timeLabel, BorderLayout.EAST);

        ThemeManager.addThemeChangeListener(theme -> {
            desc.setFont(theme.bodyFont.deriveFont(12f));
            desc.setForeground(theme.textPrimary);
            statusLabel.setFont(theme.bodyFont.deriveFont(11f));
            statusLabel.setForeground(theme.textSecondary);
            timeLabel.setFont(theme.bodyFont.deriveFont(11f));
            timeLabel.setForeground(theme.textSecondary);
        });

        return row;
    }

    private JPanel createUpcomingRow(String name, String priority, String schedule) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JLabel bullet = new JLabel("⟳");
        bullet.setFont(new Font("Segoe UI", Font.BOLD, 14));
        row.add(bullet, BorderLayout.WEST);

        JLabel desc = new JLabel("<html><b>" + name + "</b> <font color='#F59E0B'>(" + priority + ")</font></html>");
        row.add(desc, BorderLayout.CENTER);

        JLabel sched = new JLabel(schedule);
        row.add(sched, BorderLayout.EAST);

        ThemeManager.addThemeChangeListener(theme -> {
            desc.setFont(theme.bodyFont.deriveFont(12f));
            desc.setForeground(theme.textPrimary);
            sched.setFont(theme.bodyFont.deriveFont(11f));
            sched.setForeground(theme.textSecondary);
            bullet.setForeground(theme.accent);
        });

        return row;
    }

    private JPanel createAnalyticRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JLabel label = new JLabel(labelText);
        row.add(label, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);

        ThemeManager.addThemeChangeListener(theme -> {
            label.setFont(theme.bodyFont.deriveFont(12f));
            label.setForeground(theme.textSecondary);
            valueLabel.setFont(theme.headerFont.deriveFont(Font.BOLD, 12f));
            valueLabel.setForeground(theme.textPrimary);
        });

        return row;
    }

    /**
     * Vector Chart component that draws a custom Study History bezier graph.
     */
    private class MiniProgressChart extends JPanel {
        private final int[] dataPoints = {15, 30, 20, 48, 60, 50, 78};
        private final String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        public MiniProgressChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(350, 110));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);

            Theme theme = ThemeManager.getCurrentTheme();
            int w = getWidth();
            int h = getHeight();
            int padding = 12;
            int graphWidth = w - 2 * padding;
            int graphHeight = h - 2 * padding - 15;

            // Draw horizontal grid lines
            g2.setStroke(new BasicStroke(1.0f));
            for (int i = 0; i <= 4; i++) {
                int gridY = padding + i * (graphHeight / 4);
                g2.setColor(theme.border);
                g2.draw(new java.awt.geom.Line2D.Double(padding, gridY, w - padding, gridY));
            }

            // Compute coordinates
            int xStep = graphWidth / (dataPoints.length - 1);
            int[] px = new int[dataPoints.length];
            int[] py = new int[dataPoints.length];
            for (int i = 0; i < dataPoints.length; i++) {
                px[i] = padding + i * xStep;
                py[i] = padding + graphHeight - (dataPoints[i] * graphHeight / 100);
            }

            // Graph fill gradient under the line
            Path2D.Double fillPath = new Path2D.Double();
            fillPath.moveTo(px[0], padding + graphHeight);
            for (int i = 0; i < dataPoints.length; i++) {
                fillPath.lineTo(px[i], py[i]);
            }
            fillPath.lineTo(px[dataPoints.length - 1], padding + graphHeight);
            fillPath.closePath();

            Color fillStart = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 50);
            g2.setPaint(new GradientPaint(0, padding, fillStart, 0, padding + graphHeight, new Color(0, 0, 0, 0)));
            g2.fill(fillPath);

            // Draw graph lines (connected bezier style)
            g2.setColor(theme.accent);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < dataPoints.length - 1; i++) {
                g2.draw(new java.awt.geom.Line2D.Double(px[i], py[i], px[i+1], py[i+1]));
            }

            // Draw data nodes & days labels
            for (int i = 0; i < dataPoints.length; i++) {
                // Nodes
                g2.setColor(theme.accent);
                g2.fill(new Ellipse2D.Double(px[i] - 4, py[i] - 4, 8, 8));
                g2.setColor(theme.background);
                g2.fill(new Ellipse2D.Double(px[i] - 2, py[i] - 2, 4, 4));

                // Text
                g2.setColor(theme.textSecondary);
                g2.setFont(theme.bodyFont.deriveFont(10f));
                int labelW = g2.getFontMetrics().stringWidth(days[i]);
                g2.drawString(days[i], px[i] - labelW / 2, h - 4);
            }

            g2.dispose();
        }
    }

    private String formatTimeAgo(long timestamp) {
        long diff = System.currentTimeMillis() - timestamp;
        long diffSeconds = diff / 1000;
        if (diffSeconds < 60) return "Just now";
        long diffMinutes = diffSeconds / 60;
        if (diffMinutes < 60) return diffMinutes + "m ago";
        long diffHours = diffMinutes / 60;
        if (diffHours < 24) return diffHours + "h ago";
        long diffDays = diffHours / 24;
        return diffDays + "d ago";
    }

    public void refreshData() {
        User currentUser = service.AuthenticationService.getLoggedInUser();
        int userId = (currentUser != null) ? currentUser.getId() : 1;
        
        if (currentUser != null) {
            welcomeTitleLabel.setText("Welcome back, " + currentUser.getFullName() + "! 👋");
        } else {
            welcomeTitleLabel.setText("Welcome back, Learner! 👋");
        }

        // 1. Fetch study time sum
        int totalStudyTimeSeconds = 0;
        String studyTimeQuery = "SELECT SUM(total_study_time) FROM user_progress WHERE user_id = ?";
        try (Connection conn = database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(studyTimeQuery)) {
             ps.setInt(1, userId);
             try (ResultSet rs = ps.executeQuery()) {
                 if (rs.next()) {
                     totalStudyTimeSeconds = rs.getInt(1);
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        double studyHours = totalStudyTimeSeconds / 3600.0;
        if (studyHours >= 0.1) {
            studyTimeLabel.setText(String.format("%.1f hrs", studyHours));
        } else {
            int studyMins = totalStudyTimeSeconds / 60;
            studyTimeLabel.setText(studyMins + " mins");
        }

        // 2. Fetch completed algorithms count
        int completedCount = 0;
        String completedQuery = "SELECT COUNT(DISTINCT algorithm) FROM user_progress WHERE user_id = ? AND completed = 1";
        try (Connection conn = database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(completedQuery)) {
             ps.setInt(1, userId);
             try (ResultSet rs = ps.executeQuery()) {
                 if (rs.next()) {
                     completedCount = rs.getInt(1);
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        completedAlgosLabel.setText(completedCount + " / 45");

        // 3. Compute Progress %
        int progressPercent = (completedCount * 100) / 45;
        if (progressPercent > 100) progressPercent = 100;
        progressPercentLabel.setText(progressPercent + "%");

        // 4. Compute Daily Streak
        int streak = 0;
        String streakQuery = "SELECT DISTINCT activity_date FROM user_progress WHERE user_id = ? ORDER BY activity_date DESC";
        try (Connection conn = database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(streakQuery)) {
             ps.setInt(1, userId);
             try (ResultSet rs = ps.executeQuery()) {
                 java.util.List<LocalDate> dates = new java.util.ArrayList<>();
                 while (rs.next()) {
                     dates.add(rs.getDate("activity_date").toLocalDate());
                 }
                 if (!dates.isEmpty()) {
                     LocalDate today = LocalDate.now();
                     LocalDate yesterday = today.minusDays(1);
                     LocalDate first = dates.get(0);
                     if (first.equals(today) || first.equals(yesterday)) {
                         streak = 1;
                         LocalDate current = first;
                         for (int i = 1; i < dates.size(); i++) {
                             LocalDate prev = dates.get(i);
                             if (prev.equals(current.minusDays(1))) {
                                 streak++;
                                 current = prev;
                             } else if (prev.equals(current)) {
                                 // same day, ignore
                             } else {
                                 break;
                             }
                         }
                     }
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        streakLabel.setText(streak + " Days");

        // 5. Rebuild continue learning panel
        continueGridPanel.removeAll();
        // Query in-progress / recent items
        String continueQuery = "SELECT category, algorithm, MAX(total_study_time) as study_time, MAX(completed) as comp "
                + "FROM user_progress WHERE user_id = ? "
                + "GROUP BY category, algorithm ORDER BY MAX(id) DESC LIMIT 3";
        boolean hasContinueItems = false;
        try (Connection conn = database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(continueQuery)) {
             ps.setInt(1, userId);
             try (ResultSet rs = ps.executeQuery()) {
                 while (rs.next()) {
                     String category = rs.getString("category");
                     String algorithm = rs.getString("algorithm");
                     int isComp = rs.getInt("comp");
                     int percentage = isComp == 1 ? 100 : 50;
                     String progressText = isComp == 1 ? "Completed" : "In Progress";
                     continueGridPanel.add(createContinueCard(algorithm, category, percentage, progressText));
                     hasContinueItems = true;
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        if (!hasContinueItems) {
             // Fallback default modules
             continueGridPanel.add(createContinueCard("Bubble Sort", "Sorting", 0, "Not Started"));
             continueGridPanel.add(createContinueCard("Linear Search", "Searching", 0, "Not Started"));
             continueGridPanel.add(createContinueCard("Stack Operations", "Stack", 0, "Not Started"));
        }
        continueGridPanel.revalidate();
        continueGridPanel.repaint();

        // 6. Rebuild Recent Activity panel
        timelineContainerPanel.removeAll();
        String recentQuery = "SELECT category, algorithm, completed, created_at FROM user_progress "
                + "WHERE user_id = ? ORDER BY id DESC LIMIT 4";
        boolean hasRecent = false;
        try (Connection conn = database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(recentQuery)) {
             ps.setInt(1, userId);
             try (ResultSet rs = ps.executeQuery()) {
                 while (rs.next()) {
                     String category = rs.getString("category");
                     String algorithm = rs.getString("algorithm");
                     int isComp = rs.getInt("completed");
                     Timestamp time = rs.getTimestamp("created_at");
                     
                     String detail = isComp == 1 ? "Completed algorithm session successfully" : "Studied algorithms/visualizations";
                     String timeAgo = formatTimeAgo(time.getTime());
                     Color markerColor = isComp == 1 ? new Color(16, 185, 129) : new Color(99, 102, 241);
                     
                     timelineContainerPanel.add(createTimelineRow(algorithm + " (" + category + ")", detail, timeAgo, markerColor));
                     hasRecent = true;
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        if (!hasRecent) {
             timelineContainerPanel.add(new JLabel("No recent activity yet. Click visualizers on sidebar to begin learning!"));
        }
        timelineContainerPanel.revalidate();
        timelineContainerPanel.repaint();

        // 7. Load and Refresh Quiz Performance Statistics
        dao.QuizResultDAO quizDAO = new dao.QuizResultDAO();
        int totalQuizzes = quizDAO.getTotalQuizzesAttempted(userId);
        double highest = quizDAO.getHighestScore(userId);
        double avg = quizDAO.getAverageScore(userId);
        int progress = quizDAO.getQuizProgress(userId);
        entity.QuizResult lastQuiz = quizDAO.getLastQuiz(userId);

        if (valTotalQuizzes != null) valTotalQuizzes.setText(String.valueOf(totalQuizzes));
        if (valHighestScore != null) valHighestScore.setText(String.format("%.1f%%", highest));
        if (valAvgScore != null) valAvgScore.setText(String.format("%.1f%%", avg));
        if (valQuizProgress != null) valQuizProgress.setText(progress + " / 9 Topics");
        if (valLastQuiz != null) {
            if (lastQuiz != null) {
                valLastQuiz.setText(lastQuiz.getTopic() + " (" + lastQuiz.getDifficulty() + "): " + String.format("%.0f%%", lastQuiz.getPercentage()));
            } else {
                valLastQuiz.setText("None");
            }
        }
    }
}
