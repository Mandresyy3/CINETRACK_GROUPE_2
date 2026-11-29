package dao;

import java.util.List;
import Modele.Reservation;

public interface ReservationDAO {
    List<Reservation> findAll();
    List<Reservation> findByClient(int idClient);
    List<Reservation> findBySeance(int idSeance);
    List<Reservation> findByDateRange(java.time.LocalDate debut, java.time.LocalDate fin);
    Reservation findById(int id);

    // La création passe par la procédure stockée creer_reservation
    // (elle vérifie les places, insère la réservation et le trigger met à jour placesdispo)
    Reservation creer(int idClient, int idSeance, int idTarif, int nbPlaces, int idUtilisateur);

    boolean annuler(int idReservation, int idUtilisateur);
    List<Reservation> findConfirmeesBySeance(int idSeance);
}
