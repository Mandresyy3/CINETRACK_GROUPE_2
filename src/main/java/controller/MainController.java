package controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import util.SessionUtilisateur;

/**
 * Fenêtre principale : une barre latérale (un bouton par écran) et une zone de contenu
 * qui n'affiche qu'un seul écran à la fois.
 */
public class MainController {

    @FXML private ToggleGroup nav;
    @FXML private StackPane contenu;

    // Boutons de la barre latérale
    @FXML private ToggleButton navAccueil;
    @FXML private ToggleButton navFilms;
    @FXML private ToggleButton navSalles;
    @FXML private ToggleButton navSeances;
    @FXML private ToggleButton navClients;
    @FXML private ToggleButton navTarifs;
    @FXML private ToggleButton navReservations;
    @FXML private ToggleButton navAvis;
    @FXML private ToggleButton navUtilisateurs;
    @FXML private ToggleButton navHistorique;

    // Écrans (racines des fichiers FXML inclus dans main-view.fxml)
    @FXML private Node vueAccueil;
    @FXML private Node vueFilms;
    @FXML private Node vueSalles;
    @FXML private Node vueSeances;
    @FXML private Node vueClients;
    @FXML private Node vueTarifs;
    @FXML private Node vueReservations;
    @FXML private Node vueAvis;
    @FXML private Node vueUtilisateurs;
    @FXML private Node vueHistorique;

    @FXML private Label lblUtilisateur;
    @FXML private Label lblRole;

    /** Chaque bouton de la barre latérale et l'écran qu'il affiche. */
    private final Map<ToggleButton, Node> ecrans = new LinkedHashMap<>();

    /** Action à exécuter à la déconnexion (fournie par MainApp : revenir à l'écran de connexion). */
    private Runnable onDeconnexion;

    public void setOnDeconnexion(Runnable action) {
        this.onDeconnexion = action;
    }

    @FXML
    private void initialize() {
        ecrans.put(navAccueil, vueAccueil);
        ecrans.put(navFilms, vueFilms);
        ecrans.put(navSalles, vueSalles);
        ecrans.put(navSeances, vueSeances);
        ecrans.put(navClients, vueClients);
        ecrans.put(navTarifs, vueTarifs);
        ecrans.put(navReservations, vueReservations);
        ecrans.put(navAvis, vueAvis);
        ecrans.put(navUtilisateurs, vueUtilisateurs);
        ecrans.put(navHistorique, vueHistorique);

        // Seul l'administrateur voit les écrans d'administration (Salles, Utilisateurs, Historique).
        // Les écrans billetterie (Clients, Tarifs, Réservations, Avis) sont visibles par tous les connectés.
        if (!SessionUtilisateur.isAdmin()) {
            for (ToggleButton bouton : List.of(navSalles, navUtilisateurs, navHistorique)) {
                Node ecran = ecrans.remove(bouton);
                ((Pane) bouton.getParent()).getChildren().remove(bouton);
                contenu.getChildren().remove(ecran);
            }
        }

        // Un clic sur un bouton affiche son écran ; on ne peut pas tout désélectionner
        nav.selectedToggleProperty().addListener((observable, ancien, nouveau) -> {
            if (nouveau == null) {
                if (ancien != null) {
                    ancien.setSelected(true);
                }
                return;
            }
            afficher((ToggleButton) nouveau);
        });
        afficher(navAccueil);

        lblUtilisateur.setText(SessionUtilisateur.getLogin());
        lblRole.setText(SessionUtilisateur.isAdmin() ? "Administrateur" : "Caissier");
    }

    /** Rend visible l'écran du bouton choisi et masque les autres. */
    private void afficher(ToggleButton bouton) {
        for (Map.Entry<ToggleButton, Node> entree : ecrans.entrySet()) {
            boolean visible = entree.getKey() == bouton;
            entree.getValue().setVisible(visible);
            entree.getValue().setManaged(visible);
        }
    }

    @FXML
    private void onDeconnexion() {
        SessionUtilisateur.fermerSession();
        if (onDeconnexion != null) {
            onDeconnexion.run();
        }
    }
}