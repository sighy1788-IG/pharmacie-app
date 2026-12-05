package pharmacie.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Vente {
    private int id;
    private LocalDateTime date;
    private double montantTotal;
    private int idClient;              // 0 = client de passage
    private String nomClient;
    private int idUtilisateur;         // 0 = inconnu
    private String nomUtilisateur;
    private final List<LigneVente> lignes = new ArrayList<>();

    public void ajouterLigne(LigneVente ligne) { lignes.add(ligne); }

    public double calculerTotal() {
        double total = 0;
        for (LigneVente l : lignes) total += l.getSousTotal();
        return total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public List<LigneVente> getLignes() { return lignes; }
}
