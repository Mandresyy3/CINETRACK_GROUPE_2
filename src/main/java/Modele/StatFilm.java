package Modele;

/** Une ligne du classement des films les plus réservés. */
public class StatFilm {

    private final String titre;
    private final int nbReservations;
    private final int nbPlaces;

    public StatFilm(String titre, int nbReservations, int nbPlaces) {
        this.titre = titre;
        this.nbReservations = nbReservations;
        this.nbPlaces = nbPlaces;
    }

    public String getTitre() {
        return titre;
    }

    public int getNbReservations() {
        return nbReservations;
    }

    public int getNbPlaces() {
        return nbPlaces;
    }
}