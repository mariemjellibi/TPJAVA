package DataBase;

import java.sql.ResultSet;

public interface EtudiantDAO {
    int insertEtudiant(String cin,String nom,String prenom, double moyenne );
    int deleteEtudiant(String cin);
    int modifEtudiant(String cin,String nom,String prenom, double moyenne );
    ResultSet selectEtudiant(String request_selection);
    int afficher (ResultSet rs);

}
