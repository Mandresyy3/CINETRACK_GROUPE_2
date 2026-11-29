package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import util.SessionUtilisateur;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Tab tabSalles;
    @FXML private Tab tabUtilisateurs;
    @FXML private Tab tabHistorique;

    @FXML
    private void initialize() {
        // Seul l'administrateur voit les écrans d'administration (Salles, Utilisateurs, Historique)
        // Les écrans billetterie (Clients, Tarifs, Réservations, Avis) sont visibles par tous les connectés
        if (!SessionUtilisateur.isAdmin()) {
            tabPane.getTabs().removeAll(tabSalles, tabUtilisateurs, tabHistorique);
        }
    }
}