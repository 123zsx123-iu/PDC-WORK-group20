package com.millionaire.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Question model
 */
@DisplayName("Question Model Tests")
class QuestionTest {
    
    private Question question;
    
    @BeforeEach
    void setUp() {
        question = new Question(
            1,
            "What is the capital of France?",
            "London",
            "Berlin",
            "Paris",
            "Madrid",
            'C',
            1,
            "Geography"
        );
    }
    
    @Test
    @DisplayName("Test question creation with all fields")
    void testQuestionCreation() {
        assertNotNull(question);
        assertEquals(1, question.getId());
        assertEquals("What is the capital of France?", question.getQuestionText());
        assertEquals("London", question.getOptionA());
        assertEquals("Berlin", question.getOptionB());
        assertEquals("Paris", question.getOptionC());
        assertEquals("Madrid", question.getOptionD());
        assertEquals('C', question.getCorrectAnswer());
        assertEquals(1, question.getDifficulty());
        assertEquals("Geography", question.getCategory());
    }
    
    @Test
    @DisplayName("Test getOption method with valid options")
    void testGetOption() {
        assertEquals("London", question.getOption('A'));
        assertEquals("Berlin", question.getOption('B'));
        assertEquals("Paris", question.getOption('C'));
        assertEquals("Madrid", question.getOption('D'));
        
        // Test case insensitivity
        assertEquals("London", question.getOption('a'));
        assertEquals("Paris", question.getOption('c'));
    }
    
    @Test
    @DisplayName("Test getOption with invalid option throws exception")
    void testGetOptionInvalid() {
        assertThrows(IllegalArgumentException.class, () -> question.getOption('E'));
        assertThrows(IllegalArgumentException.class, () -> question.getOption('Z'));
    }
    
    @Test
    @DisplayName("Test isCorrect method")
    void testIsCorrect() {
        assertTrue(question.isCorrect('C'));
        assertTrue(question.isCorrect('c')); // Case insensitive
        
        assertFalse(question.isCorrect('A'));
        assertFalse(question.isCorrect('B'));
        assertFalse(question.isCorrect('D'));
    }
    
    @Test
    @DisplayName("Test setters and getters")
    void testSettersAndGetters() {
        question.setId(2);
        assertEquals(2, question.getId());
        
        question.setQuestionText("New question?");
        assertEquals("New question?", question.getQuestionText());
        
        question.setOptionA("Option 1");
        assertEquals("Option 1", question.getOptionA());
        
        question.setCorrectAnswer('B');
        assertEquals('B', question.getCorrectAnswer());
        
        question.setDifficulty(10);
        assertEquals(10, question.getDifficulty());
        
        question.setCategory("Science");
        assertEquals("Science", question.getCategory());
    }
    
    @Test
    @DisplayName("Test toString method")
    void testToString() {
        String str = question.toString();
        assertNotNull(str);
        assertTrue(str.contains("Question"));
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("difficulty=1"));
        assertTrue(str.contains("Geography"));
    }
    
    @Test
    @DisplayName("Test default constructor")
    void testDefaultConstructor() {
        Question emptyQuestion = new Question();
        assertNotNull(emptyQuestion);
        assertEquals(0, emptyQuestion.getId());
        assertNull(emptyQuestion.getQuestionText());
    }
}
