package com.millionaire.dao;

import com.millionaire.model.Question;
import com.millionaire.database.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Question
 * Demonstrates: Separation of concerns, SOLID principles (Single Responsibility)
 */
public class QuestionDAO {
    private static final Logger LOGGER = Logger.getLogger(QuestionDAO.class.getName());
    private final DatabaseManager dbManager;

    public QuestionDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Get all questions from the database
     * @return List of all questions
     */
    public List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM questions ORDER BY difficulty";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                questions.add(mapResultSetToQuestion(rs));
            }
            LOGGER.info("Retrieved " + questions.size() + " questions");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all questions", e);
        }

        return questions;
    }

    /**
     * Get questions by difficulty level
     * @param difficulty Difficulty level
     * @return List of questions with the specified difficulty
     */
    public List<Question> getQuestionsByDifficulty(int difficulty) {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM questions WHERE difficulty = ? ORDER BY RANDOM()";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, difficulty);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    questions.add(mapResultSetToQuestion(rs));
                }
            }
            LOGGER.info("Retrieved " + questions.size() + " questions with difficulty " + difficulty);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving questions by difficulty", e);
        }

        return questions;
    }

    /**
     * Get a random question by difficulty range
     * @param minDifficulty Minimum difficulty
     * @param maxDifficulty Maximum difficulty
     * @return A random question within the difficulty range
     */
    public Question getRandomQuestionByDifficultyRange(int minDifficulty, int maxDifficulty) {
        String query = """
            SELECT * FROM questions 
            WHERE difficulty >= ? AND difficulty <= ? 
            ORDER BY RANDOM() 
            FETCH FIRST 1 ROW ONLY
            """;

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, minDifficulty);
            pstmt.setInt(2, maxDifficulty);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToQuestion(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving random question", e);
        }

        return null;
    }

    /**
     * Get question by ID
     * @param id Question ID
     * @return Question object or null if not found
     */
    public Question getQuestionById(int id) {
        String query = "SELECT * FROM questions WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(query)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToQuestion(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving question by ID", e);
        }

        return null;
    }

    /**
     * Add a new question to the database
     * @param question Question to add
     * @return The ID of the newly created question, or -1 if failed
     */
    public int addQuestion(Question question) {
        String insertSQL = """
            INSERT INTO questions 
            (question_text, option_a, option_b, option_c, option_d, correct_answer, difficulty, category)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                insertSQL, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, question.getQuestionText());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, String.valueOf(question.getCorrectAnswer()));
            pstmt.setInt(7, question.getDifficulty());
            pstmt.setString(8, question.getCategory());

            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        LOGGER.info("Question added with ID: " + id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding question", e);
        }

        return -1;
    }

    /**
     * Get count of questions
     * @return Total number of questions
     */
    public int getQuestionCount() {
        String query = "SELECT COUNT(*) FROM questions";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting question count", e);
        }

        return 0;
    }

    /**
     * Map ResultSet to Question object
     * @param rs ResultSet
     * @return Question object
     */
    private Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setId(rs.getInt("id"));
        question.setQuestionText(rs.getString("question_text"));
        question.setOptionA(rs.getString("option_a"));
        question.setOptionB(rs.getString("option_b"));
        question.setOptionC(rs.getString("option_c"));
        question.setOptionD(rs.getString("option_d"));
        question.setCorrectAnswer(rs.getString("correct_answer").charAt(0));
        question.setDifficulty(rs.getInt("difficulty"));
        question.setCategory(rs.getString("category"));
        return question;
    }
}
