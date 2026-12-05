package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.Fournisseur;
import pharmacie.util.PharmacieException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {
    private static final String SELECT =
            "SELECT id_fournisseur, nom, telephone, email, adresse FROM fournisseur";

    private Fournisseur map(ResultSet rs) throws SQLException {
        return new Fournisseur(rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5));
    }

    private List<Fournisseur> requete(String suite, String... params) throws PharmacieException {
        List<Fournisseur> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + suite)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return liste;
    }

    public List<Fournisseur> lister() throws PharmacieException {
        return requete(" ORDER BY nom");
    }

    public List<Fournisseur> rechercher(String terme) throws PharmacieException {
        String like = "%" + terme + "%";
        return requete(" WHERE nom LIKE ? OR telephone LIKE ? OR CAST(id_fournisseur AS CHAR) = ? "
                + "ORDER BY nom", like, like, terme);
    }

    public void ajouter(Fournisseur f) throws PharmacieException {
        String sql = "INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) f.setId(cles.getInt(1));
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void modifier(Fournisseur f) throws PharmacieException {
        String sql = "UPDATE fournisseur SET nom = ?, telephone = ?, email = ?, adresse = ? "
                + "WHERE id_fournisseur = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.setInt(5, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void supprimer(int id) throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM fournisseur WHERE id_fournisseur = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public int compter() throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM fournisseur");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }
}
