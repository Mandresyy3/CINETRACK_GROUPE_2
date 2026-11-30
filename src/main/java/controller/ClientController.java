package controller;

import Modele.Client;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import service.ClientService;

public class ClientController {

    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colTelephone;

    @FXML private Label lblMessage;

    private final ClientService clientService;
    private final ObservableList<Client> clients = FXCollections.observableArrayList();

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        tableClients.setItems(clients);

        tableClients.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, client) -> {
                    if (client != null) {
                        remplirFormulaire(client);
                    }
                });

        chargerClients();
    }

    private void chargerClients() {
        clients.setAll(clientService.listerClients());
        lblMessage.setText(clients.size() + " client(s)");
    }

    @FXML
    private void onRechercher() {
        String motCle = txtRecherche.getText().trim();
        clients.setAll(clientService.rechercher(motCle));
        lblMessage.setText(clients.size() + " client(s) trouvé(s)");
    }

    @FXML
    private void onActualiser() {
        txtRecherche.clear();
        chargerClients();
        viderFormulaire();
    }

    @FXML
    private void onAjouter() {
        Client client = lireFormulaire();
        if (client == null) return;

        try {
            clientService.ajouterClient(client);
            chargerClients();
            viderFormulaire();
            lblMessage.setText("Client ajouté : " + client.getNomComplet());
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        Client selection = tableClients.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un client dans le tableau.");
            return;
        }
        Client client = lireFormulaire();
        if (client == null) return;
        client.setId(selection.getId());

        try {
            clientService.modifierClient(client);
            chargerClients();
            viderFormulaire();
            lblMessage.setText("Client modifié : " + client.getNomComplet());
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Client selection = tableClients.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Choisissez d'abord un client dans le tableau.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le client « " + selection.getNomComplet() + " » ?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            clientService.supprimerClient(selection.getId());
            chargerClients();
            viderFormulaire();
            lblMessage.setText("Client supprimé.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        viderFormulaire();
    }

    private Client lireFormulaire() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String telephone = txtTelephone.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty()) {
            afficherErreur("Nom et prénom sont obligatoires.");
            return null;
        }

        Client client = new Client(nom, prenom, email.isEmpty() ? null : email, telephone.isEmpty() ? null : telephone);
        return client;
    }

    private void remplirFormulaire(Client client) {
        txtNom.setText(client.getNom());
        txtPrenom.setText(client.getPrenom());
        txtEmail.setText(client.getEmail() == null ? "" : client.getEmail());
        txtTelephone.setText(client.getTelephone() == null ? "" : client.getTelephone());
    }

    private void viderFormulaire() {
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
        tableClients.getSelectionModel().clearSelection();
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}