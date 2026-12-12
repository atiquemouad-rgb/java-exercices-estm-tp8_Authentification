import Buisiness.AuthService;
import Buisiness.CompteService;
import Config.DbConnection;
import DBException.OperationRefuseeException;
import Dao.CompteDao;
import Dao.OperationDao;
import Dao.UtilisateurDao;
import UI.MenuClose;
import entities.Operation;
import entities.Role;
import entities.Utilisateur;

public class MainBanque {
    private static CompteService service;
    public static void main(String[] args){



        service = new CompteService(new CompteDao(), new OperationDao());

        AuthService auth = new AuthService(new UtilisateurDao());
        essayer(()-> auth.login("admin@banque.ma", "admin123"));


        MenuClose menu = new MenuClose();
        essayer(()->menu.demarrer());
        DbConnection.fermer();
    }
    private static void afficherHistorique(int id) {
        essayer(() -> {
            System.out.println("--- Historique du compte " + id + " ---");
            for (Operation o : service.historique(id)) System.out.println(o);
        });
    }
    /** Exécute une opération et affiche le message si elle est refusée. */
    private static void essayer(Runnable operation) {
        try {
            operation.run();
        } catch (OperationRefuseeException e) {
            System.out.println(e.getMessage());
        }
    }
}



