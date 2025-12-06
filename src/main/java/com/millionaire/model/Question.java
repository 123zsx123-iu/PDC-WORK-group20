package com.millionaire.model;

/**
 * Question model class
 * Demonstrates: Encapsulation, proper use of getters/setters
 */
public class Question {
    private int id;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char correctAnswer;
    private int difficulty;
    private String category;

    // Default constructor
    public Question() {
    }

    // Full constructor
    public Question(int id, String questionText, String optionA, String optionB, 
                   String optionC, String optionD, char correctAnswer, 
                   int difficulty, String category) {
        this.id = id;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.difficulty = difficulty;
        this.category = category;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public char getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(char correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get option by letter
     * @param option 'A', 'B', 'C', or 'D'
     * @return The option text
     */
    public String getOption(char option) {
        return switch (Character.toUpperCase(option)) {
            case 'A' -> optionA;
            case 'B' -> optionB;
            case 'C' -> optionC;
            case 'D' -> optionD;
            default -> throw new IllegalArgumentException("Invalid option: " + option);
        };
    }

    /**
     * Check if the answer is correct
     * @param answer The answer to check
     * @return true if correct, false otherwise
     */
    public boolean isCorrect(char answer) {
        return Character.toUpperCase(answer) == Character.toUpperCase(correctAnswer);
    }

    @Override
    public String toString() {
        return String.format("Question[id=%d, difficulty=%d, category=%s, text=%s]", 
                           id, difficulty, category, questionText);
    }
}
