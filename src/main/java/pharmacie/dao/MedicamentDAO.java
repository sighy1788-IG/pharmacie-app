package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.Medicament;
import pharmacie.util.PharmacieException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {
    private static final String SELECT =
            "SELECT id_medicament, nom, description, prix_unitaire, quantite_stock, seuil_minimal FROM medicament";

    private Medicament map(ResultSet rs) throws SQLException {
        return new Medicament(rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getDouble(4), rs.getInt(5), rs.getInt(6));
    }

    private List<Medicament> requete(String suite, String... params) throws PharmacieException {
        List<Medicament> liste = new ArrayList<>();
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

    public List<Medicament> lister() throws PharmacieException {
        return requete(" ORDER BY nom");
    }

    /** Recherche par nom (partiel) ou par identifiant exact. */
    public List<Medicament> rechercher(String terme) throws PharmacieException {
        return requete(" WHERE nom LIKE ? OR CAST(id_medicament AS CHAR) = ? ORDER BY nom",
                "%" + terme + "%", terme);
    }

    public List<Medicament> listerStockFaible() throws PharmacieException {
        return requete(" WHERE quantite_stock < seuil_minimal ORDER BY quantite_stock, nom");
    }

    public void ajouter(Medicament m) throws PharmacieException {
        String sql = "INSERT INTO medicament (nom, description, prix_unitaire, quantite_stock, seuil_minimal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getQuantite());
            ps.setInt(5, m.getSeuilMin());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) m.setId(cles.getInt(1));
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void modifier(Medicament m) throws PharmacieException {
        String sql = "UPDATE medicament SET nom = ?, description = ?, prix_unitaire = ?, "
                + "quantite_stock = ?, seuil_minimal = ? WHERE id_medicament = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getQuantite());
            ps.setInt(5, m.getSeuilMin());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void supprimer(int id) throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM medicament WHERE id_medicament = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public int compter() throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM medicament");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }
}
