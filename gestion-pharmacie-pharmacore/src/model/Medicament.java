package model;

public class Medicament {
    private int idMed;
    private String codeBarre;
    private String nomMed;
    private String description;
    private double prixUnitaire;
    private int qteStock;
    private int seuilMin;
    private String dateExpiration; // Format YYYY-MM-DD

    public Medicament(int idMed, String codeBarre, String nomMed, String description,
                      double prixUnitaire, int qteStock, int seuilMin, String dateExpiration) {
        this.idMed = idMed;
        this.codeBarre = codeBarre;
        this.nomMed = nomMed;
        this.description = description;
        this.prixUnitaire = prixUnitaire;
        this.qteStock = qteStock;
        this.seuilMin = seuilMin;
        this.dateExpiration = dateExpiration;
    }

    public int getIdMed() { return idMed; }
    public String getCodeBarre() { return codeBarre; }
    public String getNomMed() { return nomMed; }
    public String getDescription() { return description; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public int getQteStock() { return qteStock; }
    public int getSeuilMin() { return seuilMin; }
    public String getDateExpiration() { return dateExpiration; }

    @Override
    public String toString() {
        return nomMed + " (" + prixUnitaire + " DH | Stock: " + qteStock + ")";
    }
}