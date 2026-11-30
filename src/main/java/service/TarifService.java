package service;

import java.util.List;
import Modele.Tarif;
import dao.TarifDAO;
import exceptions.AccesDonneesException;
import exceptions.MetierException;

public class TarifService {

    private final TarifDAO tarifDAO;

    public TarifService(TarifDAO tarifDAO) {
        this.tarifDAO = tarifDAO;
    }

    public List<Tarif> listerTarifs() {
        return tarifDAO.findAll();
    }

    public List<Tarif> listerTarifsActifs() {
        return tarifDAO.findAllActifs();
    }

    public Tarif getTarif(int id) {
        Tarif t = tarifDAO.findById(id);
        if (t == null) {
            throw new MetierException("Tarif introuvable (id=" + id + ")");
        }
        return t;
    }

    public Tarif getTarifByCode(String code) {
        return tarifDAO.findByCode(code);
    }

    public void ajouterTarif(Tarif tarif) {
        verifierTarif(tarif);
        if (tarifDAO.codeExiste(tarif.getCode(), 0)) {
            throw new MetierException("Ce code tarif existe déjà.");
        }
        if (!tarifDAO.ajouter(tarif)) {
            throw new AccesDonneesException("Impossible d'enregistrer le tarif.");
        }
    }

    public void modifierTarif(Tarif tarif) {
        verifierTarif(tarif);
        if (tarifDAO.codeExiste(tarif.getCode(), tarif.getId())) {
            throw new MetierException("Ce code tarif existe déjà.");
        }
        if (!tarifDAO.modifier(tarif)) {
            throw new AccesDonneesException("Impossible de modifier le tarif.");
        }
    }

    public void supprimerTarif(int id) {
        if (!tarifDAO.supprimer(id)) {
            throw new AccesDonneesException("Impossible de supprimer le tarif (peut-être des réservations associées).");
        }
    }

    private void verifierTarif(Tarif tarif) {
        if (tarif.getCode() == null || tarif.getCode().trim().isEmpty()) {
            throw new MetierException("Le code est obligatoire.");
        }
        if (tarif.getLibelle() == null || tarif.getLibelle().trim().isEmpty()) {
            throw new MetierException("Le libellé est obligatoire.");
        }
        if (tarif.getPrixUnitaire() < 0) {
            throw new MetierException("Le prix doit être positif ou nul.");
        }
        tarif.setCode(tarif.getCode().trim().toUpperCase());
        tarif.setLibelle(tarif.getLibelle().trim());
    }
}