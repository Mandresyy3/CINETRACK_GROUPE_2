package service;

import java.util.List;
import Modele.Client;
import dao.ClientDAO;
import exceptions.AccesDonneesException;
import exceptions.MetierException;

public class ClientService {

    private final ClientDAO clientDAO;

    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    public List<Client> listerClients() {
        return clientDAO.findAll();
    }

    public Client getClient(int id) {
        Client c = clientDAO.findById(id);
        if (c == null) {
            throw new MetierException("Client introuvable (id=" + id + ")");
        }
        return c;
    }

    public List<Client> rechercher(String motCle) {
        if (motCle == null || motCle.trim().isEmpty()) {
            return clientDAO.findAll();
        }
        return clientDAO.rechercherParNom(motCle.trim());
    }

    public void ajouterClient(Client client) {
        verifierClient(client);
        if (clientDAO.emailExiste(client.getEmail(), 0)) {
            throw new MetierException("Cet email est déjà utilisé par un autre client.");
        }
        if (!clientDAO.ajouter(client)) {
            throw new AccesDonneesException("Impossible d'enregistrer le client.");
        }
    }

    public void modifierClient(Client client) {
        verifierClient(client);
        if (clientDAO.emailExiste(client.getEmail(), client.getId())) {
            throw new MetierException("Cet email est déjà utilisé par un autre client.");
        }
        if (!clientDAO.modifier(client)) {
            throw new AccesDonneesException("Impossible de modifier le client.");
        }
    }

    public void supprimerClient(int id) {
        if (!clientDAO.supprimer(id)) {
            throw new AccesDonneesException("Impossible de supprimer le client (peut-être des réservations associées).");
        }
    }

    private void verifierClient(Client client) {
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            throw new MetierException("Le nom est obligatoire.");
        }
        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            throw new MetierException("Le prénom est obligatoire.");
        }
        if (client.getEmail() != null && !client.getEmail().trim().isEmpty()) {
            String email = client.getEmail().trim();
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new MetierException("Format d'email invalide.");
            }
            client.setEmail(email);
        }
        if (client.getTelephone() != null) {
            client.setTelephone(client.getTelephone().trim());
        }
        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
    }
}