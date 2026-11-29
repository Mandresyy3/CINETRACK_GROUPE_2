package Controleur;

import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;

import Modele.Role;
import Modele.UserDAO;
import Modele.UserModele;
import View.FenetrePrincipale;

public class UserControleur {

    private UserDAO dao;

    public UserControleur() {
        dao = new UserDAO();
    }

    /** Ajoute un utilisateur. Clés attendues : login, mp et (facultatif) role — CAISSIER par défaut. */
    public boolean ajouterGestionaire(HashMap<String, String> user) throws NoSuchAlgorithmException {
        Role role = Role.depuisTexte(user.get("role"));
        UserModele gestionnaire = new UserModele(user.get("login"), user.get("mp"), role);
        return dao.ajouter(gestionnaire);
    }

    public boolean verifierConnexion(HashMap<String, String> user) {
        UserModele gestionnaire = new UserModele(user.get("login"), user.get("mp"), null);

        boolean connecte = dao.verfier(gestionnaire);
        if (connecte) {
            // le rôle n'est chargé qu'une fois le mot de passe vérifié
            FenetrePrincipale.user_id = dao.getUserID(gestionnaire);
            FenetrePrincipale.role = dao.getRole(gestionnaire);
            FenetrePrincipale.isadmin = FenetrePrincipale.role == Role.ADMIN;
        } else {
            FenetrePrincipale.user_id = 0;
            FenetrePrincipale.role = null;
            FenetrePrincipale.isadmin = false;
        }
        return connecte;
    }

    public boolean update(int id,HashMap<String,String> User){

        UserModele user = new UserModele(User.get("name"),
                null,
                Role.depuisTexte(User.get("role")),
                id);
        return dao.update(user);
    }

    public List<UserModele> getAll() {
        return dao.getAll();
    }
}