package util;

/**
 * Contexte de session de l'utilisateur connecté.
 * Remplace les champs statiques de l'ancienne FenetrePrincipale (Swing).
 */
public final class SessionUtilisateur {

    private SessionUtilisateur() {}

    private static int userId = 0;
    private static boolean isAdmin = false;
    private static boolean isGestionnaire = false;
    private static String login = null;

    public static void ouvrirSession(int userId, boolean isAdmin, String login) {
        ouvrirSession(userId, isAdmin, false, login);
    }

    public static void ouvrirSession(int userId, boolean isAdmin, boolean isGestionnaire, String login) {
        SessionUtilisateur.userId = userId;
        SessionUtilisateur.isAdmin = isAdmin;
        SessionUtilisateur.isGestionnaire = isGestionnaire;
        SessionUtilisateur.login = login;
    }

    public static void fermerSession() {
        userId = 0;
        isAdmin = false;
        isGestionnaire = false;
        login = null;
    }

    public static int getUserId() {
        return userId;
    }

    public static boolean isAdmin() {
        return isAdmin;
    }

    public static boolean isGestionnaire() {
        return isGestionnaire;
    }

    public static String getLogin() {
        return login;
    }

    public static boolean estConnecte() {
        return userId > 0;
    }
}