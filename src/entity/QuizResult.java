package entity;

import java.sql.Timestamp;

/**
 * Entity class representing a Quiz Result database record.
 */
public class QuizResult {

    private int id;
    private int userId;
    private String topic;
    private String difficulty;
    private int score;
    private int totalQuestions;
    private double percentage;
    private int timeTaken; // in seconds
    private Timestamp attemptedAt;

    /**
     * Default constructor.
     */
    public QuizResult() {}

    /**
     * Constructor for creating new quiz result attempts (no ID or Timestamp).
     */
    public QuizResult(int userId, String topic, String difficulty, int score, int totalQuestions, double percentage, int timeTaken) {
        this.userId = userId;
        this.topic = topic;
        this.difficulty = difficulty;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentage = percentage;
        this.timeTaken = timeTaken;
    }

    /**
     * Full parameterized constructor.
     */
    public QuizResult(int id, int userId, String topic, String difficulty, int score, int totalQuestions, double percentage, int timeTaken, Timestamp attemptedAt) {
        this.id = id;
        this.userId = userId;
        this.topic = topic;
        this.difficulty = difficulty;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentage = percentage;
        this.timeTaken = timeTaken;
        this.attemptedAt = attemptedAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public int getTimeTaken() {
        return timeTaken;
    }

    public void setTimeTaken(int timeTaken) {
        this.timeTaken = timeTaken;
    }

    public Timestamp getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(Timestamp attemptedAt) {
        this.attemptedAt = attemptedAt;
    }

    @Override
    public String toString() {
        return "QuizResult{" +
                "id=" + id +
                ", userId=" + userId +
                ", topic='" + topic + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", score=" + score +
                ", totalQuestions=" + totalQuestions +
                ", percentage=" + percentage +
                ", timeTaken=" + timeTaken +
                ", attemptedAt=" + attemptedAt +
                '}';
    }
}
