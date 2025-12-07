package com.budget.GestionnaireDeBudgetPersonnel;

import com.budget.GestionnaireDeBudgetPersonnel.Utilisateur.Familleutilisateur;
import com.budget.GestionnaireDeBudgetPersonnel.Utilisateur.Utilisateur;


public class GestionnaireDeBudgetPersonnel  {

    private Utilisateur utilisateurCourant;
    private Familleutilisateur familleCourante;
    public void deconnecter() {
        this.utilisateurCourant = null;
        this.familleCourante = null;

    }

    public Utilisateur getUtilisateurCourant() {
        return utilisateurCourant;
    }

    public void setUtilisateurCourant(Utilisateur utilisateurCourant) {
        this.utilisateurCourant = utilisateurCourant;
    }

    public Familleutilisateur getFamilleCourante() {
        return familleCourante;
    }

    public void setFamilleCourante(Familleutilisateur familleCourante) {
        this.familleCourante = familleCourante;
    }


    public boolean estAdministrateur() {
        return utilisateurCourant != null && "ADMIN".equals(utilisateurCourant.getRole());
    }

}






