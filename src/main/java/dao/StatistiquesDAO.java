package dao;

import java.time.LocalDate;
import java.util.List;

import Modele.Granularite;
import Modele.StatChiffreAffaires;
import Modele.StatFilm;
import Modele.StatOccupation;

public interface StatistiquesDAO {

    /** Films classés par nombre de places réservées (réservations confirmées faites entre les deux dates incluses). */
    List<StatFilm> filmsLesPlusReserves(LocalDate debut, LocalDate fin, int limite);

    /** Taux d'occupation de chaque séance ayant lieu entre les deux dates incluses. */
    List<StatOccupation> occupationParSeance(LocalDate debut, LocalDate fin);

    /** Taux d'occupation de chaque salle sur les séances ayant lieu entre les deux dates incluses. */
    List<StatOccupation> occupationParSalle(LocalDate debut, LocalDate fin);

    /** Chiffre d'affaires des réservations confirmées faites entre les deux dates incluses. */
    List<StatChiffreAffaires> chiffreAffaires(LocalDate debut, LocalDate fin, Granularite granularite);
}