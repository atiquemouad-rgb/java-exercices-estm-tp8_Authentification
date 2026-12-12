package Buisiness;

import Config.DbConnection;
import DBException.AuthException;
import DBException.CompteIntrouvableException;
import DBException.DbException;
import DBException.OperationRefuseeException;
import Dao.UtilisateurDao;
import Dao.UtilisateurRepostry;
import entities.Role;
import entities.Utilisateur;

import java.util.concurrent.CompletionException;

public class AuthService {
    private UtilisateurRepostry utilisateur;
    private Utilisateur connecte;

    public AuthService(UtilisateurDao userDao){
         this.utilisateur = userDao;
    }

    public Utilisateur login(String email,String pass){
        Utilisateur user = utilisateur.findByEmail(email);
        if(user==null || !pass.equals(user.getPassword())){
            throw new AuthException("Email ou mot de passe incorrecte");
        }
        connecte =user;
        return connecte;

    }

    public void logout(){
        connecte = null;
    }

    public Utilisateur getConnecte(){
        return connecte;
    }

    public void exigerAdmin(){
        if(!connecte.estAdmin()){
            throw new CompteIntrouvableException("Acces refuse : reserve aux administrator");
        }
    }

    public Utilisateur creerUtilisateur(String email, String pas, Role role){
        exigerAdmin();
        if(email.equals(utilisateur.findByEmail(email))){
            throw new CompteIntrouvableException("Email deja existe");
        }
        if(pas.length()<6){
            throw new CompteIntrouvableException("Mout de passe court");
        }
        Utilisateur user= new Utilisateur(email, pas, role);

        DbConnection.commit(()->{
            utilisateur.save(user);
        });
        return user;

    }




}
