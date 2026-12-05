package pharmacie.model;

public class Utilisateur {
    private int id;
    private String login;
    private String motDePasse; // hash SHA-256
    private String nom;
    private String role;

    public Utilisateur() { }

    public Utilisateur(int id, String login, String motDePasse, String nom, String role) {
        this.id = id;
        this.login = login;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() { return nom; }
}
