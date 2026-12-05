package Modele;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Chiffre d'affaires d'une période (jour, semaine ou mois selon la granularité demandée). */
public class StatChiffreAffaires {

    private final LocalDate debut;
    private final int nbReservations;
    private final int nbPlaces;
    private final BigDecimal montant;

    public StatChiffreAffaires(LocalDate debut, int nbReservations, int nbPlaces, BigDecimal montant) {
        this.debut = debut;
        this.nbReservations = nbReservations;
        this.nbPlaces = nbPlaces;
        this.montant = montant;
    }

    /** Premier jour de la période (le jour lui-même, le lundi de la semaine ou le 1er du mois). */
    public LocalDate getDebut() {
        return debut;
    }

    public int getNbReservations() {
        return nbReservations;
    }

    public int getNbPlaces() {
        return nbPlaces;
    }

    public BigDecimal getMontant() {
        return montant;
    }
}