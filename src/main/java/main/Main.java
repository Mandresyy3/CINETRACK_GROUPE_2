package main;

import controller.AccueilController;
import controller.AuditLogController;
import controller.AvisController;
import controller.ClientController;
import controller.ConnexionController;
import controller.FilmController;
import controller.MainController;
import controller.ReservationController;
import controller.SalleController;
import controller.SeanceController;
import controller.StatistiquesController;                    // GESTIONNAIRE
import controller.TarifController;
import controller.UserController;
import dao.AuditLogDAO;
import dao.AvisDAO;
import dao.ClientDAO;
import dao.FilmDAO;
import dao.ReservationDAO;
import dao.SalleDAO;
import dao.SeanceDAO;
import dao.TarifDAO;
import dao.UserDAO;
import service.AuditLogService;
import service.AvisService;
import service.ClientService;
import service.FilmService;
import service.ReservationService;
import service.SalleService;
import service.SeanceService;
import service.StatistiquesService;                          // GESTIONNAIRE
import service.TarifService;
import service.UserService;
import Modele.AuditLogDAOPostgres;
import Modele.AvisDAOPostgres;
import Modele.ClientDAOPostgres;
import Modele.FilmDAOPostgres;
import Modele.ReservationDAOPostgres;
import Modele.SalleDAOPostgres;
import Modele.SeanceDAOPostgres;
import Modele.StatistiquesDAOPostgres;                       // GESTIONNAIRE
import Modele.TarifDAOPostgres;
import Modele.UserDAOPostgres;

/**
 * Assemblage unique des dépendances (injection de dépendances manuelle).
 * Cette classe fabrique les Services et les Contrôleurs JavaFX.
 * Elle ne contient AUCUNE logique d'interface utilisateur.
 */
public class Main {

    // --- Fabriques de Services (reçoivent leur DAO par constructeur) ---

    public static FilmService filmService() {
        return new FilmService(new FilmDAOPostgres());
    }

    public static SalleService salleService() {
        return new SalleService(new SalleDAOPostgres());
    }

    public static SeanceService seanceService() {
        return new SeanceService(new SeanceDAOPostgres());
    }

    public static UserService userService() {
        return new UserService(new UserDAOPostgres());
    }

    public static AuditLogService auditLogService() {
        return new AuditLogService(new AuditLogDAOPostgres());
    }

    // --- Nouveaux services billetterie ---
    public static ClientService clientService() {
        return new ClientService(new ClientDAOPostgres());
    }

    public static TarifService tarifService() {
        return new TarifService(new TarifDAOPostgres());
    }

    public static ReservationService reservationService() {
        return new ReservationService(
                new ReservationDAOPostgres(),
                new SeanceDAOPostgres(),
                new TarifDAOPostgres()
        );
    }

    public static AvisService avisService() {
        return new AvisService(new AvisDAOPostgres(), new FilmDAOPostgres());
    }

    // GESTIONNAIRE : service des statistiques
    public static StatistiquesService statistiquesService() {
        return new StatistiquesService(new StatistiquesDAOPostgres());
    }

    /**
     * Fabrique les contrôleurs JavaFX avec leur Service (utilisée par FXMLLoader via MainApp).
     * Pour chaque nouvel écran, on ajoute une ligne ici.
     */
    public static Object creerControleur(Class<?> type) {
        // Écrans existants
        if (type == FilmController.class) {
            return new FilmController(filmService());
        }
        if (type == SalleController.class) {
            return new SalleController(salleService());
        }
        if (type == SeanceController.class) {
            return new SeanceController(seanceService(), filmService(), salleService());
        }
        if (type == UserController.class) {
            return new UserController(userService());
        }
        if (type == AuditLogController.class) {
            return new AuditLogController(auditLogService());
        }
        if (type == ConnexionController.class) {
            return new ConnexionController(userService());
        }
        if (type == MainController.class) {
            return new MainController();
        }
        if (type == AccueilController.class) {
            return new AccueilController(seanceService(), salleService());
        }

        // Nouveaux écrans billetterie
        if (type == ClientController.class) {
            return new ClientController(clientService());
        }
        if (type == TarifController.class) {
            return new TarifController(tarifService());
        }
        if (type == ReservationController.class) {
            return new ReservationController(reservationService(), clientService(), seanceService(), tarifService());
        }
        if (type == AvisController.class) {
            return new AvisController(avisService(), filmService(), clientService());
        }

        // GESTIONNAIRE : écran des statistiques
        if (type == StatistiquesController.class) {
            return new StatistiquesController(statistiquesService());
        }

        throw new IllegalArgumentException("Contrôleur inconnu : " + type);
    }
}