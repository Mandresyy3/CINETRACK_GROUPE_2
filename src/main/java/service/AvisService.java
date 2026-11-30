package service;

import java.util.List;
import Modele.Avis;
import Modele.Film;
import dao.AvisDAO;
import dao.FilmDAO;
import exceptions.AccesDonneesException;
import exceptions.MetierException;

public class AvisService {

    private final AvisDAO avisDAO;
    private final FilmDAO filmDAO;

    public AvisService(AvisDAO avisDAO, FilmDAO filmDAO) {
        this.avisDAO = avisDAO;
        this.filmDAO = filmDAO;
    }

    public List<Avis> listerAvisFilm(int idFilm) {
        return avisDAO.findByFilm(idFilm);
    }

    public List<Avis> listerAvisClient(int idClient) {
        return avisDAO.findByClient(idClient);
    }

    public Avis getAvis(int idFilm, int idClient) {
        return avisDAO.findByFilmAndClient(idFilm, idClient);
    }

    public void ajouterAvis(Avis avis) {
        verifierAvis(avis);

        // Vérifier que le film existe
        Film film = filmDAO.findAll().stream()
                .filter(f -> f.getIdFilm() == avis.getIdFilm())
                .findFirst()
                .orElse(null);
        if (film == null) {
            throw new MetierException("Film introuvable (id=" + avis.getIdFilm() + ")");
        }

        // Vérifier qu'il n'y a pas déjà un avis de ce client pour ce film
        if (avisDAO.findByFilmAndClient(avis.getIdFilm(), avis.getIdClient()) != null) {
            throw new MetierException("Ce client a déjà laissé un avis pour ce film.");
        }

        if (!avisDAO.ajouter(avis)) {
            throw new AccesDonneesException("Impossible d'enregistrer l'avis.");
        }
    }

    public void modifierAvis(Avis avis) {
        verifierAvis(avis);
        if (!avisDAO.modifier(avis)) {
            throw new AccesDonneesException("Impossible de modifier l'avis.");
        }
    }

    public void supprimerAvis(int idFilm, int idClient) {
        Avis avis = avisDAO.findByFilmAndClient(idFilm, idClient);
        if (avis == null) {
            throw new MetierException("Avis introuvable.");
        }
        if (!avisDAO.supprimer(avis.getId())) {
            throw new AccesDonneesException("Impossible de supprimer l'avis.");
        }
    }

    public double getNoteMoyenneFilm(int idFilm) {
        return avisDAO.calculerMoyenneFilm(idFilm);
    }

    public int getNbAvisFilm(int idFilm) {
        return avisDAO.compterAvisFilm(idFilm);
    }

    private void verifierAvis(Avis avis) {
        if (avis.getNote() < 1 || avis.getNote() > 5) {
            throw new MetierException("La note doit être entre 1 et 5.");
        }
        if (avis.getCommentaire() != null && avis.getCommentaire().length() > 2000) {
            throw new MetierException("Le commentaire ne doit pas dépasser 2000 caractères.");
        }
    }
}