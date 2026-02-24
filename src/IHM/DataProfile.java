package IHM;

import Model.Profile;

import java.util.ArrayList;

public class DataProfile {

    public static ArrayList<Profile> data = new ArrayList<>();

    public DataProfile() {
    }

    public static void addProfile(Profile p){
        data.add(p);
    }
    public static Profile searchByPseudo(String pseudo){
        for (Profile datum : data) {
            if (datum.getPseudo().equals(pseudo)){
                return datum;
            }
        }
        return null;
    }
}