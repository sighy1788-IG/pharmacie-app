package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.Approvisionnement;
import pharmacie.model.LigneApprovisionnement;
import pharmacie.util.PharmacieException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApprovisionnementDAO {

    /**
     * Enregistre un approvisionnement et augmente automatiquement le stock
     * (réception de la marchandise) dans une seule transaction.
     */
    public void enregistrer(Approvisionnement a) throws PharmacieException {
        if (a.getLignes().isEmpty()) {
            throw new PharmacieException("L'approvisionnement doit contenir au moins un médicament.");
        }
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO approvisionnement (id_fournisseur, id_utilisateur) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, a.getIdFournisseur());
                    if (a.getIdUtilisateur() > 0) ps.setInt(2, a.getIdUtilisateur()); else ps.setNull(2, Types.INTEGER);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        if (cles.next()) a.setId(cles.getInt(1));
                    }
                }
                try (PreparedStatement ligne = c.prepareStatement(
                        "INSERT INTO ligne_approvisionnement (id_approvisionnement, id_medicament, quantite, prix_achat) "
                                + "VALUES (?, ?, ?, ?)");
                     PreparedStatement stock = c.prepareStatement(
                             "UPDATE medicament SET quantite_stock = quantite_stock + ? WHERE id_medicament = ?")) {
                    for (LigneApprovisionnement l : a.getLignes()) {
                        ligne.setInt(1, a.getId());
                        ligne.setInt(2, l.getIdMedicament());
                        ligne.setInt(3, l.getQuantite());
                        ligne.setDouble(4, l.getPrixAchat());
                        ligne.executeUpdate();
                        stock.setInt(1, l.getQuantite());
                        stock.setInt(2, l.getIdMedicament());
                        if (stock.executeUpdate() == 0) {
                            throw new PharmacieException("Médicament introuvable : " + l.getNomMedicament());
                        }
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

    public List<Approvisionnement> lister() throws PharmacieException {
        String sql = "SELECT a.id_approvisionnement, a.date_appro, a.id_fournisseur, f.nom, COALESCE(u.nom, ''), "
                + "(SELECT COALESCE(SUM(la.quantite * la.prix_achat), 0) FROM ligne_approvisionnement la "
                + "  WHERE la.id_approvisionnement = a.id_approvisionnement) "
                + "FROM approvisionnement a "
                + "JOIN fournisseur f ON f.id_fournisseur = a.id_fournisseur "
                + "LEFT JOIN utilisateur u ON u.id_utilisateur = a.id_utilisateur "
                + "ORDER BY a.date_appro DESC, a.id_approvisionnement DESC";
        List<Approvisionnement> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Approvisionnement a = new Approvisionnement();
                a.setId(rs.getInt(1));
                a.setDate(rs.getTimestamp(2).toLocalDateTime());
                a.setIdFournisseur(rs.getInt(3));
                a.setNomFournisseur(rs.getString(4));
                a.setNomUtilisateur(rs.getString(5));
                a.setMontantTotal(rs.getDouble(6));
                liste.add(a);
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return liste;
    }

    public List<LigneApprovisionnement> lignes(int idAppro) throws PharmacieException {
        String sql = "SELECT la.id_medicament, m.nom, la.quantite, la.prix_achat "
                + "FROM ligne_approvisionnement la JOIN medicament m ON m.id_medicament = la.id_medicament "
                + "WHERE la.id_approvisionnement = ? ORDER BY m.nom";
        List<LigneApprovisionnement> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAppro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new LigneApprovisionnement(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getDouble(4)));
                }
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return liste;
    }
}
