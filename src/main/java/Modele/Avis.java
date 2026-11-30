package Modele;

import java.time.OffsetDateTime;

public class Avis {
    private int id;
    private int idFilm;
    private int idClient;
    private int note; // 1 à 5
    private String commentaire;
    private OffsetDateTime dateAvis;

    // Champs joints
    private String filmTitre;
    private String clientNomComplet;

    public Avis() {}

    public Avis(int idFilm, int idClient, int note, String commentaire) {
        this.idFilm = idFilm;
        this.idClient = idClient;
        this.note = note;
        this.commentaire = commentaire;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdFilm() { return idFilm; }
    public void setIdFilm(int idFilm) { this.idFilm = idFilm; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public OffsetDateTime getDateAvis() { return dateAvis; }
    public void setDateAvis(OffsetDateTime dateAvis) { this.dateAvis = dateAvis; }

    // Champs joints
    public String getFilmTitre() { return filmTitre; }
    public void setFilmTitre(String filmTitre) { this.filmTitre = filmTitre; }

    public String getClientNomComplet() { return clientNomComplet; }
    public void setClientNomComplet(String clientNomComplet) { this.clientNomComplet = clientNomComplet; }

    @Override
    public String toString() {
        return "Avis{film=" + filmTitre + ", client=" + clientNomComplet + ", note=" + note + "/5}";
    }
}