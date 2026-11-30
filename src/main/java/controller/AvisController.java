package controller;

import Modele.Avis;
import Modele.Client;
import Modele.Film;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import service.AvisService;
import service.ClientService;
import service.FilmService;

public class AvisController {

    @FXML private ComboBox<Film> comboFilm;
    @FXML private ComboBox<Client> comboClient;
    @FXML private Spinner<Integer> spinnerNote;
    @FXML private TextArea txtCommentaire;

    @FXML private TableView<Avis> tableAvis;
    @FXML private TableColumn<Avis, Integer> colId;
    @FXML private TableColumn<Avis, String> colFilm;
    @FXML private TableColumn<Avis, String> colClient;
    @FXML private TableColumn<Avis, Integer> colNote;
    @FXML private TableColumn<Avis, String> colCommentaire;
    @FXML private TableColumn<Avis, String> colDate;

    @FXML private Label lblMoyenne;
    @FXML private Label lblNbAvis;
    @FXML private Label lblMessage;

    private final AvisService avisService;
    private final FilmService filmService;
    private final ClientService clientService;

    private final ObservableList<Avis> avisList = FXCollections.observableArrayList();
    private final ObservableList<Film> filmsList = FXCollections.observableArrayList();
    private final ObservableList<Client> clientsList = FXCollections.observableArrayList();

    public AvisController(AvisService avisService, FilmService filmService, ClientService clientService) {
        this.avisService = avisService;
        this.filmService = filmService;
        this.clientService = clientService;
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFilm.setCellValueFactory(new PropertyValueFactory<>("filmTitre"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNomComplet"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        colCommentaire.setCellValueFactory(new PropertyValueFactory<>("commentaire"));
        colDate.setCellValueFactory(cell -> {
            Avis a = cell.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    a.getDateAvis() != null ? a.getDateAvis().toLocalDateTime().toLocalDate().toString() : "");
        });

        tableAvis.setItems(avisList);

        comboFilm.setItems(filmsList);
        comboFilm.setConverter(new javafx.util.StringConverter<Film>() {
            @Override public String toString(Film f) { return f == null ? "" : f.getTitre(); }
            @Override public Film fromString(String s) { return null; }
        });

        comboClient.setItems(clientsList);
        comboClient.setConverter(new javafx.util.StringConverter<Client>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getNomComplet(); }
            @Override public Client fromString(String s) { return null; }
        });

        spinnerNote.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));

        // Filtrer avis par film sélectionné
        comboFilm.getSelectionModel().selectedItemProperty().addListener((obs, old, film) -> {
            if (film != null) {
                chargerAvisFilm(film.getIdFilm());
                majStatsFilm(film.getIdFilm());
            } else {
                avisList.clear();
                lblMoyenne.setText("Note moyenne : —");
                lblNbAvis.setText("Avis : 0");
            }
        });

        tableAvis.getSelectionModel().selectedItemProperty().addListener((obs, old, avis) -> {
            if (avis != null) {
                remplirFormulaire(avis);
            }
        });

        chargerDonnees();
    }

    private void chargerDonnees() {
        filmsList.setAll(filmService.listerFilms());
        clientsList.setAll(clientService.listerClients());
    }

    private void chargerAvisFilm(int idFilm) {
        avisList.setAll(avisService.listerAvisFilm(idFilm));
    }

    private void majStatsFilm(int idFilm) {
        double moyenne = avisService.getNoteMoyenneFilm(idFilm);
        int nb = avisService.getNbAvisFilm(idFilm);
        lblMoyenne.setText(nb > 0 ? String.format("Note moyenne : %.1f / 5", moyenne) : "Note moyenne : —");
        lblNbAvis.setText("Avis : " + nb);
    }

    @FXML
    private void onActualiser() {
        comboFilm.setValue(null);
        comboClient.setValue(null);
        spinnerNote.getValueFactory().setValue(3);
        txtCommentaire.clear();
        tableAvis.getSelectionModel().clearSelection();
        lblMoyenne.setText("Note moyenne : —");
        lblNbAvis.setText("Avis : 0");
    }

    @FXML
    private void onAjouter() {
        Film film = comboFilm.getValue();
        Client client = comboClient.getValue();
        Integer note = spinnerNote.getValue();
        String commentaire = txtCommentaire.getText().trim();

        if (film == null || client == null || note == null) {
            afficherErreur("Film, client et note sont obligatoires.");
            return;
        }

        Avis avis = new Avis(film.getIdFilm(), client.getId(), note, commentaire.isEmpty() ? null : commentaire);

        try {
            avisService.ajouterAvis(avis);
            chargerAvisFilm(film.getIdFilm());
            majStatsFilm(film.getIdFilm());
            viderFormulaire();
            lblMessage.setText("Avis ajouté pour " + film.getTitre());
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        Avis selection = tableAvis.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un avis dans le tableau.");
            return;
        }

        Film film = comboFilm.getValue();
        Client client = comboClient.getValue();
        Integer note = spinnerNote.getValue();
        String commentaire = txtCommentaire.getText().trim();

        if (film == null || client == null || note == null) {
            afficherErreur("Film, client et note sont obligatoires.");
            return;
        }

        // Vérifier que l'avis sélectionné correspond au film/client du formulaire
        if (selection.getIdFilm() != film.getIdFilm() || selection.getIdClient() != client.getId()) {
            afficherErreur("Ne pas changer le film ou le client d'un avis existant.");
            return;
        }

        Avis avis = new Avis();
        avis.setId(selection.getId());
        avis.setIdFilm(film.getIdFilm());
        avis.setIdClient(client.getId());
        avis.setNote(note);
        avis.setCommentaire(commentaire.isEmpty() ? null : commentaire);

        try {
            avisService.modifierAvis(avis);
            chargerAvisFilm(film.getIdFilm());
            majStatsFilm(film.getIdFilm());
            viderFormulaire();
            lblMessage.setText("Avis modifié.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Avis selection = tableAvis.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un avis dans le tableau.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer l'avis de " + selection.getClientNomComplet() + " sur " + selection.getFilmTitre() + " ?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            avisService.supprimerAvis(selection.getIdFilm(), selection.getIdClient());
            chargerAvisFilm(selection.getIdFilm());
            majStatsFilm(selection.getIdFilm());
            viderFormulaire();
            lblMessage.setText("Avis supprimé.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void remplirFormulaire(Avis avis) {
        comboFilm.setValue(filmsList.stream().filter(f -> f.getIdFilm() == avis.getIdFilm()).findFirst().orElse(null));
        comboClient.setValue(clientsList.stream().filter(c -> c.getId() == avis.getIdClient()).findFirst().orElse(null));
        spinnerNote.getValueFactory().setValue(avis.getNote());
        txtCommentaire.setText(avis.getCommentaire() == null ? "" : avis.getCommentaire());
    }
    @FXML
    private void onVider() {
        viderFormulaire();
    }
    private void viderFormulaire() {
        comboClient.setValue(null);
        spinnerNote.getValueFactory().setValue(3);
        txtCommentaire.clear();
        tableAvis.getSelectionModel().clearSelection();
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}