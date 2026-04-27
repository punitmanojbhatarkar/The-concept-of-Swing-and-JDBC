
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:library.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create Books Table
            String createBooksTable = "CREATE TABLE IF NOT EXISTS Books (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "author TEXT NOT NULL," +
                    "is_issued INTEGER DEFAULT 0" +
                    ")";
            stmt.execute(createBooksTable);

            // Create Members Table
            String createMembersTable = "CREATE TABLE IF NOT EXISTS Members (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "contact TEXT NOT NULL" +
                    ")";
            stmt.execute(createMembersTable);

            // Create Issues Table
            String createIssuesTable = "CREATE TABLE IF NOT EXISTS Issues (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "book_id INTEGER NOT NULL," +
                    "member_id INTEGER NOT NULL," +
                    "issue_date TEXT NOT NULL," +
                    "FOREIGN KEY(book_id) REFERENCES Books(id)," +
                    "FOREIGN KEY(member_id) REFERENCES Members(id)" +
                    ")";
            stmt.execute(createIssuesTable);

            System.out.println("Database initialized successfully.");
            
            // Insert sample data if tables are empty
            insertSampleData(conn);
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void insertSampleData(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Books");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO Books (title, author) VALUES ('The Great Gatsby', 'F. Scott Fitzgerald')");
                stmt.execute("INSERT INTO Books (title, author) VALUES ('To Kill a Mockingbird', 'Harper Lee')");
                stmt.execute("INSERT INTO Books (title, author) VALUES ('1984', 'George Orwell')");
                stmt.execute("INSERT INTO Books (title, author) VALUES ('Pride and Prejudice', 'Jane Austen')");
                stmt.execute("INSERT INTO Books (title, author) VALUES ('The Catcher in the Rye', 'J.D. Salinger')");
            }
            
            rs = stmt.executeQuery("SELECT COUNT(*) FROM Members");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO Members (name, contact) VALUES ('Alice Smith', '555-0101')");
                stmt.execute("INSERT INTO Members (name, contact) VALUES ('Bob Johnson', '555-0102')");
                stmt.execute("INSERT INTO Members (name, contact) VALUES ('Charlie Brown', '555-0103')");
            }
        }
    }
}
