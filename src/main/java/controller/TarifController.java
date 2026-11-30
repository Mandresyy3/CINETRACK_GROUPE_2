package controller;

import Modele.Tarif;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import service.TarifService;

public class TarifController {

    @FXML private TextField txtCode;
    @FXML private TextField txtLibelle;
    @FXML private TextField txtPrix;
    @FXML private CheckBox chkActif;

    @FXML private TableView<Tarif> tableTarifs;
    @FXML private TableColumn<Tarif, Integer> colId;
    @FXML private TableColumn<Tarif, String> colCode;
    @FXML private TableColumn<Tarif, String> colLibelle;
    @FXML private TableColumn<Tarif, Double> colPrix;
    @FXML private TableColumn<Tarif, Boolean> colActif;

    @FXML private Label lblMessage;

    private final TarifService tarifService;
    private final ObservableList<Tarif> tarifs = FXCollections.observableArrayList();

    public TarifController(TarifService tarifService) {
        this.tarifService = tarifService;
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));

        tableTarifs.setItems(tarifs);

        tableTarifs.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, tarif) -> {
                    if (tarif != null) {
                        remplirFormulaire(tarif);
                    }
                });

        chargerTarifs();
    }

    private void chargerTarifs() {
        tarifs.setAll(tarifService.listerTarifs());
        lblMessage.setText(tarifs.size() + " tarif(s)");
    }

    @FXML
    private void onActualiser() {
        chargerTarifs();
        viderFormulaire();
    }

    @FXML
    private void onAjouter() {
        Tarif tarif = lireFormulaire();
        if (tarif == null) return;

        try {
            tarifService.ajouterTarif(tarif);
            chargerTarifs();
            viderFormulaire();
            lblMessage.setText("Tarif ajouté : " + tarif.getLibelle());
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        Tarif selection = tableTarifs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un tarif dans le tableau.");
            return;
        }
        Tarif tarif = lireFormulaire();
        if (tarif == null) return;
        tarif.setId(selection.getId());

        try {
            tarifService.modifierTarif(tarif);
            chargerTarifs();
            viderFormulaire();
            lblMessage.setText("Tarif modifié : " + tarif.getLibelle());
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Tarif selection = tableTarifs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un tarif dans le tableau.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le tarif « " + selection.getLibelle() + " » ?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            tarifService.supprimerTarif(selection.getId());
            chargerTarifs();
            viderFormulaire();
            lblMessage.setText("Tarif supprimé.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        viderFormulaire();
    }

    private Tarif lireFormulaire() {
        String code = txtCode.getText().trim().toUpperCase();
        String libelle = txtLibelle.getText().trim();
        String prixTexte = txtPrix.getText().trim().replace(',', '.');
        boolean actif = chkActif.isSelected();

        if (code.isEmpty() || libelle.isEmpty() || prixTexte.isEmpty()) {
            afficherErreur("Code, libellé et prix sont obligatoires.");
            return null;
        }

        double prix;
        try {
            prix = Double.parseDouble(prixTexte);
        } catch (NumberFormatException e) {
            afficherErreur("Le prix doit être un nombre.");
            return null;
        }

        if (prix < 0) {
            afficherErreur("Le prix doit être positif ou nul.");
            return null;
        }

        return new Tarif(code, libelle, prix, actif);
    }

    private void remplirFormulaire(Tarif tarif) {
        txtCode.setText(tarif.getCode());
        txtLibelle.setText(tarif.getLibelle());
        txtPrix.setText(String.valueOf(tarif.getPrixUnitaire()));
        chkActif.setSelected(tarif.isActif());
    }

    private void viderFormulaire() {
        txtCode.clear();
        txtLibelle.clear();
        txtPrix.clear();
        chkActif.setSelected(true);
        tableTarifs.getSelectionModel().clearSelection();
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}