package Buisiness;

import Config.DbConnection;
import DBException.CompteIntrouvableException;
import DBException.OperationRefuseeException;
import Dao.CompteDao;
import Dao.CompteRepository;
import Dao.OperationDao;
import Dao.OperationRepository;
import entities.CompteBancaire;
import entities.Operation;
import entities.TypeOperation;

import java.util.ArrayList;
import java.util.Optional;

public class CompteService {
    CompteRepository comptes ;
    OperationRepository operations ;
    public CompteService(CompteDao compte,OperationDao operations){
        this.comptes=compte;
        this.operations=operations;
    }


    public CompteBancaire ouvrir(String titulaire , double solde){
        if (solde < 0) {
            System.out.println("Overture refusee : solde initial negatif.");
            return null;
        }
        CompteBancaire c = new CompteBancaire(titulaire, solde);
        DbConnection.commit(()-> {
            comptes.save(c);
            operations.save(new Operation(c.getId(), TypeOperation.Depot, c.getSolde()));
        });
        return c;
    }

    public CompteBancaire consulter(int id){
            return comptes.findById(id).orElseThrow(() ->new CompteIntrouvableException("Compte introuvable " +id));
    }

    public ArrayList<CompteBancaire> listeCompte(){
        return comptes.findAll();
    }
    public boolean deposer(int id, double montant){
        CompteBancaire c = consulter(id);
        if (!c.deposer(montant)) {
            return  false;
        }
        DbConnection.commit(()->
        {

            comptes.save(c);
            operations.save(new Operation(c.getId(), TypeOperation.Depot, montant));

        });
        return true;
    }

    public boolean retirer(int id, double montant){
            CompteBancaire c = consulter(id);
            if (!c.retirer(montant)) {
                return false;
            }
            DbConnection.commit(() -> {
                comptes.save(c);
                operations.save(new Operation(c.getId(), TypeOperation.Retrait, montant));
            });

        return true;
    }
    public ArrayList<CompteBancaire> listerComptes(){
        return comptes.findAll();
    }

    public boolean virement(int id_src , int id_dest , double montant){
        CompteBancaire c_src = consulter(id_src);
        CompteBancaire c_dest = consulter(id_dest);
        if(!c_src.retirer(montant)||!c_dest.deposer(montant)){
            return false;
        }
        DbConnection.commit(()-> {
            comptes.save(c_src);
            comptes.save(c_dest);
            operations.save(new Operation(c_dest.getId(), TypeOperation.Virement_recu, montant));
            operations.save(new Operation(c_src.getId(), TypeOperation.Virement_Emis, montant));
        });
        return true;
    }

    public ArrayList<Operation> historique(int id){
        consulter(id);
        return operations.findByCompte(id);
    }


}
