package com.millionaire.service;

import com.millionaire.model.Question;
import com.millionaire.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GameService
 */
@DisplayName("GameService Tests")
class GameServiceTest {
    
    private GameService gameService;
    
    @BeforeEach
    void setUp() {
        gameService = new GameService();
    }
    
    @Test
    @DisplayName("Test game service creation")
    void testGameServiceCreation() {
        assertNotNull(gameService);
        assertEquals(0, gameService.getCurrentQuestionNumber());
        assertEquals(0, gameService.getCurrentScore());
    }
    
    @Test
    @DisplayName("Test starting a new game")
    void testStartNewGame() {
        gameService.startNewGame("Test Player");
        
        assertEquals(0, gameService.getCurrentQuestionNumber());
        assertEquals(0, gameService.getCurrentScore());
        assertTrue(gameService.isFiftyFiftyAvailable());
        assertTrue(gameService.isPhoneAFriendAvailable());
        assertTrue(gameService.isAskTheAudienceAvailable());
    }
    
    @Test
    @DisplayName("Test getting next question")
    void testGetNextQuestion() {
        gameService.startNewGame("Test Player");
        
        Question question = gameService.getNextQuestion();
        assertNotNull(question);
        assertEquals(1, gameService.getCurrentQuestionNumber());
        
        Question question2 = gameService.getNextQuestion();
        assertNotNull(question2);
        assertEquals(2, gameService.getCurrentQuestionNumber());
        assertNotEquals(question.getId(), question2.getId());
    }
    
    @Test
    @DisplayName("Test checking correct answer")
    void testCheckCorrectAnswer() {
        gameService.startNewGame("Test Player");
        Question question = gameService.getNextQuestion();
        
        boolean result = gameService.checkAnswer(question.getCorrectAnswer());
        assertTrue(result);
        assertTrue(gameService.getCurrentScore() > 0);
    }
    
    @Test
    @DisplayName("Test checking wrong answer")
    void testCheckWrongAnswer() {
        gameService.startNewGame("Test Player");
        Question question = gameService.getNextQuestion();
        
        char wrongAnswer = 'A';
        if (question.getCorrectAnswer() == 'A') {
            wrongAnswer = 'B';
        }
        
        boolean result = gameService.checkAnswer(wrongAnswer);
        assertFalse(result);
    }
    
    @Test
    @DisplayName("Test prize structure")
    void testPrizeStructure() {
        var prizes = gameService.getPrizeStructure();
        assertNotNull(prizes);
        assertEquals(15, prizes.size());
        assertEquals(100, prizes.get(0));
        assertEquals(1000000, prizes.get(14));
    }
    
    @Test
    @DisplayName("Test current prize calculation")
    void testCurrentPrize() {
        gameService.startNewGame("Test Player");
        
        assertEquals(0, gameService.getCurrentPrize());
        
        gameService.getNextQuestion();
        assertTrue(gameService.getCurrentPrize() > 0);
    }
    
    @Test
    @DisplayName("Test 50:50 lifeline")
    void testFiftyFiftyLifeline() {
        gameService.startNewGame("Test Player");
        gameService.getNextQuestion();
        
        assertTrue(gameService.isFiftyFiftyAvailable());
        
        char[] removed = gameService.useFiftyFifty();
        assertNotNull(removed);
        assertEquals(2, removed.length);
        assertFalse(gameService.isFiftyFiftyAvailable());
        
        // Using it again should return null
        char[] secondUse = gameService.useFiftyFifty();
        assertNull(secondUse);
    }
    
    @Test
    @DisplayName("Test phone a friend lifeline")
    void testPhoneAFriendLifeline() {
        gameService.startNewGame("Test Player");
        gameService.getNextQuestion();
        
        assertTrue(gameService.isPhoneAFriendAvailable());
        
        GameService.LifelineResult result = gameService.usePhoneAFriend();
        assertNotNull(result);
        assertTrue(result.getSuggestedAnswer() >= 'A' && result.getSuggestedAnswer() <= 'D');
        assertTrue(result.getConfidence() >= 40 && result.getConfidence() <= 95);
        assertFalse(gameService.isPhoneAFriendAvailable());
        
        // Using it again should return null
        GameService.LifelineResult secondUse = gameService.usePhoneAFriend();
        assertNull(secondUse);
    }
    
    @Test
    @DisplayName("Test ask audience lifeline")
    void testAskAudienceLifeline() {
        gameService.startNewGame("Test Player");
        gameService.getNextQuestion();
        
        assertTrue(gameService.isAskTheAudienceAvailable());
        
        Map<Character, Integer> results = gameService.useAskTheAudience();
        assertNotNull(results);
        assertEquals(4, results.size());
        
        int total = results.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(100, total);
        
        assertFalse(gameService.isAskTheAudienceAvailable());
        
        // Using it again should return null
        Map<Character, Integer> secondUse = gameService.useAskTheAudience();
        assertNull(secondUse);
    }
    
    @Test
    @DisplayName("Test walk away")
    void testWalkAway() {
        gameService.startNewGame("Test Player");
        
        // Answer first question correctly
        Question q1 = gameService.getNextQuestion();
        gameService.checkAnswer(q1.getCorrectAnswer());
        
        // Get next question but walk away
        gameService.getNextQuestion();
        int scoreBeforeWalkAway = gameService.getCurrentScore();
        
        gameService.walkAway();
        
        // Score should be from previous question
        assertTrue(gameService.getCurrentScore() > 0);
    }
    
    @Test
    @DisplayName("Test game finished")
    void testGameFinished() {
        gameService.startNewGame("Test Player");
        
        assertFalse(gameService.isGameFinished());
        
        // Play through all 15 questions
        for (int i = 0; i < 15; i++) {
            Question q = gameService.getNextQuestion();
            assertNotNull(q, "Question " + (i+1) + " should not be null");
            gameService.checkAnswer(q.getCorrectAnswer());
        }
        
        // After answering 15 questions, game should be finished
        assertTrue(gameService.isGameFinished());
        
        // Trying to get another question should return null
        assertNull(gameService.getNextQuestion());
    }
    
    @Test
    @DisplayName("Test lifelines unavailable without question")
    void testLifelinesWithoutQuestion() {
        gameService.startNewGame("Test Player");
        
        // Don't get a question, just try to use lifelines
        assertNull(gameService.useFiftyFifty());
        assertNull(gameService.usePhoneAFriend());
        assertNull(gameService.useAskTheAudience());
    }
}
