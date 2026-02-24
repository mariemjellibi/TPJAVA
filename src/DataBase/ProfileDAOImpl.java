package DataBase;

import Model.Profile;
import java.sql.*;
import java.util.*;

public class ProfileDAOImpl implements ProfileDAO {

    private Connection conn;

    public ProfileDAOImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int insertProfile(Profile p) {

        String sqlProfile =
                "INSERT INTO profile (nom, prenom, pseudo, cycle, annee) VALUES (?, ?, ?, ?, ?)";

        try {

            conn.setAutoCommit(false);

            PreparedStatement ps =
                    conn.prepareStatement(sqlProfile, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getPseudo());
            ps.setInt(4, p.getCycle());
            ps.setInt(5, p.getAnnee());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            int profileId = 0;

            if (rs.next()) {
                profileId = rs.getInt(1);
            }

            String sqlLang =
                    "INSERT INTO profile_language (profile_id, language_name, level) VALUES (?, ?, ?)";

            PreparedStatement psLang = conn.prepareStatement(sqlLang);

            for (Map.Entry<String, Integer> entry : p.getLanguages().entrySet()) {

                psLang.setInt(1, profileId);
                psLang.setString(2, entry.getKey());
                psLang.setInt(3, entry.getValue());

                psLang.addBatch();
            }

            psLang.executeBatch();

            conn.commit();

            return 1;

        } catch (Exception e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public int deleteProfile(String pseudo) {
        String sql = "DELETE FROM profile WHERE pseudo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pseudo);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int updateProfile(Profile p) {
        String sql =
                "UPDATE profile SET nom=?, prenom=?, cycle=?, annee=? WHERE pseudo=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setInt(3, p.getCycle());
            ps.setInt(4, p.getAnnee());
            ps.setString(5, p.getPseudo());
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Profile findByPseudo(String pseudo) {

        String sql = "SELECT * FROM profile WHERE pseudo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pseudo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                int cycle = rs.getInt("cycle");
                int annee = rs.getInt("annee");

                HashMap<String, Integer> languages = new HashMap<>();

                String sqlLang =
                        "SELECT language_name, level FROM profile_language WHERE profile_id=?";

                PreparedStatement psLang = conn.prepareStatement(sqlLang);
                psLang.setInt(1, id);

                ResultSet rsLang = psLang.executeQuery();

                while (rsLang.next()) {
                    languages.put(
                            rsLang.getString("language_name"),
                            rsLang.getInt("level")
                    );
                }

                return new Profile(nom, prenom, pseudo, cycle, annee, languages);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Profile> findAll() {
        List<Profile> list = new ArrayList<>();

        String sql = "SELECT pseudo FROM profile";

        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                String pseudo = rs.getString("pseudo");
                Profile p = findByPseudo(pseudo);
                list.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}