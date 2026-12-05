package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.Client;
import pharmacie.util.PharmacieException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private static final String SELECT =
            "SELECT id_client, nom, prenom, telephone, email, adresse FROM client";

    private Client map(ResultSet rs) throws SQLException {
        return new Client(rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getString(6));
    }

    private List<Client> requete(String suite, String... params) throws PharmacieException {
        List<Client> liste = new ArrayList<>();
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

    public List<Client> lister() throws PharmacieException {
        return requete(" ORDER BY nom, prenom");
    }

    public List<Client> rechercher(String terme) throws PharmacieException {
        String like = "%" + terme + "%";
        return requete(" WHERE nom LIKE ? OR prenom LIKE ? OR telephone LIKE ? "
                + "OR CAST(id_client AS CHAR) = ? ORDER BY nom, prenom", like, like, like, terme);
    }

    public void ajouter(Client cl) throws PharmacieException {
        String sql = "INSERT INTO client (nom, prenom, telephone, email, adresse) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cl.getNom());
            ps.setString(2, cl.getPrenom());
            ps.setString(3, cl.getTelephone());
            ps.setString(4, cl.getEmail());
            ps.setString(5, cl.getAdresse());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) cl.setId(cles.getInt(1));
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void modifier(Client cl) throws PharmacieException {
        String sql = "UPDATE client SET nom = ?, prenom = ?, telephone = ?, email = ?, adresse = ? "
                + "WHERE id_client = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.getNom());
            ps.setString(2, cl.getPrenom());
            ps.setString(3, cl.getTelephone());
            ps.setString(4, cl.getEmail());
            ps.setString(5, cl.getAdresse());
            ps.setInt(6, cl.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public void supprimer(int id) throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM client WHERE id_client = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public int compter() throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM client");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }
}
