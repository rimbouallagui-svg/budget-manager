package com.budget.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class vueprincipalcontroller {


    @FXML private Label labelSolde;
    @FXML private Label labelRevenus;
    @FXML private Label labelDepenses;
    @FXML private Label labelEconomies;
    @FXML private Label labelStatus;


    @FXML private PieChart chartDepenses;

    @FXML private TableView<Objectif> tableObjectifs;
    @FXML private TableColumn<Objectif, String> colNomObjectif;
    @FXML private TableColumn<Objectif, Double> colMontantObjectif;
    @FXML private TableColumn<Objectif, String> colProgression;
    @FXML private TableColumn<Objectif, String> colDateCible;
    @FXML private TableColumn<Objectif, String> colActions;

    @FXML private TableView<Transaction> tableTransactions;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colDescription;
    @FXML private TableColumn<Transaction, String> colCategorie;
    @FXML private TableColumn<Transaction, Double> colMontant;


    private ObservableList<Objectif> objectifsList;
    private ObservableList<Transaction> transactionsList;

    @FXML
    public void initialize() {
        System.out.println(" Contrôleur initialisé !");


        setupData();


        setupTables();


        updateDisplay();
    }

    private void setupData() {

        labelStatus.setText("Connecté en tant que: Administrateur");


        objectifsList = FXCollections.observableArrayList();
        transactionsList = FXCollections.observableArrayList();

        addDemoData();
    }

    private void setupTables() {

        colNomObjectif.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colMontantObjectif.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colProgression.setCellValueFactory(new PropertyValueFactory<>("progression"));
        colDateCible.setCellValueFactory(new PropertyValueFactory<>("dateCible"));
        colActions.setCellValueFactory(new PropertyValueFactory<>("actions"));

        // Configurer table Transactions
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));

        // Lier les données aux tables
        tableObjectifs.setItems(objectifsList);
        tableTransactions.setItems(transactionsList);
    }

    private void addDemoData() {

        objectifsList.add(new Objectif("Vacances", 2000.0, "50%", "15/06/2024", "Modifier"));
        objectifsList.add(new Objectif("Voiture", 15000.0, "30%", "31/12/2024", "Modifier"));
        objectifsList.add(new Objectif("Épargne", 5000.0, "70%", "30/09/2024", "Modifier"));


        transactionsList.add(new Transaction("10/03/2024", "Salaire", "Revenu", 2500.0));
        transactionsList.add(new Transaction("12/03/2024", "Loyer", "Logement", -750.0));
        transactionsList.add(new Transaction("15/03/2024", "Courses", "Alimentation", -120.0));
        transactionsList.add(new Transaction("18/03/2024", "Essence", "Transport", -60.0));
        transactionsList.add(new Transaction("20/03/2024", "Restaurant", "Loisirs", -45.0));
    }

    private void updateDisplay() {

        double revenus = calculerRevenus();
        double depenses = calculerDepenses();
        double solde = revenus - depenses;
        double economies = solde * 0.2;


        labelSolde.setText(String.format("%.2f ", solde));
        labelRevenus.setText(String.format("%.2f ", revenus));
        labelDepenses.setText(String.format("%.2f ", depenses));
        labelEconomies.setText(String.format("%.2f ", economies));


        updateChart();
    }

    private double calculerRevenus() {
        return transactionsList.stream()
                .filter(t -> t.montant > 0)
                .mapToDouble(t -> t.montant)
                .sum();
    }

    private double calculerDepenses() {
        return Math.abs(transactionsList.stream()
                .filter(t -> t.montant < 0)
                .mapToDouble(t -> t.montant)
                .sum());
    }

    private void updateChart() {
        chartDepenses.getData().clear();


        double alimentation = calculerDepensesCategorie("Alimentation");
        double logement = calculerDepensesCategorie("Logement");
        double transport = calculerDepensesCategorie("Transport");
        double loisirs = calculerDepensesCategorie("Loisirs");


        chartDepenses.getData().add(new PieChart.Data("Alimentation", alimentation));
        chartDepenses.getData().add(new PieChart.Data("Logement", logement));
        chartDepenses.getData().add(new PieChart.Data("Transport", transport));
        chartDepenses.getData().add(new PieChart.Data("Loisirs", loisirs));
    }

    private double calculerDepensesCategorie(String categorie) {
        return Math.abs(transactionsList.stream()
                .filter(t -> t.categorie.equals(categorie) && t.montant < 0)
                .mapToDouble(t -> t.montant)
                .sum());
    }



    @FXML
    private void afficherDashboard() {
        System.out.println(" Actualisation tableau de bord");
        updateDisplay();
    }

    @FXML
    private void afficherTransactions() {
        System.out.println(" Affichage transactions");
        showAlert("Transactions", "Liste des transactions");
    }

    @FXML
    private void afficherObjectifs() {
        System.out.println(" Affichage objectifs");
        showAlert("Objectifs", "Liste des objectifs");
    }

    @FXML
    private void afficherFamille() {
        System.out.println(" Budget familial");
        showAlert("Budget familial", "Gestion du budget familial");
    }

    @FXML
    private void afficherRapports() {
        System.out.println(" Rapports");
        showAlert("Rapports", "Génération de rapports");
    }

    @FXML
    private void afficherProfil() {
        System.out.println(" Profil");
        showAlert("Profil", "Modification du profil");
    }

    @FXML
    private void ajouterObjectif() {
        System.out.println(" Ajout d'un objectif");
        showAlert("Nouvel objectif", "Formulaire d'ajout d'objectif");
    }

    @FXML
    private void deconnecter() {
        System.out.println(" Déconnexion");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir vous déconnecter ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                labelStatus.setText("Déconnecté");
                System.out.println(" Utilisateur déconnecté");
            }
        });
    }

    @FXML
    private void quitterApplication() {
        System.out.println(" Fermeture application");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir quitter l'application ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                System.exit(0);
            }
        });
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



    public static class Objectif {
        private String nom;
        private Double montant;
        private String progression;
        private String dateCible;
        private String actions;

        public Objectif(String nom, Double montant, String progression, String dateCible, String actions) {
            this.nom = nom;
            this.montant = montant;
            this.progression = progression;
            this.dateCible = dateCible;
            this.actions = actions;
        }


        public String getNom() { return nom; }
        public Double getMontant() { return montant; }
        public String getProgression() { return progression; }
        public String getDateCible() { return dateCible; }
        public String getActions() { return actions; }
    }
    //classe transaction interne
    public static class Transaction {
        private String date;
        private String description;
        private String categorie;
        private Double montant;

        public Transaction(String date, String description, String categorie, Double montant) {
            this.date = date;
            this.description = description;
            this.categorie = categorie;
            this.montant = montant;
        }
        public String getDate() { return date; }
        public String getDescription() { return description; }
        public String getCategorie() { return categorie; }
        public Double getMontant() { return montant; }
    }
}