package Modele;

/** Unité de regroupement du chiffre d'affaires. */
public enum Granularite {

    JOUR("Jour"),
    SEMAINE("Semaine"),
    MOIS("Mois");

    private final String libelle;

    Granularite(String libelle) {
        this.libelle = libelle;
    }

    /** Affiché tel quel dans la liste déroulante. */
    @Override
    public String toString() {
        return libelle;
    }
}