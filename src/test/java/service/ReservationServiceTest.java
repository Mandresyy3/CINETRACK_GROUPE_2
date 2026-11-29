package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Modele.Reservation;
import Modele.Seance;
import Modele.Tarif;
import dao.ReservationDAO;
import dao.SeanceDAO;
import dao.TarifDAO;
import exceptions.MetierException;

/**
 * Tests unitaires de la règle "disponibilité des places" (réservation et annulation).
 * Pas de base de données : on utilise de faux DAO écrits à la main (classes internes en bas du fichier).
 */
class ReservationServiceTest {

    private FakeReservationDAO reservationDAO;
    private FakeSeanceDAO seanceDAO;
    private FakeTarifDAO tarifDAO;
    private ReservationService service;

    @BeforeEach
    void preparer() {
        reservationDAO = new FakeReservationDAO();
        seanceDAO = new FakeSeanceDAO();
        tarifDAO = new FakeTarifDAO();
        service = new ReservationService(reservationDAO, seanceDAO, tarifDAO);

        // Séance 1 : 10 places restantes. Tarif 1 : 8 € actif. Tarif 2 : inactif.
        seanceDAO.ajouter(creerSeance(1, 10));
        tarifDAO.ajouter(creerTarif(1, 8.0, true));
        tarifDAO.ajouter(creerTarif(2, 5.0, false));
    }

    // ---------- Réservation ----------

    @Test
    void reservationAcceptee_quandAssezDePlaces() {
        Reservation r = service.creerReservation(1, 1, 1, 3, 1);

        assertNotNull(r);
        assertEquals(3, r.getNbPlaces());
        assertEquals(24.0, r.getMontantTotal(), 0.01);   // 3 places x 8 €
        assertEquals(1, reservationDAO.nbAppelsCreer);
    }

    @Test
    void reservationAcceptee_quandOnPrendExactementToutesLesPlacesRestantes() {
        Reservation r = service.creerReservation(1, 1, 1, 10, 1);

        assertNotNull(r);
        assertEquals(1, reservationDAO.nbAppelsCreer);
    }

    @Test
    void reservationRefusee_quandPlacesInsuffisantes() {
        MetierException e = assertThrows(MetierException.class,
                () -> service.creerReservation(1, 1, 1, 11, 1));

        assertEquals("Places insuffisantes : 10 dispo, 11 demandées", e.getMessage());
        assertEquals(0, reservationDAO.nbAppelsCreer);   // la base n'est même pas appelée
    }

    @Test
    void reservationRefusee_quandSeanceComplete() {
        seanceDAO.ajouter(creerSeance(2, 0));

        assertThrows(MetierException.class, () -> service.creerReservation(1, 2, 1, 1, 1));
        assertEquals(0, reservationDAO.nbAppelsCreer);
    }

    @Test
    void reservationRefusee_quandZeroPlaceOuNegatif() {
        assertThrows(MetierException.class, () -> service.creerReservation(1, 1, 1, 0, 1));
        assertThrows(MetierException.class, () -> service.creerReservation(1, 1, 1, -2, 1));
        assertEquals(0, reservationDAO.nbAppelsCreer);
    }

    @Test
    void reservationRefusee_quandSeanceIntrouvable() {
        assertThrows(MetierException.class, () -> service.creerReservation(1, 99, 1, 1, 1));
        assertEquals(0, reservationDAO.nbAppelsCreer);
    }

    @Test
    void reservationRefusee_quandTarifInactifOuIntrouvable() {
        assertThrows(MetierException.class, () -> service.creerReservation(1, 1, 2, 1, 1));   // inactif
        assertThrows(MetierException.class, () -> service.creerReservation(1, 1, 99, 1, 1));  // introuvable
        assertEquals(0, reservationDAO.nbAppelsCreer);
    }

    @Test
    void erreurDeLaBase_estTransformeeEnMetierException() {
        reservationDAO.erreurACreer = new RuntimeException("Places insuffisantes : 0 dispo, 1 demandées");

        MetierException e = assertThrows(MetierException.class,
                () -> service.creerReservation(1, 1, 1, 1, 1));
        assertEquals("Places insuffisantes : 0 dispo, 1 demandées", e.getMessage());
    }

    // ---------- Annulation ----------

    @Test
    void annulation_appelleLeDAO_quandReservationConfirmee() {
        reservationDAO.stocker(creerReservation(5, 2, "CONFIRMEE"));

        service.annulerReservation(5, 1);

        assertEquals(1, reservationDAO.nbAppelsAnnuler);
    }

    @Test
    void annulation_refusee_quandDejaAnnulee() {
        reservationDAO.stocker(creerReservation(6, 2, "ANNULEE"));

        assertThrows(MetierException.class, () -> service.annulerReservation(6, 1));
        assertEquals(0, reservationDAO.nbAppelsAnnuler);
    }

    @Test
    void annulation_refusee_quandReservationIntrouvable() {
        assertThrows(MetierException.class, () -> service.annulerReservation(404, 1));
    }

    // ---------- Places vendues ----------

    @Test
    void placesVendues_estLaSommeDesReservationsConfirmees() {
        reservationDAO.stocker(creerReservation(1, 2, "CONFIRMEE"));
        reservationDAO.stocker(creerReservation(2, 3, "CONFIRMEE"));
        reservationDAO.stocker(creerReservation(3, 4, "ANNULEE"));   // ne compte pas

        assertEquals(5, service.getPlacesVenduesSeance(1));
        assertFalse(service.getReservationsConfirmeesSeance(1).isEmpty());
    }

    // ---------- Outils de test ----------

    private static Seance creerSeance(int id, int placesDispo) {
        Seance s = new Seance();
        s.setId(id);
        s.setPlacesDispo(placesDispo);
        return s;
    }

    private static Tarif creerTarif(int id, double prix, boolean actif) {
        return new Tarif(id, "T" + id, "Tarif " + id, prix, actif);
    }

    private static Reservation creerReservation(int id, int nbPlaces, String statut) {
        Reservation r = new Reservation();
        r.setId(id);
        r.setIdSeance(1);
        r.setNbPlaces(nbPlaces);
        r.setStatut(statut);
        return r;
    }

    /** Faux DAO des réservations : garde tout en mémoire et compte les appels. */
    private static class FakeReservationDAO implements ReservationDAO {
        private final List<Reservation> stock = new ArrayList<>();
        int nbAppelsCreer = 0;
        int nbAppelsAnnuler = 0;
        RuntimeException erreurACreer = null;

        void stocker(Reservation r) { stock.add(r); }

        @Override
        public Reservation creer(int idClient, int idSeance, int idTarif, int nbPlaces, int idUtilisateur) {
            nbAppelsCreer++;
            if (erreurACreer != null) throw erreurACreer;
            Reservation r = new Reservation();
            r.setId(nbAppelsCreer);
            r.setIdClient(idClient);
            r.setIdSeance(idSeance);
            r.setIdTarif(idTarif);
            r.setNbPlaces(nbPlaces);
            // Le faux DAO simule la base : montant = prix du tarif x nb places
            double prix = idTarif == 1 ? 8.0 : 5.0;
            r.setMontantTotal(prix * nbPlaces);
            r.setStatut("CONFIRMEE");
            return r;
        }

        @Override
        public boolean annuler(int idReservation, int idUtilisateur) {
            nbAppelsAnnuler++;
            return true;
        }

        @Override
        public Reservation findById(int id) {
            return stock.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
        }

        @Override
        public List<Reservation> findConfirmeesBySeance(int idSeance) {
            return stock.stream()
                    .filter(r -> r.getIdSeance() == idSeance && r.isConfirmee())
                    .toList();
        }

        @Override public List<Reservation> findAll() { return stock; }
        @Override public List<Reservation> findByClient(int idClient) { return new ArrayList<>(); }
        @Override public List<Reservation> findBySeance(int idSeance) { return new ArrayList<>(); }
        @Override public List<Reservation> findByDateRange(LocalDate debut, LocalDate fin) { return new ArrayList<>(); }
    }

    /** Faux DAO des séances : seules findById et les autres méthodes utiles sont remplies. */
    private static class FakeSeanceDAO implements SeanceDAO {
        private final List<Seance> stock = new ArrayList<>();

        void ajouter(Seance s) { stock.add(s); }

        @Override
        public Seance findById(int id) {
            return stock.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
        }

        @Override public List<Seance> findAll() { return stock; }
        @Override public List<Seance> findByTitre(String titre) { return new ArrayList<>(); }
        @Override public List<Seance> findByDate(String date) { return new ArrayList<>(); }
        @Override public boolean insert(Seance s) { return true; }
        @Override public boolean update(Seance s) { return true; }
        @Override public boolean delete(int id) { return true; }
        @Override public Seance prochaineSeance() { return null; }
        @Override public Seance MeilleureNote() { return null; }
    }

    /** Faux DAO des tarifs. */
    private static class FakeTarifDAO implements TarifDAO {
        private final List<Tarif> stock = new ArrayList<>();

        @Override
        public Tarif findById(int id) {
            return stock.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
        }

        @Override public List<Tarif> findAll() { return stock; }
        @Override public List<Tarif> findAllActifs() { return stock.stream().filter(Tarif::isActif).toList(); }
        @Override public Tarif findByCode(String code) { return null; }
        @Override public boolean ajouter(Tarif tarif) { stock.add(tarif); return true; }
        @Override public boolean modifier(Tarif tarif) { return true; }
        @Override public boolean supprimer(int id) { return true; }
        @Override public boolean codeExiste(String code, int idExclure) { return false; }
    }
}
