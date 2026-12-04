package main;

import java.io.IOException;
import java.io.UncheckedIOException;

import controller.ConnexionController;
import controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final String FEUILLE_DE_STYLE = "/css/style.css";
    private static final String ICONE = "/images/icon.png";

    @Override
    public void start(Stage stage) throws IOException {
        // Icône de la fenêtre (le logo CineTrack)
        var icone = MainApp.class.getResourceAsStream(ICONE);
        if (icone != null) {
            stage.getIcons().add(new Image(icone));
        }
        afficherConnexion(stage);
    }

    /** Première fenêtre : la connexion. */
    private void afficherConnexion(Stage stage) throws IOException {
        FXMLLoader loader = chargeur("/views/connexion-view.fxml");
        Parent racine = loader.load();
        Scene scene = creerScene(racine);

        // Quand la connexion réussit, on remplace la fenêtre par l'application
        ConnexionController controleur = loader.getController();
        controleur.setOnConnexionReussie(() -> afficherApplication(stage));

        stage.setTitle("CineTrack — Connexion");
        stage.setScene(scene);
        stage.show();
    }

    /** Fenêtre principale (barre latérale + écrans), affichée après la connexion. */
    private void afficherApplication(Stage stage) {
        try {
            FXMLLoader loader = chargeur("/views/main-view.fxml");
            Parent racine = loader.load();

            // Le bouton « Déconnexion » de la barre latérale ramène à l'écran de connexion
            MainController controleur = loader.getController();
            controleur.setOnDeconnexion(() -> {
                try {
                    stage.setMaximized(false);
                    afficherConnexion(stage);
                    stage.sizeToScene();
                    stage.centerOnScreen();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });

            stage.setTitle("CineTrack");
            stage.setScene(creerScene(racine));
            stage.setMaximized(true);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Chargeur FXML dont les contrôleurs sont fabriqués par Main (injection de dépendances). */
    private FXMLLoader chargeur(String chemin) {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(chemin));
        loader.setControllerFactory(Main::creerControleur);
        return loader;
    }

    /** Crée une scène avec la feuille de style de l'application. */
    private Scene creerScene(Parent racine) {
        Scene scene = new Scene(racine);
        scene.getStylesheets().add(MainApp.class.getResource(FEUILLE_DE_STYLE).toExternalForm());
        return scene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}