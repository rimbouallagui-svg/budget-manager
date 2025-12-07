package com.budget.GestionnaireDeBudgetPersonnel.Utilisateur;

import java.util.ArrayList;
import java.util.List;

public class Familleutilisateur {
    private double budgetFamilial;
    private List<Utilisateur> membres;
    private String nomFamille;

    // Constructeurs
    public Familleutilisateur() {
        this.membres = new ArrayList<>();
        this.budgetFamilial = 0.0;
    }

    public Familleutilisateur(String nomFamille, double budgetFamilial) {
        this();
        this.nomFamille = nomFamille;
        this.budgetFamilial = budgetFamilial;
    }

    // Getters et Setters
    public double getBudgetFamilial() {
        return budgetFamilial;
    }

    public void setBudgetFamilial(double budgetFamilial) {
        if (budgetFamilial >= 0) {
            this.budgetFamilial = budgetFamilial;
        } else {
            throw new IllegalArgumentException("Le budget familial ne peut pas être négatif");
        }
    }

    public String getNomFamille() {
        return nomFamille;
    }

    public void setNomFamille(String nomFamille) {
        this.nomFamille = nomFamille;
    }

    public List<Utilisateur> getMembres() {
        return new ArrayList<>(membres); // Retourne une copie pour protéger l'encapsulation
    }

    // Méthodes pour gérer les membres
    public void ajouterMembre(Utilisateur utilisateur) {
        if (!membres.contains(utilisateur)) {
            membres.add(utilisateur);
        }
    }

    public void retirerMembre(Utilisateur utilisateur) {
        membres.remove(utilisateur);
    }

    // Méthode pour répartir équitablement le budget
    public double getBudgetParMembre() {
        if (membres.isEmpty()) {
            return 0.0;
        }
        return budgetFamilial / membres.size();
    }

    @Override
    public String toString() {
        return String.format("Famille %s - Budget: %.2f - Membres: %d",
                nomFamille, budgetFamilial, membres.size());
    }
}