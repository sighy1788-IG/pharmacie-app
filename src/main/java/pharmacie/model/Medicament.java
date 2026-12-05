package pharmacie.model;

public class Medicament {
    private int id;
    private String nom;
    private String description;
    private double prix;
    private int quantite;
    private int seuilMin;

    public Medicament() { }

    public Medicament(int id, String nom, String description, double prix, int quantite, int seuilMin) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantite = quantite;
        this.seuilMin = seuilMin;
    }

    /** Stock faible : quantité strictement inférieure au seuil minimal. */
    public boolean isStockFaible() { return quantite < seuilMin; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public int getSeuilMin() { return seuilMin; }
    public void setSeuilMin(int seuilMin) { this.seuilMin = seuilMin; }

    @Override
    public String toString() { return nom; }
}
