package extras;

import org.sqlite.JDBC;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.sql.*;


class JDBCConnectionException extends RuntimeException {

    public JDBCConnectionException(String message) {
        System.out.println("Error: " + message);
    }
}

public class DictionarySQLPractice {

    public static void main(String[] args) throws SQLException {

        try (
                Connection conn = DriverManager.getConnection("jdbc:sqlite::memory:");
                Statement statement = conn.createStatement();
        ) {
            System.out.println("connected to sqlite");

            //sql query
            String stmt = "CREATE TABLE words( word TEXT NOT NULL, meaning TEXT NOT NULL)";
            statement.execute(stmt);
            stmt = "Insert INTO words (word, meaning) values('Curious','Inquisitive'),('Planet','A celestial body made of rocks and water that revolves around a star. A rouge planet.')";
            statement.execute(stmt);

            stmt = "select word, meaning from words";
            ResultSet dbResult = statement.executeQuery(stmt);
            while (dbResult.next()) {
                String word = dbResult.getString("word");
                String meaning = dbResult.getString("meaning");
                System.out.println("Word " + word + "\nMeaning " + meaning);

            }
        }
    }

}
