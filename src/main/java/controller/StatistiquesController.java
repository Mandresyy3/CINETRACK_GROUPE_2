package controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import Modele.Granularite;
import Modele.StatChiffreAffaires;
import Modele.StatFilm;
import Modele.StatOccupation;
import exceptions.MetierException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import service.StatistiquesService;
import util.SessionUtilisateur;

public class StatistiquesController {

    private static final DateTimeFormatter FORMAT_JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_MOIS = DateTimeFormatter.ofPattern("MM/yyyy");

    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private ComboBox<Granularite> comboGranularite;

    @FXML private TableView<StatFilm> tableFilms;
    @FXML private TableColumn<StatFilm, String> colFilmTitre;
    @FXML private TableColumn<StatFilm, Integer> colFilmReservations;
    @FXML private TableColumn<StatFilm, Integer> colFilmPlaces;

    @FXML private TableView<StatOccupation> tableSeances;
    @FXML private TableColumn<StatOccupation, String> colSeanceLibelle;
    @FXML private TableColumn<StatOccupation, Integer> colSeanceCapacite;
    @FXML private TableColumn<StatOccupation, Integer> colSeanceVendues;
    @FXML private TableColumn<StatOccupation, String> colSeanceTaux;

    @FXML private TableView<StatOccupation> tableSalles;
    @FXML private TableColumn<StatOccupation, String> colSalleLibelle;
    @FXML private TableColumn<StatOccupation, Integer> colSalleCapacite;
    @FXML private TableColumn<StatOccupation, Integer> colSalleVendues;
    @FXML private TableColumn<StatOccupation, String> colSalleTaux;

    @FXML private TableView<StatChiffreAffaires> tableCA;
    @FXML private TableColumn<StatChiffreAffaires, String> colCAPeriode;
    @FXML private TableColumn<StatChiffreAffaires, Integer> colCAReservations;
    @FXML private TableColumn<StatChiffreAffaires, Integer> colCAPlaces;
    @FXML private TableColumn<StatChiffreAffaires, String> colCAMontant;
    @FXML private Label lblTotalCA;

    @FXML private Label lblMessage;
    @FXML private Label lblErreur;

    private final StatistiquesService statistiquesService;
    private final ObservableList<StatFilm> films = FXCollections.observableArrayList();
    private final ObservableList<StatOccupation> seances = FXCollections.observableArrayList();
    private final ObservableList<StatOccupation> salles = FXCollections.observableArrayList();
    private final ObservableList<StatChiffreAffaires> chiffres = FXCollections.observableArrayList();

    // Injection par constructeur : Main fabrique le contrôleur avec son Service
    public StatistiquesController(StatistiquesService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    @FXML
    private void initialize() {
        // Films les plus réservés
        colFilmTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colFilmReservations.setCellValueFactory(new PropertyValueFactory<>("nbReservations"));
        colFilmPlaces.setCellValueFactory(new PropertyValueFactory<>("nbPlaces"));
        tableFilms.setItems(films);

        // Taux d'occupation (même modèle pour les deux tableaux)
        configurerOccupation(tableSeances, seances, colSeanceLibelle, colSeanceCapacite, colSeanceVendues, colSeanceTaux);
        configurerOccupation(tableSalles, salles, colSalleLibelle, colSalleCapacite, colSalleVendues, colSalleTaux);

        // Chiffre d'affaires
        colCAPeriode.setCellValueFactory(cellule -> new SimpleStringProperty(
                libellePeriode(cellule.getValue().getDebut())));
        colCAReservations.setCellValueFactory(new PropertyValueFactory<>("nbReservations"));
        colCAPlaces.setCellValueFactory(new PropertyValueFactory<>("nbPlaces"));
        colCAMontant.setCellValueFactory(cellule -> new SimpleStringProperty(
                String.format("%.2f €", cellule.getValue().getMontant())));
        tableCA.setItems(chiffres);

        // Valeurs par défaut : un mois avant et un mois après aujourd'hui
        dateDebut.setValue(LocalDate.now().minusMonths(1));
        dateFin.setValue(LocalDate.now().plusMonths(1));
        comboGranularite.setItems(FXCollections.observableArrayList(Granularite.values()));
        comboGranularite.setValue(Granularite.JOUR);
        // Listener ajouté APRÈS setValue : changer le regroupement recharge le chiffre d'affaires
        comboGranularite.valueProperty().addListener(
                (observable, ancien, nouveau) -> executer(this::chargerChiffreAffaires));

        // Le FXML de tous les onglets est chargé même quand l'onglet sera retiré (voir MainController) :
        // on ne lit les statistiques que pour un gestionnaire.
        if (SessionUtilisateur.isGestionnaire()) {
            executer(this::charger);
        }
    }

    @FXML
    private void onActualiser() {
        executer(this::charger);
    }

    private void configurerOccupation(TableView<StatOccupation> table, ObservableList<StatOccupation> donnees,
                                      TableColumn<StatOccupation, String> colLibelle,
                                      TableColumn<StatOccupation, Integer> colCapacite,
                                      TableColumn<StatOccupation, Integer> colVendues,
                                      TableColumn<StatOccupation, String> colTaux) {
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
        colVendues.setCellValueFactory(new PropertyValueFactory<>("placesVendues"));
        colTaux.setCellValueFactory(cellule -> new SimpleStringProperty(
                String.format("%.1f %%", cellule.getValue().getTaux())));
        table.setItems(donnees);
    }

    /** Exécute un chargement et affiche le message de la MetierException (accès refusé, période invalide, base...). */
    private void executer(Runnable chargement) {
        lblErreur.setText("");
        try {
            chargement.run();
        } catch (MetierException e) {
            lblErreur.setText(e.getMessage());
        }
    }

    private void charger() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        films.setAll(statistiquesService.filmsLesPlusReserves(debut, fin));
        seances.setAll(statistiquesService.occupationParSeance(debut, fin));
        salles.setAll(statistiquesService.occupationParSalle(debut, fin));
        chargerChiffreAffaires();

        lblMessage.setText("Statistiques du " + debut.format(FORMAT_JOUR) + " au " + fin.format(FORMAT_JOUR));
    }

    private void chargerChiffreAffaires() {
        List<StatChiffreAffaires> lignes = statistiquesService.chiffreAffaires(
                dateDebut.getValue(), dateFin.getValue(), comboGranularite.getValue());
        chiffres.setAll(lignes);

        BigDecimal total = lignes.stream()
                .map(StatChiffreAffaires::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotalCA.setText(String.format("Total sur la période : %.2f €", total));
    }

    /** 03/12/2026 pour un jour, « Semaine du 30/11/2026 » pour une semaine, 12/2026 pour un mois. */
    private String libellePeriode(LocalDate debut) {
        return switch (comboGranularite.getValue()) {
            case SEMAINE -> "Semaine du " + debut.format(FORMAT_JOUR);
            case MOIS -> debut.format(FORMAT_MOIS);
            default -> debut.format(FORMAT_JOUR);
        };
    }
}