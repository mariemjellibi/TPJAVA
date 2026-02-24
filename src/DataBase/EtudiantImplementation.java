package DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EtudiantImplementation implements EtudiantDAO {

    private Connection conn;

    public EtudiantImplementation(Connection conn) {
        this.conn = conn;
    }


    @Override
    public int insertEtudiant(String cin, String nom, String prenom, double moyenne) {
        String sql = "INSERT INTO etudiant (cin, nom, prenom, moyenne) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cin);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setDouble(4, moyenne);

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    @Override
    public int deleteEtudiant(String cin) {
        String sql = "DELETE FROM etudiant WHERE cin = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cin);
            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    @Override
    public int modifEtudiant(String cin, String nom, String prenom, double moyenne) {
        String sql = "UPDATE etudiant SET nom = ?, prenom = ?, moyenne = ? WHERE cin = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setDouble(3, moyenne);
            ps.setString(4, cin);

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public ResultSet selectEtudiant(String request_selection) {
        try {
            Statement stmt = conn.createStatement();
            return stmt.executeQuery(request_selection);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int afficher(ResultSet rs) {
        int count = 0;

        try {
            while (rs.next()) {
                System.out.println(
                        "CIN: " + rs.getString("cin") +
                                " | Nom: " + rs.getString("nom") +
                                " | Prenom: " + rs.getString("prenom") +
                                " | Moyenne: " + rs.getDouble("moyenne")
                );
                count++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }
}