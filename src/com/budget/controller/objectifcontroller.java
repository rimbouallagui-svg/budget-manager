package com.budget.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;

public class objectifcontroller {

    @FXML
    private TableView<?> tableEpargne;
    @FXML
    private TableView<?> tableDettes;
    @FXML
    private TableView<?> tableInvestissements;

    @FXML
    private void initialize() {
        System.out.println("ObjectifsContr : interface chargée !");

        // Connecter à la base de données
        try {
            com.budget.DATABASE.connecter();
            System.out.println("Base de données connectée");
        } catch (Exception e) {
            System.err.println("Erreur connexion BD: " + e.getMessage());
        }
    }

    @FXML
    private void ajouterObjectif() {
        try {
            System.out.println("Ouverture formulaire objectif...");


            URL fxmlUrl = getClass().getResource("/formulaireobjectif.fxml");

            if (fxmlUrl == null) {
                fxmlUrl = getClass().getResource("formulaireobjectif.fxml");
            }

            if (fxmlUrl == null) {
                System.err.println("Fichier non trouvé !");
                afficherFormulaireSimple();
                return;
            }

            System.out.println(" Fichier trouvé: " + fxmlUrl);


            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();


            Stage stage = new Stage();
            stage.setTitle("Créer un nouvel objectif");
            stage.setScene(new Scene(root, 500, 600));
            stage.showAndWait(); // Attendre la fermeture


            formulaireobjectifcontroller formulaireController = loader.getController();
            if (formulaireController.isValide()) {
                System.out.println("Objectif créé avec succès !");


                rafraichirTables();


                com.budget.DATABASE.voirObjectifs();


                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Succès");
                success.setHeaderText(null);
                success.setContentText("Objectif ajouté ");
                success.showAndWait();
            }

        } catch (Exception e) {
            System.err.println("ERREUR: " + e.getMessage());
            e.printStackTrace();
            afficherFormulaireSimple();
        }
    }

    private void afficherFormulaireSimple() {
        try {
            Stage stage = new Stage();
            stage.setTitle("Nouvel Objectif (version simple)");

            VBox vbox = new VBox(15);
            vbox.setStyle("-fx-padding: 30px;");

            Label titre = new Label("Nouvel Objectif");
            titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            TextField txtNom = new TextField();
            txtNom.setPromptText("Nom de l'objectif");

            TextField txtMontant = new TextField();
            txtMontant.setPromptText("Montant (€)");

            DatePicker datePicker = new DatePicker();
            datePicker.setPromptText("Date butoir");

            ComboBox<String> comboType = new ComboBox<>();
            comboType.getItems().addAll("Épargne", "Dette", "Investissement");
            comboType.setValue("Épargne");

            Button btnValider = new Button("Créer");
            btnValider.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

            Button btnAnnuler = new Button("Annuler");

            btnValider.setOnAction(e -> {
                if (!txtNom.getText().trim().isEmpty() && !txtMontant.getText().trim().isEmpty()) {
                    try {
                        // Insérer dans la base de données
                        String details = "Type: " + comboType.getValue();
                        String date = datePicker.getValue() != null ? datePicker.getValue().toString() : null;

                        com.budget.DATABASE.ajouterObjectif(
                                txtNom.getText(),
                                Double.parseDouble(txtMontant.getText()),
                                comboType.getValue(),
                                date,
                                details
                        );

                        System.out.println("Objectif créé:");
                        System.out.println("  Nom: " + txtNom.getText());
                        System.out.println("  Montant: " + txtMontant.getText());
                        System.out.println("  Type: " + comboType.getValue());


                        rafraichirTables();


                        com.budget.DATABASE.voirObjectifs();

                        stage.close();

                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Erreur: " + ex.getMessage()).showAndWait();
                    }
                } else {
                    new Alert(Alert.AlertType.WARNING, "Veuillez remplir tous les champs").showAndWait();
                }
            });

            btnAnnuler.setOnAction(e -> stage.close());

            vbox.getChildren().addAll(titre, txtNom, txtMontant, datePicker, comboType,
                    new HBox(10, btnValider, btnAnnuler));

            stage.setScene(new Scene(vbox, 350, 300));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierObjectif() {
        System.out.println("Modifier objectif");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText("Fonctionnalité 'Modifier' à implémenter");
        alert.showAndWait();
    }

    @FXML
    private void supprimerObjectif() {
        System.out.println("Supprimer objectif");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer l'objectif");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cet objectif ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {

                System.out.println("Objectif supprimé !");
                rafraichirTables();
            }
        });
    }

    private void rafraichirTables() {
        System.out.println("Rafraîchissement des tables...");

    }


    @FXML
    private void testerConnexion() {
        try {
            com.budget.DATABASE.connecter();
            com.budget.DATABASE.creerTables();
            com.budget.DATABASE.voirObjectifs();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Test Connexion");
            alert.setHeaderText(null);
            alert.setContentText("Base de données connectée et tables créées !");
            alert.showAndWait();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur de connexion: " + e.getMessage());
            alert.showAndWait();
        }
    }
}