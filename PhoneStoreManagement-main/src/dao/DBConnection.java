package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

  private static final String URL =
    "jdbc:mysql://localhost:3306/phone_store";

private static final String USER = "root";

private static final String PASSWORD = "141004";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}