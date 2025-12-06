package com.millionaire.database;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database Manager - Singleton pattern for managing Derby database connections
 * Demonstrates: Encapsulation, Singleton pattern, Resource management
 */
public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;
    private static final String DB_NAME = "millionaire_db";
    private static final String DB_URL = "jdbc:derby:" + DB_NAME + ";create=true";
    private Connection connection;

    // Private constructor for Singleton pattern
    private DatabaseManager() {
        initializeDatabase();
    }

    /**
     * Get singleton instance
     * @return DatabaseManager instance
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Initialize database and create tables if they don't exist
     */
    private void initializeDatabase() {
        try {
            // Load Derby driver
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            connection = DriverManager.getConnection(DB_URL);
            
            LOGGER.info("Database connection established");
            createTables();
            insertDefaultQuestions();
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Derby driver not found", e);
            throw new RuntimeException("Failed to load database driver", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database initialization failed", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Create database tables
     */
    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Create Questions table
            String createQuestionsTable = """
                CREATE TABLE questions (
                    id INTEGER PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                    question_text VARCHAR(500) NOT NULL,
                    option_a VARCHAR(200) NOT NULL,
                    option_b VARCHAR(200) NOT NULL,
                    option_c VARCHAR(200) NOT NULL,
                    option_d VARCHAR(200) NOT NULL,
                    correct_answer CHAR(1) NOT NULL,
                    difficulty INTEGER NOT NULL,
                    category VARCHAR(50)
                )
                """;

            // Create Players table
            String createPlayersTable = """
                CREATE TABLE players (
                    id INTEGER PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                    name VARCHAR(100) NOT NULL,
                    score INTEGER NOT NULL,
                    date_played TIMESTAMP NOT NULL,
                    questions_answered INTEGER NOT NULL
                )
                """;

            try {
                stmt.execute(createQuestionsTable);
                LOGGER.info("Questions table created");
            } catch (SQLException e) {
                if (!e.getSQLState().equals("X0Y32")) { // Table already exists
                    throw e;
                }
            }

            try {
                stmt.execute(createPlayersTable);
                LOGGER.info("Players table created");
            } catch (SQLException e) {
                if (!e.getSQLState().equals("X0Y32")) { // Table already exists
                    throw e;
                }
            }
        }
    }

    /**
     * Insert default questions if the table is empty
     */
    private void insertDefaultQuestions() throws SQLException {
        String checkQuery = "SELECT COUNT(*) FROM questions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkQuery)) {
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleQuestions();
                LOGGER.info("Default questions inserted");
            }
        }
    }

    /**
     * Insert sample questions into the database
     */
    private void insertSampleQuestions() throws SQLException {
        String insertSQL = """
            INSERT INTO questions 
            (question_text, option_a, option_b, option_c, option_d, correct_answer, difficulty, category)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Object[][] questions = {
            // Easy questions (difficulty 1-5) - 20 questions
            {"What is the capital of France?", "London", "Berlin", "Paris", "Madrid", "C", 1, "Geography"},
            {"How many continents are there?", "5", "6", "7", "8", "C", 1, "Geography"},
            {"What is 2 + 2?", "3", "4", "5", "6", "B", 1, "Mathematics"},
            {"Which animal is known as the King of the Jungle?", "Tiger", "Lion", "Elephant", "Bear", "B", 1, "Nature"},
            {"How many days are in a week?", "5", "6", "7", "8", "C", 1, "General"},
            
            {"Which planet is known as the Red Planet?", "Venus", "Mars", "Jupiter", "Saturn", "B", 2, "Science"},
            {"Who painted the Mona Lisa?", "Van Gogh", "Picasso", "Leonardo da Vinci", "Michelangelo", "C", 2, "Arts"},
            {"What color is the sky on a clear day?", "Green", "Blue", "Red", "Yellow", "B", 2, "General"},
            {"How many legs does a spider have?", "6", "8", "10", "12", "B", 2, "Nature"},
            {"What is the opposite of hot?", "Warm", "Cool", "Cold", "Freezing", "C", 2, "General"},
            
            {"What is the capital of Japan?", "Beijing", "Seoul", "Tokyo", "Bangkok", "C", 3, "Geography"},
            {"How many sides does a triangle have?", "2", "3", "4", "5", "B", 3, "Mathematics"},
            {"What is frozen water called?", "Steam", "Ice", "Snow", "Frost", "B", 3, "Science"},
            {"Which season comes after winter?", "Summer", "Spring", "Autumn", "Fall", "B", 3, "General"},
            {"What is the largest mammal in the world?", "Elephant", "Blue Whale", "Giraffe", "Hippopotamus", "B", 3, "Nature"},
            
            {"How many hours are in a day?", "12", "20", "24", "30", "C", 4, "General"},
            {"What is the main ingredient in bread?", "Rice", "Flour", "Sugar", "Salt", "B", 4, "Food"},
            {"Which ocean is the smallest?", "Atlantic", "Indian", "Arctic", "Pacific", "C", 4, "Geography"},
            {"What gas do plants absorb from the air?", "Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen", "C", 4, "Science"},
            {"How many minutes are in an hour?", "30", "45", "60", "90", "C", 4, "Mathematics"},
            
            {"What is the currency of the United States?", "Euro", "Pound", "Dollar", "Yen", "C", 5, "Economics"},
            {"Which instrument has 88 keys?", "Guitar", "Piano", "Violin", "Drums", "B", 5, "Music"},
            {"What is the largest planet in our solar system?", "Earth", "Mars", "Jupiter", "Saturn", "C", 5, "Science"},
            {"How many months have 31 days?", "5", "6", "7", "8", "C", 5, "General"},
            {"What is the boiling point of water?", "50°C", "100°C", "150°C", "200°C", "B", 5, "Science"},
            
            // Medium questions (difficulty 6-10) - 20 questions
            {"What is the largest ocean on Earth?", "Atlantic", "Indian", "Arctic", "Pacific", "D", 6, "Geography"},
            {"In what year did World War II end?", "1943", "1944", "1945", "1946", "C", 6, "History"},
            {"Which country is home to the kangaroo?", "New Zealand", "Australia", "South Africa", "Brazil", "B", 6, "Geography"},
            {"What is the square root of 64?", "6", "7", "8", "9", "C", 6, "Mathematics"},
            {"Who invented the telephone?", "Thomas Edison", "Alexander Graham Bell", "Nikola Tesla", "Benjamin Franklin", "B", 6, "History"},
            
            {"What is the chemical symbol for gold?", "Go", "Gd", "Au", "Ag", "C", 7, "Science"},
            {"Who wrote 'Romeo and Juliet'?", "Charles Dickens", "William Shakespeare", "Jane Austen", "Mark Twain", "B", 7, "Literature"},
            {"What is the capital of Australia?", "Sydney", "Melbourne", "Canberra", "Perth", "C", 7, "Geography"},
            {"How many bones are in the human body?", "186", "206", "226", "246", "B", 7, "Science"},
            {"Which planet is closest to the Sun?", "Venus", "Earth", "Mercury", "Mars", "C", 7, "Science"},
            
            {"What is the speed of light?", "299,792 km/s", "150,000 km/s", "500,000 km/s", "1,000,000 km/s", "A", 8, "Science"},
            {"In which country were the first modern Olympics held?", "France", "Greece", "Italy", "England", "B", 8, "History"},
            {"What is the smallest country in the world?", "Monaco", "Vatican City", "San Marino", "Liechtenstein", "B", 8, "Geography"},
            {"Who developed the theory of relativity?", "Isaac Newton", "Albert Einstein", "Stephen Hawking", "Niels Bohr", "B", 8, "Science"},
            {"What is 15% of 200?", "20", "25", "30", "35", "C", 8, "Mathematics"},
            
            {"Which element is represented by the symbol 'O'?", "Gold", "Osmium", "Oxygen", "Oganesson", "C", 9, "Science"},
            {"What is the capital of Canada?", "Toronto", "Vancouver", "Ottawa", "Montreal", "C", 9, "Geography"},
            {"Who painted 'The Starry Night'?", "Claude Monet", "Vincent van Gogh", "Pablo Picasso", "Salvador Dali", "B", 9, "Arts"},
            {"What year did the Titanic sink?", "1910", "1912", "1914", "1916", "B", 9, "History"},
            {"How many planets are in our solar system?", "7", "8", "9", "10", "B", 9, "Science"},
            
            {"What is the largest desert in the world?", "Sahara", "Arabian", "Gobi", "Antarctic", "D", 10, "Geography"},
            {"Who wrote '1984'?", "Aldous Huxley", "George Orwell", "Ray Bradbury", "H.G. Wells", "B", 10, "Literature"},
            {"What is the chemical formula for water?", "H2O2", "H2O", "HO2", "H3O", "B", 10, "Science"},
            {"In which year did the Berlin Wall fall?", "1987", "1989", "1991", "1993", "B", 10, "History"},
            {"What is the hardest natural substance on Earth?", "Gold", "Iron", "Diamond", "Quartz", "C", 10, "Science"},
            
            // Hard questions (difficulty 11-15) - 20 questions
            {"What is the smallest prime number?", "0", "1", "2", "3", "C", 11, "Mathematics"},
            {"Which element has the atomic number 79?", "Silver", "Gold", "Platinum", "Mercury", "B", 11, "Science"},
            {"Who was the first Roman Emperor?", "Julius Caesar", "Augustus", "Nero", "Claudius", "B", 11, "History"},
            {"What is the capital of Kazakhstan?", "Almaty", "Nur-Sultan", "Tashkent", "Bishkek", "B", 11, "Geography"},
            {"Which programming language was developed by James Gosling?", "Python", "Java", "C++", "Ruby", "B", 11, "Technology"},
            
            {"Who was the first person to walk on the moon?", "Buzz Aldrin", "Neil Armstrong", "Yuri Gagarin", "John Glenn", "B", 12, "History"},
            {"What is the longest river in the world?", "Amazon", "Nile", "Yangtze", "Mississippi", "B", 12, "Geography"},
            {"What is the chemical symbol for tungsten?", "Tu", "Tn", "W", "Tg", "C", 12, "Science"},
            {"Who composed 'The Four Seasons'?", "Mozart", "Beethoven", "Vivaldi", "Bach", "C", 12, "Music"},
            {"What is the square root of 169?", "11", "12", "13", "14", "C", 12, "Mathematics"},
            
            {"In which year was Java programming language first released?", "1991", "1995", "2000", "2005", "B", 13, "Technology"},
            {"What is the currency of Switzerland?", "Euro", "Franc", "Krone", "Mark", "B", 13, "Economics"},
            {"Who discovered penicillin?", "Louis Pasteur", "Alexander Fleming", "Marie Curie", "Robert Koch", "B", 13, "Science"},
            {"What is the tallest mountain in the world?", "K2", "Kangchenjunga", "Mount Everest", "Lhotse", "C", 13, "Geography"},
            {"In which year did Christopher Columbus discover America?", "1492", "1498", "1500", "1506", "A", 13, "History"},
            
            {"What is the speed of sound in air at sea level?", "243 m/s", "343 m/s", "443 m/s", "543 m/s", "B", 14, "Science"},
            {"Who wrote 'The Divine Comedy'?", "Dante Alighieri", "Geoffrey Chaucer", "John Milton", "Homer", "A", 14, "Literature"},
            {"What is the smallest bone in the human body?", "Stapes", "Malleus", "Incus", "Patella", "A", 14, "Science"},
            {"In which year was the United Nations founded?", "1942", "1945", "1948", "1950", "B", 14, "History"},
            {"What is the atomic number of carbon?", "4", "6", "8", "12", "B", 14, "Science"},
            
            {"What is Avogadro's number approximately?", "6.022 × 10²³", "3.14 × 10²³", "9.81 × 10²³", "1.62 × 10²³", "A", 15, "Science"},
            {"Who painted 'The Birth of Venus'?", "Raphael", "Botticelli", "Titian", "Caravaggio", "B", 15, "Arts"},
            {"What is the capital of Bhutan?", "Kathmandu", "Thimphu", "Dhaka", "Colombo", "B", 15, "Geography"},
            {"In which year was the first iPhone released?", "2005", "2007", "2009", "2010", "B", 15, "Technology"},
            {"What is the Fibonacci sequence's 10th number?", "34", "55", "89", "144", "B", 15, "Mathematics"}
        };

        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)) {
            for (Object[] question : questions) {
                pstmt.setString(1, (String) question[0]);
                pstmt.setString(2, (String) question[1]);
                pstmt.setString(3, (String) question[2]);
                pstmt.setString(4, (String) question[3]);
                pstmt.setString(5, (String) question[4]);
                pstmt.setString(6, (String) question[5]);
                pstmt.setInt(7, (Integer) question[6]);
                pstmt.setString(8, (String) question[7]);
                pstmt.executeUpdate();
            }
        }
    }

    /**
     * Get database connection
     * @return Connection object
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to get connection", e);
            throw new RuntimeException("Failed to get database connection", e);
        }
        return connection;
    }

    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.info("Database connection closed");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error closing connection", e);
        }
    }

    /**
     * Shutdown Derby database
     */
    public void shutdown() {
        try {
            close();
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            // XJ015 = successful shutdown
            if (e.getSQLState().equals("XJ015")) {
                LOGGER.info("Database shutdown successfully");
            } else {
                LOGGER.log(Level.WARNING, "Database shutdown warning", e);
            }
        }
    }
}
