package service;

import java.time.LocalDate;
import java.util.List;

import Modele.Granularite;
import Modele.StatChiffreAffaires;
import Modele.StatFilm;
import Modele.StatOccupation;
import dao.StatistiquesDAO;
import exceptions.AccesRefuseException;
import exceptions.MetierException;
import util.SessionUtilisateur;

/**
 * Statistiques d'exploitation du cinéma.
 * Règle métier : seul un gestionnaire y a accès (vérifié ici, pas seulement en masquant l'onglet).
 */
public class StatistiquesService {

    private static final int NB_FILMS_CLASSEMENT = 10;

    private final StatistiquesDAO statistiquesDAO;

    public StatistiquesService(StatistiquesDAO statistiquesDAO) {
        this.statistiquesDAO = statistiquesDAO;
    }

    public List<StatFilm> filmsLesPlusReserves(LocalDate debut, LocalDate fin) {
        verifierAcces();
        verifierPeriode(debut, fin);
        return statistiquesDAO.filmsLesPlusReserves(debut, fin, NB_FILMS_CLASSEMENT);
    }

    public List<StatOccupation> occupationParSeance(LocalDate debut, LocalDate fin) {
        verifierAcces();
        verifierPeriode(debut, fin);
        return statistiquesDAO.occupationParSeance(debut, fin);
    }

    public List<StatOccupation> occupationParSalle(LocalDate debut, LocalDate fin) {
        verifierAcces();
        verifierPeriode(debut, fin);
        return statistiquesDAO.occupationParSalle(debut, fin);
    }

    public List<StatChiffreAffaires> chiffreAffaires(LocalDate debut, LocalDate fin, Granularite granularite) {
        verifierAcces();
        verifierPeriode(debut, fin);
        if (granularite == null) {
            throw new MetierException("Choisissez un regroupement : jour, semaine ou mois.");
        }
        return statistiquesDAO.chiffreAffaires(debut, fin, granularite);
    }

    private void verifierAcces() {
        if (!SessionUtilisateur.isGestionnaire()) {
            throw new AccesRefuseException("Accès refusé : les statistiques sont réservées aux gestionnaires.");
        }
    }

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new MetierException("Choisissez une date de début et une date de fin.");
        }
        if (fin.isBefore(debut)) {
            throw new MetierException("La date de fin ne peut pas être avant la date de début.");
        }
    }
}