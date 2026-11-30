package dao;

import java.util.List;
import Modele.Client;

public interface ClientDAO {
    List<Client> findAll();
    Client findById(int id);
    List<Client> rechercherParNom(String motCle);
    boolean ajouter(Client client);
    boolean modifier(Client client);
    boolean supprimer(int id);
    boolean emailExiste(String email, int idExclure);
}