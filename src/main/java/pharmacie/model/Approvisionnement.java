package pharmacie.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Approvisionnement {
    private int id;
    private LocalDateTime date;
    private int idFournisseur;
    private String nomFournisseur;
    private int idUtilisateur;
    private String nomUtilisateur;
    private double montantTotal;
    private final List<LigneApprovisionnement> lignes = new ArrayList<>();

    public void ajouterLigne(LigneApprovisionnement ligne) { lignes.add(ligne); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public String getNomFournisseur() { return nomFournisseur; }
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public List<LigneApprovisionnement> getLignes() { return lignes; }
}
