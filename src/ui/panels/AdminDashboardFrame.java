package ui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Vector;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.components.RoundedButton;
import ui.components.ModernCard;
import ui.components.VectorIcon;
import database.DatabaseManager;

/**
 * Administrative Console dashboard displaying statistics, search filters, student profile deletion,
 * student stats CSV export, and dynamic user activity history logs.
 */
public class AdminDashboardFrame extends JFrame {
    
    private JTable usersTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    
    // Stats Cards Labels
    private JLabel totalUsersValLabel;
    private JLabel activeUsersValLabel;
    private JLabel studyHoursValLabel;
    private JLabel mostStudiedValLabel;

    private JLabel activityPanelTitle;
    private JPanel activityListPanel;
    
    private RoundedButton logoutBtn;
    private RoundedButton refreshBtn;
    private RoundedButton deleteBtn;
    private RoundedButton exportBtn;
    private JTextField searchField;
    
    public AdminDashboardFrame() {
        setTitle("DSA Visualizer Pro - Admin Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Main panel containing structural sections
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        mainPanel.setOpaque(true);
        
        // --- 1. HEADER SECTION ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(ThemeManager.getCurrentTheme().titleFont.deriveFont(28f));
        
        JLabel subTitleLabel = new JLabel("Administrative Control Console & Database Operations");
        subTitleLabel.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(13f));
        
        JPanel headerTextPanel = new JPanel();
        headerTextPanel.setLayout(new BoxLayout(headerTextPanel, BoxLayout.Y_AXIS));
        headerTextPanel.setOpaque(false);
        headerTextPanel.add(titleLabel);
        headerTextPanel.add(Box.createVerticalStrut(4));
        headerTextPanel.add(subTitleLabel);
        
        headerPanel.add(headerTextPanel, BorderLayout.WEST);
        
        // Top right actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);
        
        refreshBtn = new RoundedButton("Refresh Data", RoundedButton.Style.SECONDARY);
        refreshBtn.setPreferredSize(new Dimension(130, 36));
        refreshBtn.addActionListener(e -> {
            loadUsersData();
            loadStats();
            activityListPanel.removeAll();
            activityListPanel.add(new JLabel("Select a student to view activity history."));
            activityListPanel.revalidate();
            activityListPanel.repaint();
        });
        
        logoutBtn = new RoundedButton("Logout Console", RoundedButton.Style.PRIMARY);
        logoutBtn.setPreferredSize(new Dimension(140, 36));
        logoutBtn.addActionListener(e -> {
            dispose();
            auth.LoginFrame.launch();
        });
        
        actionPanel.add(refreshBtn);
        actionPanel.add(logoutBtn);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Wrap header and stats together
        JPanel topWrapperPanel = new JPanel();
        topWrapperPanel.setLayout(new BoxLayout(topWrapperPanel, BoxLayout.Y_AXIS));
        topWrapperPanel.setOpaque(false);
        topWrapperPanel.add(headerPanel);
        topWrapperPanel.add(Box.createVerticalStrut(20));
        
        // --- 2. STATS GRID SECTION ---
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 95));
        
        statsGrid.add(createStatsCard("Total Students", "0", VectorIcon.Type.INFO, 1));
        statsGrid.add(createStatsCard("Active Students", "0", VectorIcon.Type.PLAY, 2));
        statsGrid.add(createStatsCard("Total Study Hours", "0.0 hrs", VectorIcon.Type.SPEED, 3));
        statsGrid.add(createStatsCard("Most Studied Algo", "None", VectorIcon.Type.TREE, 4));
        
        topWrapperPanel.add(statsGrid);
        mainPanel.add(topWrapperPanel, BorderLayout.NORTH);
        
        // --- 3. SPLIT PANEL (Left: Table/Filters, Right: User Activity Detail) ---
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplit.setOpaque(false);
        centerSplit.setBorder(null);
        centerSplit.setDividerSize(10);
        centerSplit.setResizeWeight(0.65); // 65% for student table, 35% for activity log
        
        // Left Panel Card
        ModernCard tableCard = new ModernCard(Theme.RADIUS_LG, 5, true);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Toolbar for searching, deleting, exporting
        JPanel tableToolbar = new JPanel(new BorderLayout(10, 0));
        tableToolbar.setOpaque(false);
        tableToolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Search: ");
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(180, 32));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String q = searchField.getText().trim();
                if (q.isEmpty()) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
                }
            }
        });
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        tableToolbar.add(searchPanel, BorderLayout.WEST);
        
        JPanel listActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        listActionsPanel.setOpaque(false);
        
        exportBtn = new RoundedButton("Export CSV", RoundedButton.Style.SECONDARY);
        exportBtn.setPreferredSize(new Dimension(120, 32));
        exportBtn.addActionListener(e -> exportStatsCSV());
        
        deleteBtn = new RoundedButton("Delete Student", RoundedButton.Style.SECONDARY);
        deleteBtn.setPreferredSize(new Dimension(130, 32));
        deleteBtn.addActionListener(e -> deleteSelectedStudent());
        
        listActionsPanel.add(exportBtn);
        listActionsPanel.add(deleteBtn);
        tableToolbar.add(listActionsPanel, BorderLayout.EAST);
        
        tableCard.add(tableToolbar, BorderLayout.NORTH);
        
        // JTable initialization
        usersTable = new JTable();
        usersTable.setRowHeight(35);
        usersTable.setShowGrid(false);
        usersTable.setFillsViewportHeight(true);
        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudentActivity();
            }
        });
        
        JScrollPane tableScroll = new JScrollPane(usersTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        centerSplit.setLeftComponent(tableCard);
        
        // Right Panel Card (Activity Timeline Log)
        ModernCard detailsCard = new ModernCard(Theme.RADIUS_LG, 5, true);
        detailsCard.setLayout(new BorderLayout());
        detailsCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        detailsCard.setPreferredSize(new Dimension(340, 0));
        
        activityPanelTitle = new JLabel("Student Activity History");
        activityPanelTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        detailsCard.add(activityPanelTitle, BorderLayout.NORTH);
        
        activityListPanel = new JPanel();
        activityListPanel.setLayout(new BoxLayout(activityListPanel, BoxLayout.Y_AXIS));
        activityListPanel.setOpaque(false);
        
        JScrollPane detailsScroll = new JScrollPane(activityListPanel);
        detailsScroll.setBorder(BorderFactory.createEmptyBorder());
        detailsScroll.setOpaque(false);
        detailsScroll.getViewport().setOpaque(false);
        detailsCard.add(detailsScroll, BorderLayout.CENTER);
        centerSplit.setRightComponent(detailsCard);
        
        mainPanel.add(centerSplit, BorderLayout.CENTER);
        add(mainPanel);
        
        // Dynamic theme synchronization
        ThemeManager.addThemeChangeListener(theme -> {
            mainPanel.setBackground(theme.background);
            titleLabel.setForeground(theme.textPrimary);
            subTitleLabel.setForeground(theme.textSecondary);
            searchLabel.setFont(theme.bodyFont);
            searchLabel.setForeground(theme.textPrimary);
            searchField.setFont(theme.bodyFont);
            
            usersTable.setBackground(theme.surface);
            usersTable.setForeground(theme.textPrimary);
            usersTable.setSelectionBackground(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 40));
            usersTable.setSelectionForeground(theme.accent);
            usersTable.setFont(theme.bodyFont.deriveFont(13f));
            
            JTableHeader tableHeader = usersTable.getTableHeader();
            tableHeader.setBackground(theme.background);
            tableHeader.setForeground(theme.textSecondary);
            tableHeader.setFont(theme.headerFont.deriveFont(Font.BOLD, 12f));
            
            activityPanelTitle.setFont(theme.headerFont.deriveFont(Font.BOLD, 15f));
            activityPanelTitle.setForeground(theme.textPrimary);
            
            repaint();
        });
        
        // Initial data load
        loadUsersData();
        loadStats();
    }
    
    private JPanel createStatsCard(String title, String val, VectorIcon.Type type, int cardId) {
        ModernCard card = new ModernCard(Theme.RADIUS_MD, 4, true);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel icon = new JLabel(new VectorIcon(type, 24));
        card.add(icon, BorderLayout.WEST);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        JLabel valLabel = new JLabel(val);
        
        if (cardId == 1) totalUsersValLabel = valLabel;
        else if (cardId == 2) activeUsersValLabel = valLabel;
        else if (cardId == 3) studyHoursValLabel = valLabel;
        else if (cardId == 4) mostStudiedValLabel = valLabel;
        
        textPanel.add(valLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(titleLabel);
        card.add(textPanel, BorderLayout.CENTER);
        
        ThemeManager.addThemeChangeListener(theme -> {
            titleLabel.setFont(theme.bodyFont.deriveFont(11f));
            titleLabel.setForeground(theme.textSecondary);
            valLabel.setFont(theme.headerFont.deriveFont(Font.BOLD, 18f));
            valLabel.setForeground(theme.textPrimary);
            icon.setForeground(theme.accent);
        });
        
        return card;
    }
    
    private void loadUsersData() {
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableModel.addColumn("ID");
        tableModel.addColumn("Full Name");
        tableModel.addColumn("Email");
        tableModel.addColumn("Mobile");
        tableModel.addColumn("College");
        tableModel.addColumn("Registered On");
        
        int count = 0;
        String query = "SELECT id, full_name, email, mobile, college, created_at FROM users ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
             
             while (rs.next()) {
                 Vector<Object> row = new Vector<>();
                 row.add(rs.getInt("id"));
                 row.add(rs.getString("full_name"));
                 row.add(rs.getString("email"));
                 row.add(rs.getString("mobile"));
                 row.add(rs.getString("college"));
                 row.add(rs.getTimestamp("created_at"));
                 tableModel.addRow(row);
                 count++;
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        usersTable.setModel(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        usersTable.setRowSorter(rowSorter);
    }
    
    private void loadStats() {
        int totalUsers = 0;
        int activeUsers = 0;
        int studyTimeSeconds = 0;
        String mostStudiedAlgo = "None";
        
        // 1. Total users
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
             if (rs.next()) {
                 totalUsers = rs.getInt(1);
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        // 2. Active users
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(DISTINCT user_id) FROM user_progress");
             ResultSet rs = ps.executeQuery()) {
             if (rs.next()) {
                 activeUsers = rs.getInt(1);
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        // 3. Total study time
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT SUM(total_study_time) FROM user_progress");
             ResultSet rs = ps.executeQuery()) {
             if (rs.next()) {
                 studyTimeSeconds = rs.getInt(1);
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        // 4. Most studied algorithm
        String queryAlgo = "SELECT algorithm, SUM(total_study_time) as time FROM user_progress GROUP BY algorithm ORDER BY time DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(queryAlgo);
             ResultSet rs = ps.executeQuery()) {
             if (rs.next()) {
                 mostStudiedAlgo = rs.getString("algorithm");
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        totalUsersValLabel.setText(String.valueOf(totalUsers));
        activeUsersValLabel.setText(String.valueOf(activeUsers));
        studyHoursValLabel.setText(String.format("%.1f hrs", studyTimeSeconds / 3600.0));
        mostStudiedValLabel.setText(mostStudiedAlgo);
    }
    
    private void loadSelectedStudentActivity() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        int modelRow = usersTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) usersTable.getModel().getValueAt(modelRow, 0);
        String studentName = (String) usersTable.getModel().getValueAt(modelRow, 1);
        
        activityPanelTitle.setText(studentName + "'s Activity History");
        activityListPanel.removeAll();
        
        String query = "SELECT category, algorithm, completed, total_study_time, created_at FROM user_progress WHERE user_id = ? ORDER BY id DESC LIMIT 20";
        boolean hasActivity = false;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
             ps.setInt(1, studentId);
             try (ResultSet rs = ps.executeQuery()) {
                 while (rs.next()) {
                     String category = rs.getString("category");
                     String algorithm = rs.getString("algorithm");
                     int comp = rs.getInt("completed");
                     int studySec = rs.getInt("total_study_time");
                     Timestamp time = rs.getTimestamp("created_at");
                     
                     JPanel row = new JPanel(new BorderLayout(5, 5));
                     row.setOpaque(false);
                     row.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
                     
                     JLabel dotLabel = new JLabel(comp == 1 ? "✔" : "●");
                     dotLabel.setForeground(comp == 1 ? new Color(16, 185, 129) : new Color(99, 102, 241));
                     dotLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                     row.add(dotLabel, BorderLayout.WEST);
                     
                     String detailStr = "Studied " + algorithm + " (" + category + ")";
                     if (studySec > 0) {
                         detailStr += " for " + studySec + "s";
                     }
                     if (comp == 1) {
                         detailStr += " (Completed)";
                     }
                     JLabel details = new JLabel("<html><body style='width: 180px;'>" + detailStr + "</body></html>");
                     details.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(11f));
                     details.setForeground(ThemeManager.getCurrentTheme().textPrimary);
                     row.add(details, BorderLayout.CENTER);
                     
                     JLabel timeLbl = new JLabel(new java.text.SimpleDateFormat("MM-dd HH:mm").format(time));
                     timeLbl.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(9f));
                     timeLbl.setForeground(ThemeManager.getCurrentTheme().textSecondary);
                     row.add(timeLbl, BorderLayout.EAST);
                     
                     activityListPanel.add(row);
                     hasActivity = true;
                 }
             }
        } catch (SQLException e) {
             e.printStackTrace();
        }
        
        if (!hasActivity) {
            JLabel emptyLabel = new JLabel("No study logs recorded for this student.");
            emptyLabel.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(11f));
            emptyLabel.setForeground(ThemeManager.getCurrentTheme().textSecondary);
            activityListPanel.add(emptyLabel);
        }
        
        activityListPanel.revalidate();
        activityListPanel.repaint();
    }
    
    private void deleteSelectedStudent() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student from the list first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = usersTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) usersTable.getModel().getValueAt(modelRow, 0);
        String studentName = (String) usersTable.getModel().getValueAt(modelRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete student " + studentName + "?\nThis will permanently erase their profile and all progress history.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseManager.getConnection()) {
                // Delete user progress first due to relational mappings
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM user_progress WHERE user_id = ?")) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }
                // Delete user profile
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
                    ps.setInt(1, studentId);
                    ps.executeUpdate();
                }
                
                JOptionPane.showMessageDialog(this, "Student profile deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsersData();
                loadStats();
                activityListPanel.removeAll();
                activityListPanel.add(new JLabel("Select a student to view activity history."));
                activityListPanel.revalidate();
                activityListPanel.repaint();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportStatsCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Student Stats CSV");
        fileChooser.setSelectedFile(new File("student_stats_report.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            String query = "SELECT u.id, u.full_name, u.email, u.mobile, u.college, "
                         + "COALESCE(SUM(p.total_study_time), 0) as total_time, "
                         + "COUNT(DISTINCT CASE WHEN p.completed = 1 THEN p.algorithm END) as completed_algos "
                         + "FROM users u "
                         + "LEFT JOIN user_progress p ON u.id = p.user_id "
                         + "GROUP BY u.id ORDER BY u.id DESC";
                         
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(query);
                 ResultSet rs = ps.executeQuery();
                 PrintWriter writer = new PrintWriter(file)) {
                 
                 writer.println("ID,Full Name,Email,Mobile,College,Total Study Time (seconds),Completed Algorithms");
                 
                 while (rs.next()) {
                     writer.println(
                         rs.getInt("id") + "," +
                         "\"" + rs.getString("full_name").replace("\"", "\"\"") + "\"," +
                         "\"" + rs.getString("email").replace("\"", "\"\"") + "\"," +
                         "\"" + rs.getString("mobile").replace("\"", "\"\"") + "\"," +
                         "\"" + rs.getString("college").replace("\"", "\"\"") + "\"," +
                         rs.getInt("total_time") + "," +
                         rs.getInt("completed_algos")
                     );
                 }
                 
                 JOptionPane.showMessageDialog(this, "Student stats report exported successfully to:\n" + file.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                 ex.printStackTrace();
                 JOptionPane.showMessageDialog(this, "Failed to export CSV: " + ex.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
