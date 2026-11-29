package controller;

import Modele.Client;
import Modele.Reservation;
import Modele.Seance;
import Modele.Tarif;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import service.ClientService;
import service.ReservationService;
import service.SeanceService;
import service.TarifService;

public class ReservationController {

    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<Seance> comboSeance;
    @FXML private ComboBox<Tarif> comboTarif;
    @FXML private Spinner<Integer> spinnerPlaces;
    @FXML private TextField txtRechercheClient;
    @FXML private DatePicker dpDateDebut;
    @FXML private DatePicker dpDateFin;

    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, Integer> colId;
    @FXML private TableColumn<Reservation, String> colClient;
    @FXML private TableColumn<Reservation, String> colFilm;
    @FXML private TableColumn<Reservation, String> colSalle;
    @FXML private TableColumn<Reservation, String> colDate;
    @FXML private TableColumn<Reservation, String> colHeure;
    @FXML private TableColumn<Reservation, Integer> colPlaces;
    @FXML private TableColumn<Reservation, String> colTarif;
    @FXML private TableColumn<Reservation, Double> colMontant;
    @FXML private TableColumn<Reservation, String> colStatut;

    @FXML private Label lblPlacesDispo;
    @FXML private Label lblMontantEstime;
    @FXML private Label lblMessage;

    private final ReservationService reservationService;
    private final ClientService clientService;
    private final SeanceService seanceService;
    private final TarifService tarifService;

    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private final ObservableList<Seance> seancesList = FXCollections.observableArrayList();
    private final ObservableList<Tarif> tarifsList = FXCollections.observableArrayList();

    public ReservationController(ReservationService reservationService,
                                  ClientService clientService,
                                  SeanceService seanceService,
                                  TarifService tarifService) {
        this.reservationService = reservationService;
        this.clientService = clientService;
        this.seanceService = seanceService;
        this.tarifService = tarifService;
    }

    @FXML
    private void initialize() {
        // Colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNomComplet"));
        colFilm.setCellValueFactory(new PropertyValueFactory<>("filmTitre"));
        colSalle.setCellValueFactory(new PropertyValueFactory<>("salleNom"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateSeance"));
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureSeance"));
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("nbPlaces"));
        colTarif.setCellValueFactory(new PropertyValueFactory<>("tarifLibelle"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        tableReservations.setItems(reservations);

        // ComboBoxes
        comboClient.setItems(clientsList);
        comboClient.setConverter(new javafx.util.StringConverter<Client>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getNomComplet(); }
            @Override public Client fromString(String s) { return null; }
        });

        comboSeance.setItems(seancesList);
        comboSeance.setConverter(new javafx.util.StringConverter<Seance>() {
            @Override public String toString(Seance s) {
                return s == null ? "" : s.getTitre() + " - Salle " + s.getIdSalle() + " - " + s.getDateSeance() + " " + s.getHeure()
                        + " (" + s.getPlacesDispo() + " place(s))";
            }
            @Override public Seance fromString(String s) { return null; }
        });

        comboTarif.setItems(tarifsList);
        comboTarif.setConverter(new javafx.util.StringConverter<Tarif>() {
            @Override public String toString(Tarif t) { return t == null ? "" : t.getLibelle() + " (" + String.format("%.2f", t.getPrixUnitaire()) + " €)"; }
            @Override public Tarif fromString(String s) { return null; }
        });

        // Spinner 1-10 places
        spinnerPlaces.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        // Listeners pour mise à jour dynamique
        comboSeance.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> majInfos());
        comboTarif.getSelectionModel().selectedItemProperty().addListener((obs, old, t) -> majInfos());
        spinnerPlaces.valueProperty().addListener((obs, old, v) -> majInfos());

        // Sélection dans le tableau
        tableReservations.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> {
            if (r != null) {
                afficherDetail(r);
            }
        });

        // Par défaut : période courante
        dpDateDebut.setValue(java.time.LocalDate.now());
        dpDateFin.setValue(java.time.LocalDate.now().plusMonths(1));

        chargerDonnees();
        chargerReservations();
    }

    private void chargerDonnees() {
        clientsList.setAll(clientService.listerClients());
        seancesList.setAll(seanceService.listerSeances());
        tarifsList.setAll(tarifService.listerTarifsActifs());
    }

    private void chargerReservations() {
        java.time.LocalDate debut = dpDateDebut.getValue();
        java.time.LocalDate fin = dpDateFin.getValue();
        if (debut != null && fin != null) {
            reservations.setAll(reservationService.listerParPeriode(debut, fin));
        } else {
            reservations.setAll(reservationService.listerReservations());
        }
        lblMessage.setText(reservations.size() + " réservation(s)");
    }

    @FXML
    private void onFiltrer() {
        chargerReservations();
    }

    @FXML
    private void onActualiser() {
        txtRechercheClient.clear();
        dpDateDebut.setValue(java.time.LocalDate.now());
        dpDateFin.setValue(java.time.LocalDate.now().plusMonths(1));
        chargerDonnees();
        chargerReservations();
        viderFormulaire();
    }

    @FXML
    private void onCreer() {
        Client client = comboClient.getValue();
        Seance seance = comboSeance.getValue();
        Tarif tarif = comboTarif.getValue();
        Integer nbPlaces = spinnerPlaces.getValue();

        if (client == null || seance == null || tarif == null || nbPlaces == null) {
            afficherErreur("Tous les champs sont obligatoires.");
            return;
        }

        // Récupérer l'ID de l'utilisateur connecté (caissier)
        int idUtilisateur = util.SessionUtilisateur.getUserId();
        if (idUtilisateur <= 0) {
            afficherErreur("Aucun utilisateur connecté.");
            return;
        }

        try {
            Reservation reservation = reservationService.creerReservation(
                    client.getId(), seance.getId(), tarif.getId(), nbPlaces, idUtilisateur);

            // Recharger les séances pour afficher les places restantes à jour
            chargerDonnees();
            chargerReservations();
            viderFormulaire();
            lblMessage.setText("Réservation créée : " + client.getNomComplet() + " - " + nbPlaces + " place(s) - " + String.format("%.2f", reservation.getMontantTotal()) + " €");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onAnnuler() {
        Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord une réservation dans le tableau.");
            return;
        }
        if (selection.isAnnulee()) {
            afficherErreur("Cette réservation est déjà annulée.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Annuler la réservation n°" + selection.getId() + " (" + selection.getNbPlaces() + " place(s)) ?\nLes places redeviendront disponibles.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            int idUtilisateur = util.SessionUtilisateur.getUserId();
            reservationService.annulerReservation(selection.getId(), idUtilisateur);
            chargerDonnees();
            chargerReservations();
            viderFormulaire();
            lblMessage.setText("Réservation annulée, places remises en stock.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onVoirBillets() {
        Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord une réservation dans le tableau.");
            return;
        }
        // TODO : ouvrir fenêtre détails billets (ou générer PDF)
        afficherErreur("Fonctionnalité 'Voir billets' à implémenter (génération PDF).");
    }

    private void majInfos() {
        Seance seance = comboSeance.getValue();
        Tarif tarif = comboTarif.getValue();
        Integer nbPlaces = spinnerPlaces.getValue();

        if (seance != null) {
            lblPlacesDispo.setText("Places disponibles : " + seance.getPlacesDispo());
        } else {
            lblPlacesDispo.setText("");
        }

        if (tarif != null && nbPlaces != null) {
            double montant = tarif.getPrixUnitaire() * nbPlaces;
            lblMontantEstime.setText("Montant estimé : " + String.format("%.2f", montant) + " €");
        } else {
            lblMontantEstime.setText("");
        }
    }

    private void afficherDetail(Reservation r) {
        comboClient.setValue(clientsList.stream().filter(c -> c.getId() == r.getIdClient()).findFirst().orElse(null));
        comboSeance.setValue(seancesList.stream().filter(s -> s.getId() == r.getIdSeance()).findFirst().orElse(null));
        comboTarif.setValue(tarifsList.stream().filter(t -> t.getId() == r.getIdTarif()).findFirst().orElse(null));
        spinnerPlaces.getValueFactory().setValue(r.getNbPlaces());
        majInfos();
    }
    @FXML
    private void onVider() {
        viderFormulaire();
    }
    private void viderFormulaire() {
        comboClient.setValue(null);
        comboSeance.setValue(null);
        comboTarif.setValue(null);
        spinnerPlaces.getValueFactory().setValue(1);
        tableReservations.getSelectionModel().clearSelection();
        lblPlacesDispo.setText("");
        lblMontantEstime.setText("");
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}