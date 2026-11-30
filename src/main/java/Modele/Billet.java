package Modele;

import java.time.OffsetDateTime;

public class Billet {
    private int id;
    private int idReservation;
    private String numero;
    private String qrCode;
    private OffsetDateTime dateEmission;

    // Champs joints
    private String clientNomComplet;
    private String filmTitre;
    private String salleNom;
    private String dateSeance;
    private String heureSeance;

    public Billet() {}

    public Billet(int idReservation, String numero) {
        this.idReservation = idReservation;
        this.numero = numero;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdReservation() { return idReservation; }
    public void setIdReservation(int idReservation) { this.idReservation = idReservation; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public OffsetDateTime getDateEmission() { return dateEmission; }
    public void setDateEmission(OffsetDateTime dateEmission) { this.dateEmission = dateEmission; }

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

    @Override
    public String toString() {
        return "Billet{numero='" + numero + "', reservation=" + idReservation + "}";
    }
}