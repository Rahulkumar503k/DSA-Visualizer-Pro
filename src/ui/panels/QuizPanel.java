package ui.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

import ui.theme.Theme;
import ui.theme.ThemeManager;
import ui.theme.RenderUtils;
import ui.components.ModernCard;
import ui.components.RoundedButton;
import ui.components.VectorIcon;
import entity.QuizResult;
import dao.QuizResultDAO;
import model.Question;
import model.QuizQuestionBank;
import service.AuthenticationService;

/**
 * Premium reusable Quiz Panel with integrated selection, active test, and scorecard screens.
 */
public class QuizPanel extends JPanel {

    private final Consumer<String> navigationCallback;
    private final QuizResultDAO quizResultDAO;
    private final CardLayout cardLayout;

    // Quiz State Variables
    private String currentTopic = "Arrays";
    private String currentDifficulty = "Easy";
    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int[] userAnswers; // Stores selected index (0-3), -1 for skipped
    private int elapsedTimeSeconds = 0;
    private Timer quizTimer;

    // UI Panels (cards)
    private JPanel setupCard;
    private JPanel quizCard;
    private JPanel resultCard;

    // --- SETUP CARD COMPONENTS ---
    private JPanel categoriesGrid;
    private final List<CategoryCardButton> categoryButtons = new ArrayList<>();
    private RoundedButton btnEasy, btnMedium, btnHard;
    private RoundedButton btnStartQuiz;

    // --- QUIZ CARD COMPONENTS ---
    private JLabel lblQuizHeader;
    private JLabel lblProgress;
    private JLabel lblTimer;
    private JLabel lblQuestionText;
    private JPanel optionsContainer;
    private final List<OptionButton> optionButtons = new ArrayList<>();
    private RoundedButton btnPrev, btnSkip, btnNext;

    // --- RESULT CARD COMPONENTS ---
    private JLabel lblResultTitle;
    private JLabel lblScoreCircle;
    private JLabel lblPercentage;
    private JLabel lblCorrectCount;
    private JLabel lblWrongCount;
    private JLabel lblTimeTaken;
    private JLabel lblResultDifficulty;
    private JLabel lblResultTopic;
    private JLabel lblPassFailBadge;
    private JLabel lblMessage;

    public QuizPanel(Consumer<String> navigationCallback) {
        this.navigationCallback = navigationCallback;
        this.quizResultDAO = new QuizResultDAO();

        cardLayout = new CardLayout();
        setLayout(cardLayout);
        setOpaque(false);

        // Build screens
        buildSetupCard();
        buildQuizCard();
        buildResultCard();

        add(setupCard, "SETUP");
        add(quizCard, "QUIZ");
        add(resultCard, "RESULT");

        cardLayout.show(this, "SETUP");

        // Theme management hook
        ThemeManager.addThemeChangeListener(this::applyTheme);
    }

    private void applyTheme(Theme theme) {
        setBackground(theme.background);
        repaint();
    }

    // ==========================================
    // 1. SETUP CARD (Category & Difficulty Selection)
    // ==========================================
    private void buildSetupCard() {
        setupCard = new JPanel(new BorderLayout(24, 24));
        setupCard.setOpaque(false);
        setupCard.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // Welcome / Description Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("DSA Knowledge Challenge");
        titleLabel.setFont(ThemeManager.getCurrentTheme().titleFont.deriveFont(Font.BOLD, 26f));
        titleLabel.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        JLabel subLabel = new JLabel("Test your data structure and algorithm mastery. Choose a category and difficulty level to begin.");
        subLabel.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(13f));
        subLabel.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subLabel);
        setupCard.add(headerPanel, BorderLayout.NORTH);

        // Center Panel (split between Grid of Categories and Right Panel for Difficulty & Launch)
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 24, 0));
        centerPanel.setOpaque(false);

        // Left side: Categories
        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setOpaque(false);
        JLabel sectionTitle = new JLabel("1. Select DSA Category");
        sectionTitle.setFont(ThemeManager.getCurrentTheme().headerFont.deriveFont(15f));
        sectionTitle.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        leftPanel.add(sectionTitle, BorderLayout.NORTH);

        categoriesGrid = new JPanel(new GridLayout(3, 3, 12, 12));
        categoriesGrid.setOpaque(false);

        String[] topics = {"Arrays", "Sorting", "Searching", "Stack", "Queue", "Linked List", "Tree", "Graph", "Recursion"};
        VectorIcon.Type[] icons = {
            VectorIcon.Type.ARRAY, VectorIcon.Type.SORT, VectorIcon.Type.SEARCH,
            VectorIcon.Type.STACK, VectorIcon.Type.QUEUE, VectorIcon.Type.LINKED_LIST,
            VectorIcon.Type.TREE, VectorIcon.Type.GRAPH, VectorIcon.Type.RECURSION
        };

        for (int i = 0; i < topics.length; i++) {
            CategoryCardButton btn = new CategoryCardButton(topics[i], icons[i]);
            categoriesGrid.add(btn);
            categoryButtons.add(btn);
        }
        leftPanel.add(categoriesGrid, BorderLayout.CENTER);
        centerPanel.add(leftPanel);

        // Right side: Difficulty & Start Action
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Difficulty selection card
        ModernCard difficultyCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        difficultyCard.setLayout(new BoxLayout(difficultyCard, BoxLayout.Y_AXIS));
        difficultyCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel diffTitle = new JLabel("2. Select Difficulty Level");
        diffTitle.setFont(ThemeManager.getCurrentTheme().headerFont.deriveFont(15f));
        diffTitle.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        diffTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        difficultyCard.add(diffTitle);
        difficultyCard.add(Box.createVerticalStrut(16));

        JPanel diffRow = new JPanel(new GridLayout(1, 3, 10, 0));
        diffRow.setOpaque(false);

        btnEasy = new RoundedButton("Easy", RoundedButton.Style.SECONDARY);
        btnMedium = new RoundedButton("Medium", RoundedButton.Style.SECONDARY);
        btnHard = new RoundedButton("Hard", RoundedButton.Style.SECONDARY);

        btnEasy.addActionListener(e -> selectDifficulty("Easy"));
        btnMedium.addActionListener(e -> selectDifficulty("Medium"));
        btnHard.addActionListener(e -> selectDifficulty("Hard"));

        diffRow.add(btnEasy);
        diffRow.add(btnMedium);
        diffRow.add(btnHard);
        difficultyCard.add(diffRow);

        gbc.gridy = 0;
        gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(difficultyCard, gbc);

        // Start button card
        ModernCard startCard = new ModernCard(Theme.RADIUS_LG, 4, true);
        startCard.setLayout(new BorderLayout());
        startCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        btnStartQuiz = new RoundedButton("Start Quiz Challenger", RoundedButton.Style.PRIMARY);
        btnStartQuiz.setCornerRadius(Theme.RADIUS_MD);
        btnStartQuiz.setFont(ThemeManager.getCurrentTheme().subtitleFont.deriveFont(Font.BOLD, 15f));
        btnStartQuiz.addActionListener(e -> startQuiz());
        startCard.add(btnStartQuiz, BorderLayout.CENTER);

        gbc.gridy = 1;
        gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(startCard, gbc);

        centerPanel.add(rightPanel);
        setupCard.add(centerPanel, BorderLayout.CENTER);

        // Auto select first category & difficulty
        selectCategory("Arrays");
        selectDifficulty("Easy");
    }

    private void selectCategory(String topic) {
        this.currentTopic = topic;
        for (CategoryCardButton btn : categoryButtons) {
            btn.setSelected(btn.getTopicName().equalsIgnoreCase(topic));
        }
    }

    private void selectDifficulty(String difficulty) {
        this.currentDifficulty = difficulty;
        Theme t = ThemeManager.getCurrentTheme();

        btnEasy.setSelected("Easy".equalsIgnoreCase(difficulty));
        btnMedium.setSelected("Medium".equalsIgnoreCase(difficulty));
        btnHard.setSelected("Hard".equalsIgnoreCase(difficulty));

        // Outline toggle rendering helper
        btnEasy.setStyle(btnEasy.isSelected() ? RoundedButton.Style.PRIMARY : RoundedButton.Style.SECONDARY);
        btnMedium.setStyle(btnMedium.isSelected() ? RoundedButton.Style.PRIMARY : RoundedButton.Style.SECONDARY);
        btnHard.setStyle(btnHard.isSelected() ? RoundedButton.Style.PRIMARY : RoundedButton.Style.SECONDARY);

        btnEasy.repaint();
        btnMedium.repaint();
        btnHard.repaint();
    }

    public void setCategory(String topic) {
        selectCategory(topic);
        cardLayout.show(this, "SETUP");
    }

    public void resetToSetup() {
        cardLayout.show(this, "SETUP");
    }

    // ==========================================
    // 2. ACTIVE QUIZ CARD
    // ==========================================
    private void buildQuizCard() {
        quizCard = new JPanel(new BorderLayout(16, 16));
        quizCard.setOpaque(false);
        quizCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Status Header Panel
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        RoundedButton btnQuit = new RoundedButton("Quit", RoundedButton.Style.SECONDARY);
        btnQuit.setCornerRadius(Theme.RADIUS_SM);
        btnQuit.addActionListener(e -> confirmQuit());
        topBar.add(btnQuit, BorderLayout.WEST);

        JPanel centerInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 4));
        centerInfo.setOpaque(false);

        lblQuizHeader = new JLabel("Category: Arrays (Easy)");
        lblQuizHeader.setFont(ThemeManager.getCurrentTheme().headerFont.deriveFont(Font.BOLD, 15f));
        lblQuizHeader.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        
        lblProgress = new JLabel("Question 1 of 5");
        lblProgress.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(13f));
        lblProgress.setForeground(ThemeManager.getCurrentTheme().textSecondary);

        lblTimer = new JLabel("Time: 00:00");
        lblTimer.setFont(ThemeManager.getCurrentTheme().headerFont.deriveFont(Font.BOLD, 13f));
        lblTimer.setForeground(ThemeManager.getCurrentTheme().accent);

        centerInfo.add(lblQuizHeader);
        centerInfo.add(lblProgress);
        centerInfo.add(lblTimer);
        topBar.add(centerInfo, BorderLayout.CENTER);

        quizCard.add(topBar, BorderLayout.NORTH);

        // Center Content Area: Question + Options inside a large ModernCard
        ModernCard questionContainer = new ModernCard(Theme.RADIUS_LG, 6, true);
        questionContainer.setLayout(new BorderLayout(16, 20));
        questionContainer.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblQuestionText = new JLabel("<html>This is where the quiz question will be shown.</html>");
        lblQuestionText.setFont(ThemeManager.getCurrentTheme().subtitleFont.deriveFont(Font.BOLD, 16f));
        lblQuestionText.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        questionContainer.add(lblQuestionText, BorderLayout.NORTH);

        // Vertical Option grid
        optionsContainer = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsContainer.setOpaque(false);

        for (int i = 0; i < 4; i++) {
            OptionButton opt = new OptionButton(i, "Option");
            optionsContainer.add(opt);
            optionButtons.add(opt);
        }
        questionContainer.add(optionsContainer, BorderLayout.CENTER);
        quizCard.add(questionContainer, BorderLayout.CENTER);

        // Bottom Controls
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        btnPrev = new RoundedButton("Previous", RoundedButton.Style.SECONDARY);
        btnPrev.setCornerRadius(Theme.RADIUS_MD);
        btnPrev.addActionListener(e -> prevQuestion());

        btnSkip = new RoundedButton("Skip Question", RoundedButton.Style.SECONDARY);
        btnSkip.setCornerRadius(Theme.RADIUS_MD);
        btnSkip.addActionListener(e -> skipQuestion());

        btnNext = new RoundedButton("Next Question", RoundedButton.Style.PRIMARY);
        btnNext.setCornerRadius(Theme.RADIUS_MD);
        btnNext.addActionListener(e -> nextQuestion());

        bottomBar.add(btnPrev, BorderLayout.WEST);
        bottomBar.add(btnSkip, BorderLayout.CENTER);
        bottomBar.add(btnNext, BorderLayout.EAST);

        quizCard.add(bottomBar, BorderLayout.SOUTH);
    }

    private void startQuiz() {
        // Load questions
        questions = QuizQuestionBank.getQuestions(currentTopic, currentDifficulty);
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found for the selected category and difficulty level.", "Quiz Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentQuestionIndex = 0;
        userAnswers = new int[questions.size()];
        for (int i = 0; i < userAnswers.length; i++) {
            userAnswers[i] = -1; // -1 represents unanswered/skipped
        }

        elapsedTimeSeconds = 0;
        lblTimer.setText("Time: 00:00");

        // Start timer
        if (quizTimer != null) {
            quizTimer.stop();
        }
        quizTimer = new Timer(1000, e -> {
            elapsedTimeSeconds++;
            int mins = elapsedTimeSeconds / 60;
            int secs = elapsedTimeSeconds % 60;
            lblTimer.setText(String.format("Time: %02d:%02d", mins, secs));
        });
        quizTimer.start();

        lblQuizHeader.setText("Category: " + currentTopic + " (" + currentDifficulty + ")");
        showQuestion(0);

        cardLayout.show(this, "QUIZ");
    }

    private void showQuestion(int index) {
        currentQuestionIndex = index;
        Question q = questions.get(index);

        lblProgress.setText("Question " + (index + 1) + " of " + questions.size());
        lblQuestionText.setText("<html><body style='width: 450px;'>" + q.getText() + "</body></html>");

        String[] opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons.get(i).setText(opts[i]);
            optionButtons.get(i).setSelected(userAnswers[index] == i);
        }

        btnPrev.setEnabled(index > 0);
        if (index == questions.size() - 1) {
            btnNext.setText("Submit Quiz");
            btnNext.setStyle(RoundedButton.Style.PRIMARY);
        } else {
            btnNext.setText("Next Question");
            btnNext.setStyle(RoundedButton.Style.PRIMARY);
        }
        btnNext.repaint();
    }

    private void selectOption(int optionIndex) {
        userAnswers[currentQuestionIndex] = optionIndex;
        for (int i = 0; i < 4; i++) {
            optionButtons.get(i).setSelected(optionIndex == i);
        }
    }

    private void prevQuestion() {
        if (currentQuestionIndex > 0) {
            showQuestion(currentQuestionIndex - 1);
        }
    }

    private void skipQuestion() {
        userAnswers[currentQuestionIndex] = -1; // reset selection
        if (currentQuestionIndex < questions.size() - 1) {
            showQuestion(currentQuestionIndex + 1);
        } else {
            submitQuiz();
        }
    }

    private void nextQuestion() {
        if (currentQuestionIndex < questions.size() - 1) {
            showQuestion(currentQuestionIndex + 1);
        } else {
            submitQuiz();
        }
    }

    private void confirmQuit() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit the current quiz? Progress will be lost.", "Quit Quiz", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (quizTimer != null) {
                quizTimer.stop();
            }
            cardLayout.show(this, "SETUP");
        }
    }

    private void submitQuiz() {
        if (quizTimer != null) {
            quizTimer.stop();
        }

        // Calculate score
        int correct = 0;
        int wrong = 0;
        int skipped = 0;

        for (int i = 0; i < questions.size(); i++) {
            int selected = userAnswers[i];
            if (selected == -1) {
                skipped++;
            } else if (selected == questions.get(i).getCorrectOptionIndex()) {
                correct++;
            } else {
                wrong++;
            }
        }

        double percentage = ((double) correct / questions.size()) * 100.0;
        boolean passed = percentage >= 50.0;

        // Save result to DB
        entity.User loggedIn = AuthenticationService.getLoggedInUser();
        int userId = loggedIn != null ? loggedIn.getId() : 1; // Fallback to 1 if testing

        QuizResult result = new QuizResult(userId, currentTopic, currentDifficulty, correct, questions.size(), percentage, elapsedTimeSeconds);
        quizResultDAO.save(result);

        // Update Scorecard View
        lblResultTopic.setText("Topic: " + currentTopic);
        lblResultDifficulty.setText("Difficulty: " + currentDifficulty);
        lblScoreCircle.setText(correct + " / " + questions.size());
        lblPercentage.setText(String.format("%.1f%%", percentage));
        lblCorrectCount.setText(String.valueOf(correct));
        lblWrongCount.setText(String.valueOf(wrong + skipped)); // Combine wrong and skipped for wrong counts
        
        int mins = elapsedTimeSeconds / 60;
        int secs = elapsedTimeSeconds % 60;
        lblTimeTaken.setText(String.format("%02d:%02d", mins, secs));

        Theme theme = ThemeManager.getCurrentTheme();
        if (passed) {
            lblPassFailBadge.setText("PASSED");
            lblPassFailBadge.setForeground(theme.success);
            lblScoreCircle.setForeground(theme.success);
        } else {
            lblPassFailBadge.setText("FAILED");
            lblPassFailBadge.setForeground(theme.danger);
            lblScoreCircle.setForeground(theme.danger);
        }

        // Display motivational feedback message
        if (percentage >= 90.0) {
            lblMessage.setText("Exceptional! You have fully mastered this topic.");
        } else if (percentage >= 70.0) {
            lblMessage.setText("Excellent work! You've got a very strong grasp.");
        } else if (percentage >= 50.0) {
            lblMessage.setText("Good effort! Keep practicing to secure a higher mark.");
        } else {
            lblMessage.setText("Keep studying. Review the topic visualizer to understand the concepts better.");
        }

        cardLayout.show(this, "RESULT");
    }

    // ==========================================
    // 3. RESULT CARD (SCORE CARD)
    // ==========================================
    private void buildResultCard() {
        resultCard = new JPanel(new BorderLayout(20, 20));
        resultCard.setOpaque(false);
        resultCard.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // Title
        lblResultTitle = new JLabel("Quiz Performance Scorecard", JLabel.CENTER);
        lblResultTitle.setFont(ThemeManager.getCurrentTheme().titleFont.deriveFont(Font.BOLD, 22f));
        lblResultTitle.setForeground(ThemeManager.getCurrentTheme().textPrimary);
        resultCard.add(lblResultTitle, BorderLayout.NORTH);

        // Scorecard Center Card
        ModernCard scoreCard = new ModernCard(Theme.RADIUS_LG, 6, true);
        scoreCard.setLayout(new GridBagLayout());
        scoreCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Circular score panel representation
        JPanel scorePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                RenderUtils.applyAntiAliasing(g2);

                Theme t = ThemeManager.getCurrentTheme();
                int size = Math.min(getWidth(), getHeight()) - 16;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                g2.setColor(t.border);
                g2.setStroke(new BasicStroke(10.0f));
                g2.drawOval(x, y, size, size);

                g2.setColor(lblPassFailBadge.getText().equals("PASSED") ? t.success : t.danger);
                g2.setStroke(new BasicStroke(10.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Draw arc representing pass/fail
                int extent = lblPassFailBadge.getText().equals("PASSED") ? 360 : 180;
                g2.drawArc(x, y, size, size, 90, -extent);

                g2.dispose();
            }
        };
        scorePanel.setOpaque(false);
        scorePanel.setPreferredSize(new Dimension(150, 150));
        scorePanel.setLayout(new GridBagLayout());

        lblScoreCircle = new JLabel("8 / 10");
        lblScoreCircle.setFont(ThemeManager.getCurrentTheme().titleFont.deriveFont(Font.BOLD, 28f));
        scorePanel.add(lblScoreCircle);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.weightx = 0.4;
        gbc.weighty = 1.0;
        scoreCard.add(scorePanel, gbc);

        // Stats details column
        JPanel detailsPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        detailsPanel.setOpaque(false);

        JLabel lblTopicTag = new JLabel("Topic:");
        lblTopicTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblTopicTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblResultTopic = new JLabel("Arrays");
        lblResultTopic.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblResultTopic.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        JLabel lblDiffTag = new JLabel("Difficulty:");
        lblDiffTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblDiffTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblResultDifficulty = new JLabel("Easy");
        lblResultDifficulty.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblResultDifficulty.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        JLabel lblPercentageTag = new JLabel("Percentage:");
        lblPercentageTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblPercentageTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblPercentage = new JLabel("80.0%");
        lblPercentage.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblPercentage.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        JLabel lblCorrectTag = new JLabel("Correct Answers:");
        lblCorrectTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblCorrectTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblCorrectCount = new JLabel("8");
        lblCorrectCount.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblCorrectCount.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        JLabel lblWrongTag = new JLabel("Incorrect/Skipped:");
        lblWrongTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblWrongTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblWrongCount = new JLabel("2");
        lblWrongCount.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblWrongCount.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        JLabel lblTimeTag = new JLabel("Time Taken:");
        lblTimeTag.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblTimeTag.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblTimeTaken = new JLabel("00:45");
        lblTimeTaken.setFont(ThemeManager.getCurrentTheme().headerFont);
        lblTimeTaken.setForeground(ThemeManager.getCurrentTheme().textPrimary);

        detailsPanel.add(lblTopicTag);
        detailsPanel.add(lblResultTopic);
        detailsPanel.add(lblDiffTag);
        detailsPanel.add(lblResultDifficulty);
        detailsPanel.add(lblPercentageTag);
        detailsPanel.add(lblPercentage);
        detailsPanel.add(lblCorrectTag);
        detailsPanel.add(lblCorrectCount);
        detailsPanel.add(lblWrongTag);
        detailsPanel.add(lblWrongCount);
        detailsPanel.add(lblTimeTag);
        detailsPanel.add(lblTimeTaken);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.weightx = 0.6;
        gbc.weighty = 0.7;
        scoreCard.add(detailsPanel, gbc);

        // Feedback / Pass Fail badge
        JPanel feedbackPanel = new JPanel();
        feedbackPanel.setLayout(new BoxLayout(feedbackPanel, BoxLayout.Y_AXIS));
        feedbackPanel.setOpaque(false);

        lblPassFailBadge = new JLabel("PASSED");
        lblPassFailBadge.setFont(ThemeManager.getCurrentTheme().subtitleFont.deriveFont(Font.BOLD, 18f));
        lblPassFailBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblMessage = new JLabel("Exceptional work!");
        lblMessage.setFont(ThemeManager.getCurrentTheme().bodyFont.deriveFont(13f));
        lblMessage.setForeground(ThemeManager.getCurrentTheme().textSecondary);
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        feedbackPanel.add(lblPassFailBadge);
        feedbackPanel.add(Box.createVerticalStrut(4));
        feedbackPanel.add(lblMessage);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridheight = 1;
        gbc.weightx = 0.6;
        gbc.weighty = 0.3;
        scoreCard.add(feedbackPanel, gbc);

        resultCard.add(scoreCard, BorderLayout.CENTER);

        // Bottom action buttons
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        actionRow.setOpaque(false);

        RoundedButton btnRestart = new RoundedButton("Restart Quiz", RoundedButton.Style.SECONDARY);
        btnRestart.setCornerRadius(Theme.RADIUS_MD);
        btnRestart.addActionListener(e -> startQuiz());
        actionRow.add(btnRestart);

        RoundedButton btnCategories = new RoundedButton("Select New Quiz", RoundedButton.Style.SECONDARY);
        btnCategories.setCornerRadius(Theme.RADIUS_MD);
        btnCategories.addActionListener(e -> cardLayout.show(this, "SETUP"));
        actionRow.add(btnCategories);

        RoundedButton btnBackToVisualizer = new RoundedButton("Back to Visualizer", RoundedButton.Style.PRIMARY);
        btnBackToVisualizer.setCornerRadius(Theme.RADIUS_MD);
        btnBackToVisualizer.addActionListener(e -> {
            if (navigationCallback != null) {
                navigationCallback.accept(currentTopic);
            }
        });
        actionRow.add(btnBackToVisualizer);

        resultCard.add(actionRow, BorderLayout.SOUTH);
    }

    // ==========================================
    // CUSTOM CUSTOMIZABLE BUTTONS
    // ==========================================

    /**
     * Inner Category card button helper
     */
    private class CategoryCardButton extends JPanel {
        private final String topicName;
        private final VectorIcon.Type iconType;
        private boolean isSelected = false;
        private boolean isHovered = false;

        public CategoryCardButton(String topicName, VectorIcon.Type iconType) {
            this.topicName = topicName;
            this.iconType = iconType;

            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            setLayout(new BorderLayout(8, 0));

            JLabel iconLbl = new JLabel(new VectorIcon(iconType, 22));
            JLabel textLbl = new JLabel(topicName);

            add(iconLbl, BorderLayout.WEST);
            add(textLbl, BorderLayout.CENTER);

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
                    selectCategory(topicName);
                }
            });

            ThemeManager.addThemeChangeListener(t -> {
                textLbl.setFont(t.headerFont.deriveFont(Font.PLAIN, 12f));
                if (isSelected) {
                    textLbl.setForeground(Color.WHITE);
                    iconLbl.setForeground(Color.WHITE);
                } else {
                    textLbl.setForeground(t.textPrimary);
                    iconLbl.setForeground(t.accent);
                }
            });
        }

        public String getTopicName() {
            return topicName;
        }

        public void setSelected(boolean selected) {
            this.isSelected = selected;
            Theme t = ThemeManager.getCurrentTheme();
            JLabel textLbl = (JLabel) getComponent(1);
            JLabel iconLbl = (JLabel) getComponent(0);

            if (selected) {
                textLbl.setForeground(Color.WHITE);
                iconLbl.setIcon(new VectorIcon(iconType, 22, Color.WHITE));
            } else {
                textLbl.setForeground(t.textPrimary);
                iconLbl.setIcon(new VectorIcon(iconType, 22, t.accent));
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);

            Theme theme = ThemeManager.getCurrentTheme();
            int w = getWidth();
            int h = getHeight();

            Color bgColor;
            Color borderColor;

            if (isSelected) {
                bgColor = theme.accent;
                borderColor = theme.accent;
            } else if (isHovered) {
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 25);
                borderColor = theme.accent;
            } else {
                bgColor = theme.surface;
                borderColor = theme.border;
            }

            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, w, h, Theme.RADIUS_MD, Theme.RADIUS_MD);

            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, Theme.RADIUS_MD, Theme.RADIUS_MD);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Option selection button inner helper.
     */
    private class OptionButton extends JButton {
        private final int optionIndex;
        private boolean isSelected = false;
        private boolean isHovered = false;

        public OptionButton(int index, String text) {
            super(text);
            this.optionIndex = index;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(JButton.LEFT);
            setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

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
                        selectOption(optionIndex);
                    }
                }
            });

            ThemeManager.addThemeChangeListener(t -> {
                setFont(t.bodyFont.deriveFont(Font.BOLD, 13f));
                updateStyle();
            });
        }

        public void setSelected(boolean selected) {
            this.isSelected = selected;
            updateStyle();
            repaint();
        }

        private void updateStyle() {
            Theme theme = ThemeManager.getCurrentTheme();
            if (isSelected) {
                setForeground(Color.WHITE);
            } else {
                setForeground(theme.textPrimary);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RenderUtils.applyAntiAliasing(g2);
            Theme theme = ThemeManager.getCurrentTheme();

            int w = getWidth();
            int h = getHeight();

            Color bgColor;
            Color borderColor;

            if (isSelected) {
                bgColor = theme.accent;
                borderColor = theme.accent;
            } else if (isHovered) {
                bgColor = new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 20);
                borderColor = theme.accent;
            } else {
                bgColor = theme.surface;
                borderColor = theme.border;
            }

            // Fill card
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, w, h, Theme.RADIUS_MD, Theme.RADIUS_MD);

            // Draw border
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, Theme.RADIUS_MD, Theme.RADIUS_MD);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
