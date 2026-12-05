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
    @FXML private Tab tabStatistiques;                       // GESTIONNAIRE

    private Runnable onDeconnexion;

    /** Action à exécuter à la déconnexion (fournie par MainApp : retour à l'écran de connexion). */
    public void setOnDeconnexion(Runnable action) {
        this.onDeconnexion = action;
    }

    @FXML
    private void initialize() {
        // Seul l'administrateur voit les écrans d'administration (Salles, Utilisateurs, Historique)
        // Les écrans billetterie (Clients, Tarifs, Réservations, Avis) sont visibles par tous les connectés
        if (!SessionUtilisateur.isAdmin()) {
            tabPane.getTabs().removeAll(tabSalles, tabUtilisateurs, tabHistorique);
        }
        // GESTIONNAIRE : seul le gestionnaire voit l'écran des statistiques
        if (!SessionUtilisateur.isGestionnaire()) {
            tabPane.getTabs().remove(tabStatistiques);
        }
    }

    /** À relier à un bouton « Déconnexion » avec onAction="#onDeconnexion" si votre FXML en a un. */
    @FXML
    private void onDeconnexion() {
        SessionUtilisateur.fermerSession();
        if (onDeconnexion != null) {
            onDeconnexion.run();
        }
    }
}