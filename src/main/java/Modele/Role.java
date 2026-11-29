package Modele;

/**
 * Rôles possibles d'un utilisateur (colonne "role" de la table utilisateur).
 *  - ADMIN        : administration (utilisateurs, salles, films, audit)
 *  - GESTIONNAIRE : seul rôle qui peut consulter les statistiques
 *  - CAISSIER     : séances et films uniquement
 */
public enum Role {
    ADMIN, GESTIONNAIRE, CAISSIER;

    /** Convertit le texte stocké en base ; renvoie CAISSIER (le moins de droits) si inconnu. */
    public static Role depuisTexte(String texte) {
        if (texte != null) {
            for (Role r : values()) {
                if (r.name().equalsIgnoreCase(texte.trim())) {
                    return r;
                }
            }
        }
        return CAISSIER;
    }
}