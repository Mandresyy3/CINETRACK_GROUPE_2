package Modele;

public class Tarif {
    private int id;
    private String code;
    private String libelle;
    private double prixUnitaire;
    private boolean actif;

    public Tarif() {}

    public Tarif(String code, String libelle, double prixUnitaire, boolean actif) {
        this.code = code;
        this.libelle = libelle;
        this.prixUnitaire = prixUnitaire;
        this.actif = actif;
    }

    public Tarif(int id, String code, String libelle, double prixUnitaire, boolean actif) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.prixUnitaire = prixUnitaire;
        this.actif = actif;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() {
        return libelle + " (" + String.format("%.2f", prixUnitaire) + " €)";
    }
}