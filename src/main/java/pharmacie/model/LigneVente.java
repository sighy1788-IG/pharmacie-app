package pharmacie.model;

public class LigneVente {
    private int idMedicament;
    private String nomMedicament;
    private int quantite;
    private double prixUnitaire;

    public LigneVente() { }

    public LigneVente(int idMedicament, String nomMedicament, int quantite, double prixUnitaire) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public double getSousTotal() { return quantite * prixUnitaire; }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }
    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
}
