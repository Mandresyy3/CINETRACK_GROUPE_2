package Modele;

import java.time.OffsetDateTime;

public class Reservation {
    private int id;
    private int idClient;
    private int idSeance;
    private int idTarif;
    private int nbPlaces;
    private double montantTotal;
    private String statut; // CONFIRMEE, ANNULEE
    private OffsetDateTime dateReservation;
    private int idUtilisateur; // caissier

    // Champs joints pour affichage (non persistés)
    private String clientNomComplet;
    private String filmTitre;
    private String salleNom;
    private String dateSeance;
    private String heureSeance;
    private String tarifLibelle;

    public Reservation() {}

    public Reservation(int idClient, int idSeance, int idTarif, int nbPlaces, double montantTotal, int idUtilisateur) {
        this.idClient = idClient;
        this.idSeance = idSeance;
        this.idTarif = idTarif;
        this.nbPlaces = nbPlaces;
        this.montantTotal = montantTotal;
        this.statut = "CONFIRMEE";
        this.idUtilisateur = idUtilisateur;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getIdSeance() { return idSeance; }
    public void setIdSeance(int idSeance) { this.idSeance = idSeance; }

    public int getIdTarif() { return idTarif; }
    public void setIdTarif(int idTarif) { this.idTarif = idTarif; }

    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public OffsetDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(OffsetDateTime dateReservation) { this.dateReservation = dateReservation; }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    // Champs joints
    public String getClientNomComplet() { return clientNomComplet; }
    public void setClientNomComplet(String clientNomComplet) { this.clientNomComplet = clientNomComplet; }

    public String getFilmTitre() { return filmTitre; }
    public void setFilmTitre(String filmTitre) { this.filmTitre = filmTitre; }

    public String getSalleNom() { return salleNom; }
    public void setSalleNom(String salleNom) { this.salleNom = salleNom; }

    public String getDateSeance() { return dateSeance; }
    public void setDateSeance(String dateSeance) { this.dateSeance = dateSeance; }

    public String getHeureSeance() { return heureSeance; }
    public void setHeureSeance(String heureSeance) { this.heureSeance = heureSeance; }

    public String getTarifLibelle() { return tarifLibelle; }
    public void setTarifLibelle(String tarifLibelle) { this.tarifLibelle = tarifLibelle; }

    public boolean isConfirmee() { return "CONFIRMEE".equals(statut); }
    public boolean isAnnulee() { return "ANNULEE".equals(statut); }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", client=" + clientNomComplet + ", film=" + filmTitre
                + ", places=" + nbPlaces + ", montant=" + montantTotal + ", statut=" + statut + "}";
    }
}