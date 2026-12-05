package pharmacie.model;

public class LigneApprovisionnement {
    private int idMedicament;
    private String nomMedicament;
    private int quantite;
    private double prixAchat;

    public LigneApprovisionnement() { }

    public LigneApprovisionnement(int idMedicament, String nomMedicament, int quantite, double prixAchat) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantite = quantite;
        this.prixAchat = prixAchat;
    }

    public double getSousTotal() { return quantite * prixAchat; }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }
    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prixAchat) { this.prixAchat = prixAchat; }
}
