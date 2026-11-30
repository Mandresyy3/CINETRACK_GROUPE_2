package dao;

import java.util.List;
import Modele.Billet;

public interface BilletDAO {
    List<Billet> findByReservation(int idReservation);
    Billet findByNumero(String numero);
    // L'insertion se fait via la procédure stockée creer_reservation
}