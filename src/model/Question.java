package model;

/**
 * Model class representing a single multiple choice question.
 */
public class Question {
    
    private final String text;
    private final String[] options;
    private final int correctOptionIndex;

    /**
     * Constructs a MCQ Question.
     *
     * @param text               The text of the question.
     * @param o1                 Option 1.
     * @param o2                 Option 2.
     * @param o3                 Option 3.
     * @param o4                 Option 4.
     * @param correctOptionIndex Index of the correct option (0 to 3).
     */
    public Question(String text, String o1, String o2, String o3, String o4, int correctOptionIndex) {
        this.text = text;
        this.options = new String[]{o1, o2, o3, o4};
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getText() {
        return text;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }
}
