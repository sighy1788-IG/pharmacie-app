package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.LigneVente;
import pharmacie.model.Vente;
import pharmacie.util.PharmacieException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    /**
     * Enregistre la vente et ses lignes, et diminue le stock, dans une seule transaction.
     * Si le stock d'un médicament est insuffisant, tout est annulé.
     */
    public void enregistrer(Vente v) throws PharmacieException {
        if (v.getLignes().isEmpty()) {
            throw new PharmacieException("La vente doit contenir au moins un médicament.");
        }
        v.setMontantTotal(v.calculerTotal());
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO vente (montant_total, id_client, id_utilisateur) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDouble(1, v.getMontantTotal());
                    if (v.getIdClient() > 0) ps.setInt(2, v.getIdClient()); else ps.setNull(2, Types.INTEGER);
                    if (v.getIdUtilisateur() > 0) ps.setInt(3, v.getIdUtilisateur()); else ps.setNull(3, Types.INTEGER);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        if (cles.next()) v.setId(cles.getInt(1));
                    }
                }
                try (PreparedStatement stock = c.prepareStatement(
                        "UPDATE medicament SET quantite_stock = quantite_stock - ? "
                                + "WHERE id_medicament = ? AND quantite_stock >= ?");
                     PreparedStatement ligne = c.prepareStatement(
                             "INSERT INTO ligne_vente (id_vente, id_medicament, quantite, prix_unitaire) "
                                     + "VALUES (?, ?, ?, ?)")) {
                    for (LigneVente l : v.getLignes()) {
                        stock.setInt(1, l.getQuantite());
                        stock.setInt(2, l.getIdMedicament());
                        stock.setInt(3, l.getQuantite());
                        if (stock.executeUpdate() == 0) {
                            throw new PharmacieException("Stock insuffisant pour : " + l.getNomMedicament());
                        }
                        ligne.setInt(1, v.getId());
                        ligne.setInt(2, l.getIdMedicament());
                        ligne.setInt(3, l.getQuantite());
                        ligne.setDouble(4, l.getPrixUnitaire());
                        ligne.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException | PharmacieException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public List<Vente> lister() throws PharmacieException {
        String sql = "SELECT v.id_vente, v.date_vente, v.montant_total, COALESCE(v.id_client, 0), "
                + "COALESCE(NULLIF(CONCAT_WS(' ', c.nom, c.prenom), ''), 'Client de passage'), "
                + "COALESCE(u.nom, '') "
                + "FROM vente v "
                + "LEFT JOIN client c ON c.id_client = v.id_client "
                + "LEFT JOIN utilisateur u ON u.id_utilisateur = v.id_utilisateur "
                + "ORDER BY v.date_vente DESC, v.id_vente DESC";
        List<Vente> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vente v = new Vente();
                v.setId(rs.getInt(1));
                v.setDate(rs.getTimestamp(2).toLocalDateTime());
                v.setMontantTotal(rs.getDouble(3));
                v.setIdClient(rs.getInt(4));
                v.setNomClient(rs.getString(5));
                v.setNomUtilisateur(rs.getString(6));
                liste.add(v);
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return liste;
    }

    public List<LigneVente> lignes(int idVente) throws PharmacieException {
        String sql = "SELECT lv.id_medicament, m.nom, lv.quantite, lv.prix_unitaire "
                + "FROM ligne_vente lv JOIN medicament m ON m.id_medicament = lv.id_medicament "
                + "WHERE lv.id_vente = ? ORDER BY m.nom";
        List<LigneVente> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new LigneVente(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getDouble(4)));
                }
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return liste;
    }

    public int compter() throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM vente");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }

    public double chiffreAffaires() throws PharmacieException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(montant_total), 0) FROM vente");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
    }
}
