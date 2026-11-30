package dao;

import java.util.List;
import Modele.Tarif;

public interface TarifDAO {
    List<Tarif> findAll();
    List<Tarif> findAllActifs();
    Tarif findById(int id);
    Tarif findByCode(String code);
    boolean ajouter(Tarif tarif);
    boolean modifier(Tarif tarif);
    boolean supprimer(int id);
    boolean codeExiste(String code, int idExclure);
}