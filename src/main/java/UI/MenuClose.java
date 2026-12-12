package UI;

import Buisiness.AuthService;
import Buisiness.CompteService;
import DBException.AuthException;
import DBException.CompteIntrouvableException;
import DBException.OperationRefuseeException;
import Dao.CompteDao;
import Dao.OperationDao;
import Dao.UtilisateurDao;
import entities.CompteBancaire;
import entities.Operation;
import entities.Role;
import entities.Utilisateur;

import java.util.Scanner;

public class MenuClose {
    Scanner scanner = new Scanner(System.in);

    private AuthService auth;
    private CompteService compte;
    Boolean log =false;

    protected String lire(String invite){
        System.out.print(invite);
        String chaine = scanner.nextLine().trim();
        return chaine;
    }

    protected Double lireDouble(String invite){
        Double number = Double.parseDouble(lire(invite));
        return number;
    }

    protected int lireInt(String invite){
        int entier = Integer.parseInt(lire(invite));
        return entier;
    }



    public void demarrer(){
        boolean demare =true;
        while(demare) {
            String email = "";
            String pass = "";
            Utilisateur user=null;
            auth = new AuthService(new UtilisateurDao());
            compte = new CompteService(new CompteDao(), new OperationDao());
            try {


                do {
                    System.out.println("=== Connexion ===");
                    email = lire("Email (vide pour quitter) : ");
                    if (email.trim().isEmpty()) {
                        demare = false;
                        System.out.println("Fermeture de programme");
                        break;
                    }
                    pass = lire("Mot de passe : ");
                    user = auth.login(email, pass);
                    if (user != null) {
                        log = true;
                    } else {
                        throw new AuthException("Email ou mot de passe incorect");
                    }

                } while (user== null);

                while (log) {
                    if (user.estAdmin()) {
                        menuAdmin();
                    } else {
                        menuUtilisateur();
                    }

                }
            } catch (AuthException e) {
                System.out.println(e.getMessage());
            }catch (OperationRefuseeException e){
                System.out.println(e.getMessage());
            }
        }
    }

    private void menuAdmin(){
        System.out.println("Administrateur (ADMIN)");
        System.out.println("Bienvenue "+auth.getConnecte().getEmail());
        System.out.println("--- Menu adminstrateur ---");
        System.out.println("1. ouvrir un compte");
        System.out.println("2. Deposer");
        System.out.println("3. Retirer");
        System.out.println("4. Virement");
        System.out.println("5. Lister les comptes");
        System.out.println("6. Historique d'un compte");
        System.out.println("7. Creer un utilisateur");
        System.out.println("0. Deconnexion");

        try {
            int choix = lireInt("choix: ");
            switch (choix) {
                case 1 -> {
                    System.out.println("Ouvrir un compte");
                    String titulaire = lire("TItulaire: ");
                    double solde = lireDouble("Solde Initial: ");
                    System.out.println(compte.ouvrir(titulaire, solde).toString());
                }
                case 2 -> {
                    System.out.println("Deposer");
                    int id = lireInt("ID: ");
                    Double montant = lireDouble("montant: ");
                    if (compte.deposer(id, montant)) {
                        System.out.println("depostion avec succes");
                    } else {
                        throw new OperationRefuseeException("Dépôt refusé : montant invalide.");
                    }
                }
                case 3 -> {
                    int id = lireInt("ID: ");
                    Double montant = lireDouble("montant: ");
                    if (compte.retirer(id, montant)) {
                        System.out.println("retirer avec succes");
                    } else {
                        throw new OperationRefuseeException("Retrait refusé : solde insuffisant pour " + compte.consulter(id).getTitulaire());
                    }

                }
                case 4 -> {
                    System.out.println("Virement");
                    int id_src = lireInt("ID SRC: ");
                    int id_dest = lireInt("ID DST: ");
                    Double montant = lireDouble("montant: ");
                    if(id_dest == id_src){
                        throw new OperationRefuseeException("Virement refuse : les deux compte sont les memes");

                    }
                    if (compte.virement(id_src, id_dest, montant)) {
                        System.out.println("virement avec succes");
                    } else {
                        throw new OperationRefuseeException("virement echouer");
                    }
                }

                case 5 -> {
                    System.out.println("Liste des comptes");
                    for (CompteBancaire c : compte.listerComptes()) {
                        System.out.println(c.toString());
                    }
                }

                case 6 -> {
                    System.out.println("Historique d'un compte");
                    int id = lireInt("ID : ");

                    for (Operation o : compte.historique(id)) {
                        System.out.println(o.toString());
                    }
                }

                case 7 -> {
                    System.out.println("Creation d'un utilisateur");
                    String email = lire("email: ");
                    String password = lire("password: ");
                    System.out.println("1. Admin");
                    System.out.println("2. User");
                    int c = lireInt("choix: ");
                    Role role = Role.User;
                    switch (c) {
                        case 1 -> role = Role.Admin;

                        case 2 -> role = Role.User;

                    }
                    Utilisateur user = auth.creerUtilisateur(email, password, role);
                    if (user != null) {
                        System.out.println("Creation avec succes");
                    }
                }

                case 0 -> {
                    System.out.println("Fermeture de programme");
                    auth.logout();
                    log = false;

                }
                default -> {
                    System.out.println("choix invalid");
                }


            }
        }catch (OperationRefuseeException e){
            System.out.println(e.getMessage());
        }catch (NumberFormatException e){
            System.out.println(e.getMessage());
        }
    }
    public void menuUtilisateur(){
        System.out.println("Bienvenue "+auth.getConnecte().getEmail());
        System.out.println("--- Menu utilisateur ---");
        System.out.println("1. lister un compte");
        System.out.println("2. Historique d'un compte");
        System.out.println("0. Deconnexion") ;
        try {
            int choix = lireInt("Entrer votre choix");
            switch (choix) {
                case 1 -> {
                    System.out.println("Liste des comptes");
                    for (CompteBancaire c : compte.listerComptes()) {
                        System.out.println(c.toString());
                    }
                }

                case 2 -> {
                    System.out.println("Historique d'un compte");
                    int id = lireInt("ID : ");

                    for (Operation o : compte.historique(id)) {
                        System.out.println(o.toString());
                    }
                }

                case 0 -> {
                    System.out.println("Fermeture de programme");
                    auth.logout();
                    log = false;

                }
                default -> {
                    System.out.println("choix invalid");
                }
            }
        }catch (OperationRefuseeException e){
            throw new OperationRefuseeException(e.getMessage());
        }catch (NumberFormatException e){
            throw new NumberFormatException(e.getMessage());
    }

    }



}
