package DataBase;

import Model.Profile;
import java.util.List;

public interface ProfileDAO {

    int insertProfile(Profile p);

    int deleteProfile(String pseudo);

    int updateProfile(Profile p);

    Profile findByPseudo(String pseudo);

    List<Profile> findAll();
}