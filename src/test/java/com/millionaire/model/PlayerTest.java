package com.millionaire.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Player model
 */
@DisplayName("Player Model Tests")
class PlayerTest {
    
    private Player player;
    private LocalDateTime testDate;
    
    @BeforeEach
    void setUp() {
        testDate = LocalDateTime.of(2024, 12, 2, 10, 30);
        player = new Player(1, "John Doe", 32000, testDate, 10);
    }
    
    @Test
    @DisplayName("Test player creation with full constructor")
    void testPlayerCreation() {
        assertNotNull(player);
        assertEquals(1, player.getId());
        assertEquals("John Doe", player.getName());
        assertEquals(32000, player.getScore());
        assertEquals(testDate, player.getDatePlayed());
        assertEquals(10, player.getQuestionsAnswered());
    }
    
    @Test
    @DisplayName("Test player creation without ID")
    void testPlayerCreationWithoutId() {
        Player newPlayer = new Player("Jane Doe", 16000, testDate, 8);
        assertNotNull(newPlayer);
        assertEquals(0, newPlayer.getId()); // Default value
        assertEquals("Jane Doe", newPlayer.getName());
        assertEquals(16000, newPlayer.getScore());
    }
    
    @Test
    @DisplayName("Test setters and getters")
    void testSettersAndGetters() {
        player.setId(2);
        assertEquals(2, player.getId());
        
        player.setName("Alice Smith");
        assertEquals("Alice Smith", player.getName());
        
        player.setScore(64000);
        assertEquals(64000, player.getScore());
        
        LocalDateTime newDate = LocalDateTime.now();
        player.setDatePlayed(newDate);
        assertEquals(newDate, player.getDatePlayed());
        
        player.setQuestionsAnswered(12);
        assertEquals(12, player.getQuestionsAnswered());
    }
    
    @Test
    @DisplayName("Test toString method")
    void testToString() {
        String str = player.toString();
        assertNotNull(str);
        assertTrue(str.contains("Player"));
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("name=John Doe"));
        assertTrue(str.contains("score=32000"));
        assertTrue(str.contains("questions=10"));
    }
    
    @Test
    @DisplayName("Test default constructor")
    void testDefaultConstructor() {
        Player emptyPlayer = new Player();
        assertNotNull(emptyPlayer);
        assertEquals(0, emptyPlayer.getId());
        assertNull(emptyPlayer.getName());
        assertEquals(0, emptyPlayer.getScore());
    }
    
    @Test
    @DisplayName("Test player with zero score")
    void testPlayerWithZeroScore() {
        Player loser = new Player("Bob", 0, testDate, 1);
        assertEquals(0, loser.getScore());
        assertEquals(1, loser.getQuestionsAnswered());
    }
    
    @Test
    @DisplayName("Test player with maximum score")
    void testPlayerWithMaxScore() {
        Player winner = new Player("Champion", 1000000, testDate, 15);
        assertEquals(1000000, winner.getScore());
        assertEquals(15, winner.getQuestionsAnswered());
    }
}
