package com.millionaire.model;

import java.time.LocalDateTime;

/**
 * Player model class
 * Demonstrates: Encapsulation, data modeling
 */
public class Player {
    private int id;
    private String name;
    private int score;
    private LocalDateTime datePlayed;
    private int questionsAnswered;

    // Default constructor
    public Player() {
    }

    // Constructor without ID (for new players)
    public Player(String name, int score, LocalDateTime datePlayed, int questionsAnswered) {
        this.name = name;
        this.score = score;
        this.datePlayed = datePlayed;
        this.questionsAnswered = questionsAnswered;
    }

    // Full constructor
    public Player(int id, String name, int score, LocalDateTime datePlayed, int questionsAnswered) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.datePlayed = datePlayed;
        this.questionsAnswered = questionsAnswered;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public LocalDateTime getDatePlayed() {
        return datePlayed;
    }

    public void setDatePlayed(LocalDateTime datePlayed) {
        this.datePlayed = datePlayed;
    }

    public int getQuestionsAnswered() {
        return questionsAnswered;
    }

    public void setQuestionsAnswered(int questionsAnswered) {
        this.questionsAnswered = questionsAnswered;
    }

    @Override
    public String toString() {
        return String.format("Player[id=%d, name=%s, score=%d, questions=%d]", 
                           id, name, score, questionsAnswered);
    }
}
