package glucotrack;

import java.sql.*;

public class Database {
    static final String URL = "jdbc:mysql://localhost:3306/glucotrack?createDatabaseIfNotExist=true";
    static final String USER = "root";
    static final String PASSWORD = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void createTables() throws SQLException {
        try (Connection con = connect(); Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(80) NOT NULL, "
                    + "email VARCHAR(120) NOT NULL UNIQUE, "
                    + "password VARCHAR(64) NOT NULL)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS readings ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "level INT NOT NULL, "
                    + "reading_date DATE NOT NULL, "
                    + "reading_time TIME NOT NULL, "
                    + "meal VARCHAR(20) NOT NULL, "
                    + "notes VARCHAR(200), "
                    + "FOREIGN KEY (user_id) REFERENCES users(id))");
        }
    }
}
