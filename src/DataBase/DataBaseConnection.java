package DataBase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection {

    public static Connection makeConnection() {
        Connection conn = null;
        try {
            // Load the PostgreSQL driver
            Class.forName(Config.NOM_Drive);

            // Create the connection
            conn = DriverManager.getConnection(
                    Config.URL_DB,
                    Config.USERNAME,
                    Config.PASSWORD
            );
            System.out.println("Connected to the database successfully!");

        } catch (ClassNotFoundException e) {
            System.out.println("PostgreSQL driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Database connection error!");
            e.printStackTrace();
        }
        return conn;  // return the connection (can be null if failed)
    }
}
