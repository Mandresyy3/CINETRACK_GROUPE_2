package Modele;

/**
 * Taux d'occupation d'un élément : une séance (libellé « film - salle - date heure »)
 * ou une salle (libellé = nom de la salle, capacité = places proposées sur la période).
 */
public class StatOccupation {

    private final String libelle;
    private final int capacite;
    private final int placesVendues;
    private final double taux;

    public StatOccupation(String libelle, int capacite, int placesVendues, double taux) {
        this.libelle = libelle;
        this.capacite = capacite;
        this.placesVendues = placesVendues;
        this.taux = taux;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getCapacite() {
        return capacite;
    }

    public int getPlacesVendues() {
        return placesVendues;
    }

    /** Pourcentage entre 0 et 100. */
    public double getTaux() {
        return taux;
    }
}