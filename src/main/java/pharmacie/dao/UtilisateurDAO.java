package pharmacie.dao;

import pharmacie.config.DBConnection;
import pharmacie.model.Utilisateur;
import pharmacie.util.PasswordUtil;
import pharmacie.util.PharmacieException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilisateurDAO {

    /** @return l'utilisateur authentifié, ou null si login / mot de passe incorrect. */
    public Utilisateur authentifier(String login, String motDePasse) throws PharmacieException {
        String sql = "SELECT id_utilisateur, login, mot_de_passe, nom, role FROM utilisateur WHERE login = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verifier(motDePasse, rs.getString(3))) {
                    return new Utilisateur(rs.getInt(1), rs.getString(2), null,
                            rs.getString(4), rs.getString(5));
                }
            }
        } catch (SQLException e) {
            throw DBConnection.wrap(e);
        }
        return null;
    }
}
