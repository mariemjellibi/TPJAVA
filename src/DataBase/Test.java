package DataBase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class Test {
    public static void main(String[] args) {
        try {
            // Load the PostgreSQL driver
            Class.forName(Config.NOM_Drive);
            System.out.println("Driver loaded successfully.");

            // Connect to the database using try-with-resources (auto-close)
            try (Connection conn = DriverManager.getConnection(
                    Config.URL_DB,
                    Config.USERNAME,
                    Config.PASSWORD
            )) {
                System.out.println("Connected to the database successfully!");

                Statement stmt = conn.createStatement();

                String selectSQL = "SELECT * FROM etudiant";
                ResultSet rs = stmt.executeQuery(selectSQL);

                System.out.println("\nList of students:");
                System.out.println("-----------------------------");

                ResultSetMetaData rsmd = rs.getMetaData();
                int nbcol = rsmd.getColumnCount();

                while (rs.next()) {
                    for (int i = 0; i < nbcol; i++) {
                        Object value = rs.getObject(i+1);
                        String colName = rsmd.getColumnName(i);
                        System.out.print(colName + ": " + value + "  ");
                    }
                    System.out.println();
                }

                rs.close();
                stmt.close();
            }

        } catch (ClassNotFoundException e) {
            System.out.println("PostgreSQL driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Database error!");
            e.printStackTrace();
        }
    }
}
