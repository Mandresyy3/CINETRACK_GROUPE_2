package service;

import java.time.LocalDate;
import java.util.List;
import Modele.Reservation;
import Modele.Seance;
import Modele.Tarif;
import dao.ReservationDAO;
import dao.SeanceDAO;
import dao.TarifDAO;
import exceptions.AccesDonneesException;
import exceptions.MetierException;

public class ReservationService {

    private final ReservationDAO reservationDAO;
    private final SeanceDAO seanceDAO;
    private final TarifDAO tarifDAO;

    public ReservationService(ReservationDAO reservationDAO, SeanceDAO seanceDAO, TarifDAO tarifDAO) {
        this.reservationDAO = reservationDAO;
        this.seanceDAO = seanceDAO;
        this.tarifDAO = tarifDAO;
    }

    public List<Reservation> listerReservations() {
        return reservationDAO.findAll();
    }

    public List<Reservation> listerParClient(int idClient) {
        return reservationDAO.findByClient(idClient);
    }

    public List<Reservation> listerParSeance(int idSeance) {
        return reservationDAO.findBySeance(idSeance);
    }

    public List<Reservation> listerParPeriode(LocalDate debut, LocalDate fin) {
        return reservationDAO.findByDateRange(debut, fin);
    }

    public Reservation getReservation(int id) {
        Reservation r = reservationDAO.findById(id);
        if (r == null) {
            throw new MetierException("Réservation introuvable (id=" + id + ")");
        }
        return r;
    }

    /**
     * Crée une réservation en appelant la procédure stockée.
     * Vérifie la disponibilité avant d'appeler la procédure (double sécurité).
     */
    public Reservation creerReservation(int idClient, int idSeance, int idTarif, int nbPlaces, int idUtilisateur) {
        // Règle métier : au moins une place
        if (nbPlaces < 1) {
            throw new MetierException("Le nombre de places doit être au moins 1.");
        }

        // Vérifications métier avant appel procédure
        Seance seance = verifierSeanceDisponible(idSeance, nbPlaces);
        Tarif tarif = verifierTarifActif(idTarif);

        // Calcul du montant attendu (cohérence)
        double montantAttendu = tarif.getPrixUnitaire() * nbPlaces;

        // Appel procédure stockée (atomicité + création des billets).
        // Le trigger maj_places_dispo retire les places : le Java ne modifie JAMAIS placesdispo lui-même,
        // sinon les places seraient retirées deux fois.
        Reservation reservation;
        try {
            reservation = reservationDAO.creer(idClient, idSeance, idTarif, nbPlaces, idUtilisateur);
        } catch (RuntimeException e) {
            // La procédure stockée lève des exceptions SQL avec messages clairs
            throw new MetierException(e.getMessage());
        }

        if (reservation == null) {
            throw new AccesDonneesException("La procédure de réservation n'a rien retourné.");
        }

        // Vérification cohérence montant
        if (Math.abs(reservation.getMontantTotal() - montantAttendu) > 0.01) {
            throw new MetierException("Incohérence montant : attendu " + montantAttendu + ", obtenu " + reservation.getMontantTotal());
        }

        return reservation;
    }

    public void annulerReservation(int idReservation, int idUtilisateur) {
        Reservation r = getReservation(idReservation);
        if (r.isAnnulee()) {
            throw new MetierException("Cette réservation est déjà annulée.");
        }
        try {
            reservationDAO.annuler(idReservation, idUtilisateur);
        } catch (RuntimeException e) {
            throw new MetierException(e.getMessage());
        }
    }

    public List<Reservation> getReservationsConfirmeesSeance(int idSeance) {
        return reservationDAO.findConfirmeesBySeance(idSeance);
    }

    public int getPlacesVenduesSeance(int idSeance) {
        return getReservationsConfirmeesSeance(idSeance).stream()
                .mapToInt(Reservation::getNbPlaces)
                .sum();
    }

    private Seance verifierSeanceDisponible(int idSeance, int nbPlacesDemandees) {
        Seance seance = seanceDAO.findById(idSeance);
        if (seance == null) {
            throw new MetierException("Séance introuvable (id=" + idSeance + ")");
        }
        if (seance.getPlacesDispo() < nbPlacesDemandees) {
            throw new MetierException(
                    "Places insuffisantes : " + seance.getPlacesDispo() + " dispo, " + nbPlacesDemandees + " demandées");
        }
        return seance;
    }

    private Tarif verifierTarifActif(int idTarif) {
        Tarif tarif = tarifDAO.findById(idTarif);
        if (tarif == null) {
            throw new MetierException("Tarif introuvable (id=" + idTarif + ")");
        }
        if (!tarif.isActif()) {
            throw new MetierException("Ce tarif n'est plus actif.");
        }
        return tarif;
    }
}