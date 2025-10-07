
package ocms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
  
    private static final String URL  = "jdbc:mysql://localhost:3306/ocms?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";       
    private static final String PASS = "Thulaksh722"; 

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found. Add mysql-connector-j to project Libraries.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
