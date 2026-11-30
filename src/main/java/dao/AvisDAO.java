package dao;

import java.util.List;
import Modele.Avis;

public interface AvisDAO {
    List<Avis> findByFilm(int idFilm);
    List<Avis> findByClient(int idClient);
    Avis findByFilmAndClient(int idFilm, int idClient);
    boolean ajouter(Avis avis);
    boolean modifier(Avis avis);
    boolean supprimer(int id);
    double calculerMoyenneFilm(int idFilm);
    int compterAvisFilm(int idFilm);
}