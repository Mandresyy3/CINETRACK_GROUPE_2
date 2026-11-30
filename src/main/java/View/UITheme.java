package View;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JTable;
import javax.swing.UIManager;

import util.GeneralFont;

/**
 * Palette de couleurs centralisée (thème clair) pour toute l'application.
 * Change une couleur ici et elle change partout.
 */
public class UITheme {
    // Fonds
    public static final Color BG_MAIN        = new Color(244, 246, 250); // fond des pages
    public static final Color BG_SIDEBAR     = Color.WHITE;              // menu de gauche
    public static final Color BG_CARD        = Color.WHITE;              // cartes, formulaires
    public static final Color BORDER         = new Color(222, 227, 236); // fines bordures

    // Couleur principale (orange brûlé : texte blanc lisible dessus)
    public static final Color ACCENT         = new Color(204, 85, 0);
    public static final Color ACCENT_DARK    = new Color(168, 68, 0);    // bouton enfoncé / survol
    public static final Color ACCENT_SOFT    = new Color(255, 237, 222); // survol des boutons du menu
    public static final Color ACCENT_TEXT    = Color.WHITE;              // texte sur fond ACCENT

    // Survol (gardé pour compatibilité)
    public static final Color BG_CARD_HOVER  = ACCENT_SOFT;

    // Textes
    public static final Color TEXT_PRIMARY   = new Color(28, 35, 48);
    public static final Color TEXT_SECONDARY = new Color(102, 112, 128);

    // Actions dangereuses (Quitter, Supprimer...)
    public static final Color DANGER         = new Color(185, 28, 28);
    public static final Color DANGER_SOFT    = new Color(254, 226, 226);

    // Tableaux
    public static final Color TABLE_ROW_ODD    = Color.WHITE;
    public static final Color TABLE_ROW_EVEN   = new Color(241, 244, 249);
    public static final Color TABLE_HEADER_BG  = new Color(232, 237, 245);
    public static final Color TABLE_HEADER_FG  = new Color(51, 65, 85);
    public static final Color TABLE_SELECTION  = new Color(255, 226, 200);

    public static final int RADIUS = 14;

    /** À appeler une fois au démarrage : applique le thème clair aux boîtes de dialogue et composants Swing. */
    public static void appliquer() {
        UIManager.put("Panel.background", BG_MAIN);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", GeneralFont.getfont(14));
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", TABLE_SELECTION);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", TEXT_PRIMARY);
    }

    /** Style commun des tableaux : lignes aérées, texte lisible, en-tête plus marqué. */
    public static void styliserTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 15));
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        javax.swing.table.DefaultTableCellRenderer cellule = new javax.swing.table.DefaultTableCellRenderer();
        cellule.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, cellule);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(GeneralFont.getfont(14));
        table.getTableHeader().setPreferredSize(new Dimension(1, 40));
        table.getTableHeader().setReorderingAllowed(false);
    }
}