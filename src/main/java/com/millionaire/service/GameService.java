package com.millionaire.service;

import com.millionaire.dao.QuestionDAO;
import com.millionaire.dao.PlayerDAO;
import com.millionaire.model.Question;
import com.millionaire.model.Player;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Game Service - Core game logic
 * Demonstrates: Business logic separation, polymorphism through interfaces
 */
public class GameService {
    private final QuestionDAO questionDAO;
    private final PlayerDAO playerDAO;
    private final List<Integer> prizeStructure;
    private final List<Integer> safeHavens;
    
    private String playerName;
    private int currentQuestionNumber;
    private int currentScore;
    private List<Question> gameQuestions;
    private Question currentQuestion;
    private Set<Integer> usedQuestionIds;
    
    // Lifelines
    private boolean fiftyFiftyAvailable;
    private boolean phoneAFriendAvailable;
    private boolean askTheAudienceAvailable;
    
    public GameService() {
        this.questionDAO = new QuestionDAO();
        this.playerDAO = new PlayerDAO();
        this.usedQuestionIds = new HashSet<>();
        
        // Initialize prize structure (15 questions)
        this.prizeStructure = Arrays.asList(
            100, 200, 300, 500, 1000,
            2000, 4000, 8000, 16000, 32000,
            64000, 125000, 250000, 500000, 1000000
        );
        
        // Safe havens at question 5 and 10
        this.safeHavens = Arrays.asList(5, 10);
        
        resetLifelines();
    }
    
    /**
     * Start a new game
     * @param playerName Player's name
     */
    public void startNewGame(String playerName) {
        this.playerName = playerName;
        this.currentQuestionNumber = 0;
        this.currentScore = 0;
        this.gameQuestions = new ArrayList<>();
        this.usedQuestionIds.clear();
        resetLifelines();
        
        // Pre-select 15 questions with increasing difficulty
        selectGameQuestions();
    }
    
    /**
     * Select questions for the game with progressive difficulty
     */
    private void selectGameQuestions() {
        // Questions 1-5: Easy (difficulty 1-5)
        for (int i = 1; i <= 5; i++) {
            Question q = getUniqueRandomQuestion(1, 5);
            if (q != null) gameQuestions.add(q);
        }
        
        // Questions 6-10: Medium (difficulty 6-10)
        for (int i = 6; i <= 10; i++) {
            Question q = getUniqueRandomQuestion(6, 10);
            if (q != null) gameQuestions.add(q);
        }
        
        // Questions 11-15: Hard (difficulty 11-15)
        for (int i = 11; i <= 15; i++) {
            Question q = getUniqueRandomQuestion(11, 15);
            if (q != null) gameQuestions.add(q);
        }
        
        // If not enough questions, add any available questions
        while (gameQuestions.size() < 15) {
            Question q = getUniqueRandomQuestion(1, 15);
            if (q != null) {
                gameQuestions.add(q);
            } else {
                break; // No more unique questions available
            }
        }
    }
    
    /**
     * Get a unique random question that hasn't been used yet
     */
    private Question getUniqueRandomQuestion(int minDiff, int maxDiff) {
        Question question = questionDAO.getRandomQuestionByDifficultyRange(minDiff, maxDiff);
        
        // Try to find an unused question
        int attempts = 0;
        while (question != null && usedQuestionIds.contains(question.getId()) && attempts < 10) {
            question = questionDAO.getRandomQuestionByDifficultyRange(minDiff, maxDiff);
            attempts++;
        }
        
        if (question != null && !usedQuestionIds.contains(question.getId())) {
            usedQuestionIds.add(question.getId());
            return question;
        }
        
        return null;
    }
    
    /**
     * Get the next question
     * @return Next question or null if game is finished
     */
    public Question getNextQuestion() {
        if (currentQuestionNumber < gameQuestions.size()) {
            currentQuestion = gameQuestions.get(currentQuestionNumber);
            currentQuestionNumber++;
            return currentQuestion;
        }
        return null;
    }
    
    /**
     * Check if the answer is correct
     * @param answer Player's answer
     * @return true if correct, false otherwise
     */
    public boolean checkAnswer(char answer) {
        if (currentQuestion == null) {
            return false;
        }
        
        boolean isCorrect = currentQuestion.isCorrect(answer);
        
        if (isCorrect) {
            currentScore = getCurrentPrize();
        } else {
            // Wrong answer - drop to last safe haven
            currentScore = getLastSafeHavenPrize();
        }
        
        return isCorrect;
    }
    
    /**
     * Get the last safe haven prize amount
     */
    private int getLastSafeHavenPrize() {
        for (int i = safeHavens.size() - 1; i >= 0; i--) {
            int safeHaven = safeHavens.get(i);
            if (currentQuestionNumber > safeHaven) {
                return prizeStructure.get(safeHaven - 1);
            }
        }
        return 0;
    }
    
    /**
     * Player walks away with current prize
     */
    public void walkAway() {
        if (currentQuestionNumber > 1) {
            currentScore = prizeStructure.get(currentQuestionNumber - 2);
        }
    }
    
    /**
     * Get the prize amount player has already won (previous question)
     * @return Won prize amount
     */
    public int getWonPrize() {
        if (currentQuestionNumber > 1) {
            return prizeStructure.get(currentQuestionNumber - 2);
        }
        return 0;
    }
    
    /**
     * Save the game result
     * @return Player ID
     */
    public int saveGameResult() {
        Player player = new Player(
            playerName,
            currentScore,
            LocalDateTime.now(),
            currentQuestionNumber - 1
        );
        return playerDAO.savePlayer(player);
    }
    
    /**
     * Use 50:50 lifeline - removes two wrong answers
     * @return Array with two wrong options to remove, or null if unavailable
     */
    public char[] useFiftyFifty() {
        if (!fiftyFiftyAvailable || currentQuestion == null) {
            return null;
        }
        
        fiftyFiftyAvailable = false;
        
        char correct = currentQuestion.getCorrectAnswer();
        List<Character> wrongOptions = new ArrayList<>();
        
        for (char option : new char[]{'A', 'B', 'C', 'D'}) {
            if (option != correct) {
                wrongOptions.add(option);
            }
        }
        
        Collections.shuffle(wrongOptions);
        return new char[]{wrongOptions.get(0), wrongOptions.get(1)};
    }
    
    /**
     * Use Phone a Friend lifeline
     * @return Suggested answer with confidence level
     */
    public LifelineResult usePhoneAFriend() {
        if (!phoneAFriendAvailable || currentQuestion == null) {
            return null;
        }
        
        phoneAFriendAvailable = false;
        
        // 75% chance friend knows the correct answer
        Random random = new Random();
        char suggestedAnswer;
        int confidence;
        
        if (random.nextDouble() < 0.75) {
            suggestedAnswer = currentQuestion.getCorrectAnswer();
            confidence = 70 + random.nextInt(25); // 70-95% confidence
        } else {
            // Wrong answer
            char[] options = {'A', 'B', 'C', 'D'};
            do {
                suggestedAnswer = options[random.nextInt(4)];
            } while (suggestedAnswer == currentQuestion.getCorrectAnswer());
            confidence = 40 + random.nextInt(30); // 40-70% confidence
        }
        
        return new LifelineResult(suggestedAnswer, confidence);
    }
    
    /**
     * Use Ask the Audience lifeline
     * @return Map of options to percentages
     */
    public Map<Character, Integer> useAskTheAudience() {
        if (!askTheAudienceAvailable || currentQuestion == null) {
            return null;
        }
        
        askTheAudienceAvailable = false;
        
        Map<Character, Integer> results = new HashMap<>();
        Random random = new Random();
        char correct = currentQuestion.getCorrectAnswer();
        
        // Audience is usually correct (80% give correct answer on average)
        int correctPercentage = 50 + random.nextInt(40); // 50-90%
        results.put(correct, correctPercentage);
        
        // Distribute remaining percentage among wrong answers
        int remaining = 100 - correctPercentage;
        List<Character> wrongOptions = new ArrayList<>();
        for (char option : new char[]{'A', 'B', 'C', 'D'}) {
            if (option != correct) {
                wrongOptions.add(option);
            }
        }
        
        for (int i = 0; i < wrongOptions.size(); i++) {
            if (i == wrongOptions.size() - 1) {
                results.put(wrongOptions.get(i), remaining);
            } else {
                int percentage = random.nextInt(remaining / 2);
                results.put(wrongOptions.get(i), percentage);
                remaining -= percentage;
            }
        }
        
        return results;
    }
    
    /**
     * Reset all lifelines
     */
    private void resetLifelines() {
        this.fiftyFiftyAvailable = true;
        this.phoneAFriendAvailable = true;
        this.askTheAudienceAvailable = true;
    }
    
    // Getters
    public int getCurrentQuestionNumber() {
        return currentQuestionNumber;
    }
    
    public int getCurrentPrize() {
        if (currentQuestionNumber > 0 && currentQuestionNumber <= prizeStructure.size()) {
            return prizeStructure.get(currentQuestionNumber - 1);
        }
        return 0;
    }
    
    public int getCurrentScore() {
        return currentScore;
    }
    
    public List<Integer> getPrizeStructure() {
        return new ArrayList<>(prizeStructure);
    }
    
    public boolean isFiftyFiftyAvailable() {
        return fiftyFiftyAvailable;
    }
    
    public boolean isPhoneAFriendAvailable() {
        return phoneAFriendAvailable;
    }
    
    public boolean isAskTheAudienceAvailable() {
        return askTheAudienceAvailable;
    }
    
    public Question getCurrentQuestion() {
        return currentQuestion;
    }
    
    public List<Player> getHighScores(int limit) {
        return playerDAO.getTopPlayers(limit);
    }
    
    public boolean isGameFinished() {
        return currentQuestionNumber >= 15;
    }
    
    /**
     * Inner class for lifeline results
     */
    public static class LifelineResult {
        private final char suggestedAnswer;
        private final int confidence;
        
        public LifelineResult(char suggestedAnswer, int confidence) {
            this.suggestedAnswer = suggestedAnswer;
            this.confidence = confidence;
        }
        
        public char getSuggestedAnswer() {
            return suggestedAnswer;
        }
        
        public int getConfidence() {
            return confidence;
        }
    }
}
