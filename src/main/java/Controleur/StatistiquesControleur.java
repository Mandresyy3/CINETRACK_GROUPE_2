package Controleur;

import java.util.List;

import Modele.StatistiquesDAO;
import Modele.StatistiquesGlobales;
import View.FenetrePrincipale;

/**
 * Contrôleur des statistiques : seul le gestionnaire y a accès.
 * Le rôle est revérifié ici à chaque appel, même si la page n'est affichée
 * que pour le gestionnaire.
 */
public class StatistiquesControleur {

    private final StatistiquesDAO dao = new StatistiquesDAO();

    private void verifierAcces() {
        if (!FenetrePrincipale.estGestionnaire()) {
            throw new SecurityException("Les statistiques sont réservées au gestionnaire.");
        }
    }

    public StatistiquesGlobales globales() {
        verifierAcces();
        return dao.globales();
    }

    public List<Object[]> parFilm() {
        verifierAcces();
        return dao.parFilm();
    }

    public List<Object[]> parSalle() {
        verifierAcces();
        return dao.parSalle();
    }
}