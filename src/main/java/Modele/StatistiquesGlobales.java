package Modele;

/**
 * Chiffres clés du cinéma affichés en haut de la page des statistiques.
 * Les places vendues se déduisent de la capacité de la salle et des places encore disponibles.
 */
public record StatistiquesGlobales(
        int nbFilms,
        int nbSalles,
        int nbSeances,
        int nbSeancesAVenir,
        long placesVendues,
        double tauxRemplissage, // en %
        double noteMoyenne) {
}