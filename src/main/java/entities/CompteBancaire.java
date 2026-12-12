package entities;

import DBException.CompteIntrouvableException;

public class CompteBancaire{
    protected Integer id;
    protected String titulaire;
    protected  double solde;

    public CompteBancaire(String titulaire, double solde) {
        this.id = null;
        this.titulaire = titulaire;
        this.solde = solde;
    }
    public CompteBancaire(int id,String titulaire,double solde){
        this.id =id;
        this.titulaire=titulaire;
        this.solde=solde;
    }
    public boolean deposer(double montant){
        if(montant <=0){
            return false;

        }
        solde +=montant;

        return true;
    };

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public String getTitulaire() {
        return titulaire;
    }

    public void setTitulaire(String titulaire) {
        this.titulaire = titulaire;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean retirer(double montant){
        if(montant>solde || montant <=0){
            return false;
        }
        solde-=montant;
        return true;
    };

    public String toString(){
        return "# "+id+ " | Titulaire : "+ titulaire +" | Solde : "+solde+" DH";

    }
}
