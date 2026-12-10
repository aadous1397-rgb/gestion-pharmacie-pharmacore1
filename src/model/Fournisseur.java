package model;

public class Fournisseur {
    private int idFournisseur;
    private String nomFournisseur;
    private String telFournisseur;
    private String adresseFourn;

    public Fournisseur() {}

    public Fournisseur(int idFournisseur, String nomFournisseur, String telFournisseur, String adresseFourn) {
        this.idFournisseur = idFournisseur;
        this.nomFournisseur = nomFournisseur;
        this.telFournisseur = telFournisseur;
        this.adresseFourn = adresseFourn;
    }

    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public String getNomFournisseur() { return nomFournisseur; }
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }
    public String getTelFournisseur() { return telFournisseur; }
    public void setTelFournisseur(String telFournisseur) { this.telFournisseur = telFournisseur; }
    public String getAdresseFourn() { return adresseFourn; }
    public void setAdresseFourn(String adresseFourn) { this.adresseFourn = adresseFourn; }

    @Override
    public String toString() {
        return nomFournisseur;
    }
}