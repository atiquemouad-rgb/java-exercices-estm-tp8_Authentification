package Dao;

import entities.Utilisateur;

public interface UtilisateurRepostry {

    void save(Utilisateur u);
    Utilisateur findByEmail(String email);
}
