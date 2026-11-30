package View;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import Modele.Role;
import util.GeneralFont;

/**
 * Menu de gauche commun à toutes les pages : marque CineTrack en haut,
 * boutons de navigation (page en cours surlignée), puis en bas les actions
 * (Retour / Quitter) et le rôle de l'utilisateur connecté.
 *
 * Utilisation : new MenuLateral(menu) puis ajouterNav(...), ajouterAction(...), ajouterQuitter().
 */
public class MenuLateral {

    private final JPanel nav = new JPanel();
    private final JPanel bas = new JPanel();
    private final List<Roundedbutton> boutonsNav = new ArrayList<>();

    public MenuLateral(JPanel menu) {
        menu.removeAll();
        menu.setLayout(new BorderLayout());
        menu.setBackground(UITheme.BG_SIDEBAR);
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));

        menu.add(creerEntete(), BorderLayout.NORTH);

        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(nav, BorderLayout.NORTH);
        menu.add(centre, BorderLayout.CENTER);

        bas.setLayout(new BoxLayout(bas, BoxLayout.Y_AXIS));
        bas.setOpaque(false);
        bas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 16, 0, 16),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                        BorderFactory.createEmptyBorder(14, 0, 6, 0))));
        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.add(bas, BorderLayout.CENTER);
        pied.add(creerBadgeRole(), BorderLayout.SOUTH);
        menu.add(pied, BorderLayout.SOUTH);
    }

    /** Bouton de navigation : reste surligné tant que sa page est affichée. */
    public Roundedbutton ajouterNav(String texte, Runnable action) {
        Roundedbutton b = creerBouton(texte);
        boutonsNav.add(b);
        b.addActionListener(e -> {
            selectionner(b);
            action.run();
        });
        nav.add(b);
        nav.add(Box.createRigidArea(new Dimension(1, 6)));
        return b;
    }

    /** Bouton d'action en bas du menu (Retour, Actualiser...) : n'est pas surligné. */
    public Roundedbutton ajouterAction(String texte, Runnable action) {
        Roundedbutton b = creerBouton(texte);
        b.addActionListener(e -> action.run());
        bas.add(b);
        bas.add(Box.createRigidArea(new Dimension(1, 6)));
        return b;
    }

    /** Bouton Quitter (texte rouge) en bas du menu. */
    public Roundedbutton ajouterQuitter() {
        Roundedbutton b = ajouterAction("Quitter", () -> System.exit(0));
        b.setDanger(true);
        return b;
    }

    public void selectionner(Roundedbutton bouton) {
        for (Roundedbutton b : boutonsNav) {
            b.setActive(b == bouton);
        }
    }

    public void reinitialiser() {
        selectionner(null);
    }

    // ===== éléments visuels =====
    private Roundedbutton creerBouton(String texte) {
        Roundedbutton b = new Roundedbutton(texte);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        b.setFont(GeneralFont.getfont(16));
        return b;
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout(0, 2));
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createEmptyBorder(30, 24, 22, 24));

        JLabel marque = new JLabel("CineTrack");
        marque.setFont(GeneralFont.getfont(30));
        marque.setForeground(UITheme.ACCENT);

        JLabel sousTitre = new JLabel("Gestion du cinéma");
        sousTitre.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        sousTitre.setForeground(UITheme.TEXT_SECONDARY);

        entete.add(marque, BorderLayout.NORTH);
        entete.add(sousTitre, BorderLayout.CENTER);
        return entete;
    }

    private JPanel creerBadgeRole() {
        JPanel badge = new JPanel(new BorderLayout());
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(6, 24, 20, 24));

        JLabel titre = new JLabel("Connecté en tant que");
        titre.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        titre.setForeground(UITheme.TEXT_SECONDARY);

        JLabel role = new JLabel(libelle(FenetrePrincipale.role), SwingConstants.LEFT);
        role.setFont(GeneralFont.getfont(15));
        role.setForeground(UITheme.TEXT_PRIMARY);

        badge.add(titre, BorderLayout.NORTH);
        badge.add(role, BorderLayout.CENTER);
        return badge;
    }

    private static String libelle(Role r) {
        if (r == null) {
            return "Utilisateur";
        }
        switch (r) {
            case ADMIN:
                return "Administrateur";
            case GESTIONNAIRE:
                return "Gestionnaire";
            default:
                return "Caissier";
        }
    }
}