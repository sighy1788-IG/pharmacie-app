package pharmacie.util;

import pharmacie.model.Utilisateur;

/** Utilisateur actuellement connecté. */
public final class Session {
    private static Utilisateur utilisateur;

    private Session() { }

    public static void ouvrir(Utilisateur u) { utilisateur = u; }
    public static void fermer() { utilisateur = null; }
    public static Utilisateur getUtilisateur() { return utilisateur; }
    public static boolean estConnecte() { return utilisateur != null; }
}
