package model;

public class LigneVente {
    private int idMed;
    private String nomMed;
    private int qteVendue;
    private double prixUnitaire;

    public LigneVente(int idMed, String nomMed, int qteVendue, double prixUnitaire) {
        this.idMed = idMed;
        this.nomMed = nomMed;
        this.qteVendue = qteVendue;
        this.prixUnitaire = prixUnitaire;
    }

    public int getIdMed() { return idMed; }
    public String getNomMed() { return nomMed; }
    public int getQteVendue() { return qteVendue; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public double getSousTotal() { return qteVendue * prixUnitaire; }
}