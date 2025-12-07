package com.budget.controller;

import com.budget.DATABASE;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class formulaireobjectifcontroller implements Initializable {

    @FXML private CheckBox checkEpargne;
    @FXML private CheckBox checkInvestissement;
    @FXML private CheckBox checkDette;
    @FXML private TextField fieldNom;
    @FXML private TextField fieldMontantCible;
    @FXML private DatePicker dateCible;
    @FXML private VBox panelEpargne;
    @FXML private VBox panelDette;
    @FXML private VBox panelInvestissement;
    @FXML private TextField fieldTauxEpargne;
    @FXML private TextField fieldCreancier;
    @FXML private TextField fieldTauxInteret;
    @FXML private ComboBox<String> comboTypeInvestissement;
    @FXML private TextField fieldRendement;
    @FXML private Button btnValider;
    @FXML private Button btnAnnuler;

    private boolean valide = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Initialisation du contrôleur formulaire objectif...");


        if (comboTypeInvestissement != null) {
            comboTypeInvestissement.getItems().addAll(
                    "Actions", "Obligations", "Immobilier", "Cryptomonnaie", "Autre"
            );
        }


        setupCheckboxListeners();

        if (btnValider != null) {
            btnValider.setOnAction(e -> validerEtFermer());
        }

        if (btnAnnuler != null) {
            btnAnnuler.setOnAction(e -> annuler());
        }


        setupValidation();
    }

    private void setupValidation() {

        addNumericValidation(fieldMontantCible);
        addNumericValidation(fieldTauxEpargne);
        addNumericValidation(fieldTauxInteret);
        addNumericValidation(fieldRendement);
    }

    private void addNumericValidation(TextField field) {
        if (field != null) {
            field.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*(\\.\\d*)?")) {
                    field.setText(oldValue);
                }
            });
        }
    }

    private void setupCheckboxListeners() {
        if (checkEpargne != null) {
            checkEpargne.setOnAction(e -> {
                if (panelEpargne != null) panelEpargne.setVisible(checkEpargne.isSelected());
                if (checkEpargne.isSelected()) {
                    if (checkInvestissement != null) checkInvestissement.setSelected(false);
                    if (checkDette != null) checkDette.setSelected(false);
                }
            });
        }

        if (checkInvestissement != null) {
            checkInvestissement.setOnAction(e -> {
                if (panelInvestissement != null) panelInvestissement.setVisible(checkInvestissement.isSelected());
                if (checkInvestissement.isSelected()) {
                    if (checkEpargne != null) checkEpargne.setSelected(false);
                    if (checkDette != null) checkDette.setSelected(false);
                }
            });
        }

        if (checkDette != null) {
            checkDette.setOnAction(e -> {
                if (panelDette != null) panelDette.setVisible(checkDette.isSelected());
                if (checkDette.isSelected()) {
                    if (checkEpargne != null) checkEpargne.setSelected(false);
                    if (checkInvestissement != null) checkInvestissement.setSelected(false);
                }
            });
        }
    }

    @FXML
    private void validerEtFermer() {
        if (validerFormulaire()) {
            try {

                String nom = fieldNom.getText();
                double montant = Double.parseDouble(fieldMontantCible.getText());
                String date = dateCible.getValue() != null ? dateCible.getValue().toString() : null;


                String type = "";
                String details = "";
                Double tauxEpargne = null;
                String creancier = null;
                Double tauxInteret = null;
                String typeInvestissement = null;
                Double rendement = null;

                if (checkEpargne.isSelected()) {
                    type = "Épargne";
                    tauxEpargne = Double.parseDouble(fieldTauxEpargne.getText());
                    details = "Taux d'épargne: " + tauxEpargne + "%";
                } else if (checkDette.isSelected()) {
                    type = "Dette";
                    creancier = fieldCreancier.getText();
                    tauxInteret = Double.parseDouble(fieldTauxInteret.getText());
                    details = "Créancier: " + creancier + ", Taux d'intérêt: " + tauxInteret + "%";
                } else if (checkInvestissement.isSelected()) {
                    type = "Investissement";
                    typeInvestissement = comboTypeInvestissement.getValue();
                    rendement = Double.parseDouble(fieldRendement.getText());
                    details = "Type: " + typeInvestissement + ", Rendement attendu: " + rendement + "%";
                }


                DATABASE.ajouterObjectifComplet(
                        nom, montant, type, date, details,
                        tauxEpargne, creancier, tauxInteret, typeInvestissement, rendement
                );


                System.out.println("=== OBJECTIF CRÉÉ ===");
                System.out.println("Nom: " + nom);
                System.out.println("Montant: " + montant + "DT");
                System.out.println("Date: " + date);
                System.out.println("Type: " + type);
                System.out.println("Détails: " + details);

                valide = true;


                Stage stage = (Stage) btnValider.getScene().getWindow();
                stage.close();

            } catch (Exception e) {
                showAlert("Erreur", "Erreur lors de l'ajout : " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void annuler() {
        valide = false;
        Stage stage = (Stage) btnAnnuler.getScene().getWindow();
        stage.close();
    }

    private boolean validerFormulaire() {

        if (fieldNom.getText() == null || fieldNom.getText().trim().isEmpty()) {
            showAlert("Erreur", "Veuillez saisir un nom pour l'objectif.");
            return false;
        }

        try {
            double montant = Double.parseDouble(fieldMontantCible.getText());
            if (montant <= 0) {
                showAlert("Erreur", "Le montant doit être positif.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Montant invalide. Veuillez saisir un nombre.");
            return false;
        }

        if (dateCible.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner une date cible.");
            return false;
        }


        if (checkEpargne.isSelected()) {
            if (!validerChampNumerique(fieldTauxEpargne, "taux d'épargne")) {
                return false;
            }
        } else if (checkDette.isSelected()) {
            if (fieldCreancier.getText().trim().isEmpty()) {
                showAlert("Erreur", "Veuillez saisir le créancier.");
                return false;
            }
            if (!validerChampNumerique(fieldTauxInteret, "taux d'intérêt")) {
                return false;
            }
        } else if (checkInvestissement.isSelected()) {
            if (comboTypeInvestissement.getValue() == null) {
                showAlert("Erreur", "Veuillez sélectionner un type d'investissement.");
                return false;
            }
            if (!validerChampNumerique(fieldRendement, "rendement attendu")) {
                return false;
            }
        } else {
            showAlert("Erreur", "Veuillez sélectionner un type d'objectif.");
            return false;
        }

        return true;
    }

    private boolean validerChampNumerique(TextField champ, String nomChamp) {
        if (champ.getText().trim().isEmpty()) {
            showAlert("Erreur", "Veuillez saisir le " + nomChamp + ".");
            return false;
        }

        try {
            double valeur = Double.parseDouble(champ.getText());
            if (valeur < 0) {
                showAlert("Erreur", "Le " + nomChamp + " ne peut pas être négatif.");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Veuillez saisir un nombre valide pour le " + nomChamp + ".");
            return false;
        }
    }

    public boolean isValide() {
        return valide;
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}