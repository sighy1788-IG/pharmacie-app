package pharmacie.config;

import pharmacie.util.PharmacieException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connexion JDBC à MySQL (XAMPP : utilisateur root, mot de passe vide).
 * Les valeurs peuvent être surchargées : -Ddb.url=... -Ddb.user=... -Ddb.password=...
 */
public final class DBConnection {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/pharmacie?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=UTC&characterEncoding=UTF-8");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASSWORD = System.getProperty("db.password", "");

    private DBConnection() { }

    public static Connection getConnection() throws PharmacieException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new PharmacieException("Impossible de se connecter à la base de données.\n"
                    + "Vérifiez que MySQL est démarré et que la base 'pharmacie' est importée.\n"
                    + "Détail : " + e.getMessage(), e);
        }
    }

    /** Transforme une SQLException en message compréhensible. */
    public static PharmacieException wrap(SQLException e) {
        switch (e.getErrorCode()) {
            case 1451:
                return new PharmacieException("Suppression impossible : cet élément est utilisé "
                        + "dans d'autres données (ventes, approvisionnements...).", e);
            case 1062:
                return new PharmacieException("Cette valeur existe déjà dans la base.", e);
            default:
                return new PharmacieException("Erreur base de données : " + e.getMessage(), e);
        }
    }
}
