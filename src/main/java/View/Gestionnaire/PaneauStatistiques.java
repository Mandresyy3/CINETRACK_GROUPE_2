package View.Gestionnaire;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import Controleur.StatistiquesControleur;
import Modele.StatistiquesGlobales;
import View.AbstractPanel;
import View.FenetrePrincipale;
import View.RoundedPanel;
import View.UITheme;
import util.GeneralFont;

/** Page des statistiques — créée et affichée uniquement pour le gestionnaire. */
public class PaneauStatistiques extends AbstractPanel {

    private final StatistiquesControleur controleur = new StatistiquesControleur();

    private JPanel panelCartes;
    private DefaultTableModel modelFilms;
    private DefaultTableModel modelSalles;

    public PaneauStatistiques() {
        super();
        setName(FenetrePrincipale.PAGE_STATS);

        // Page unique : titre, cartes de chiffres clés, puis deux tableaux
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BG_MAIN);
        page.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        page.add(createHeader("STATISTIQUES"), BorderLayout.NORTH);

        panelCartes = new JPanel(new GridLayout(1, 0, 15, 0));
        panelCartes.setOpaque(false);
        panelCartes.setPreferredSize(new Dimension(1, 130));

        modelFilms = creerModele(new String[] { "Film", "Genre", "Séances", "Places vendues", "Remplissage (%)" });
        modelSalles = creerModele(new String[] { "Salle", "Capacité", "Séances", "Places vendues", "Remplissage (%)" });

        JPanel tableaux = new JPanel(new GridLayout(1, 2, 20, 0));
        tableaux.setOpaque(false);
        tableaux.add(creerBloc("FRÉQUENTATION PAR FILM", modelFilms));
        tableaux.add(creerBloc("REMPLISSAGE PAR SALLE", modelSalles));

        JPanel centre = new JPanel(new BorderLayout(0, 20));
        centre.setOpaque(false);
        centre.add(panelCartes, BorderLayout.NORTH);
        centre.add(tableaux, BorderLayout.CENTER);
        page.add(centre, BorderLayout.CENTER);

        addPage("stats", page);
        showPage("stats");

        // Rechargement automatique à chaque ouverture de la page
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                charger();
            }
        });

        charger();
    }

    @Override
    protected void construireMenu(JPanel menu) {
        JPanel panelBouton = new JPanel(new GridLayout(6, 1, 1, 50));
        panelBouton.setBackground(BG_MENU);
        panelBouton.setBorder(BorderFactory.createEmptyBorder(30, 1, 30, 1));

        JButton actualiser = createMenuButton("Actualiser");
        actualiser.addActionListener(e -> charger());

        JButton retour = createMenuButton("Retour");
        retour.addActionListener(e -> FenetrePrincipale.RetourALapagePricipale());

        JButton quitter = createMenuButton("Quiter");
        quitter.addActionListener(e -> System.exit(0));

        panelBouton.add(actualiser);
        panelBouton.add(retour);
        panelBouton.add(quitter);

        JLabel logo = new JLabel();
        logo.setIcon(FenetrePrincipale.ChargerLogo());

        menu.setBackground(BG_MENU);
        menu.add(logo, BorderLayout.NORTH);
        menu.add(panelBouton, BorderLayout.CENTER);
    }

    // ===== CHARGEMENT DES DONNÉES =====
    private void charger() {
        try {
            StatistiquesGlobales g = controleur.globales();

            panelCartes.removeAll();
            panelCartes.add(creerCarte("Films", String.valueOf(g.nbFilms())));
            panelCartes.add(creerCarte("Salles", String.valueOf(g.nbSalles())));
            panelCartes.add(creerCarte("Séances", String.valueOf(g.nbSeances())));
            panelCartes.add(creerCarte("Séances à venir", String.valueOf(g.nbSeancesAVenir())));
            panelCartes.add(creerCarte("Places vendues", String.valueOf(g.placesVendues())));
            panelCartes.add(creerCarte("Remplissage", format(g.tauxRemplissage()) + " %"));
            panelCartes.add(creerCarte("Note moyenne", format(g.noteMoyenne()) + " / 10"));
            panelCartes.revalidate();
            panelCartes.repaint();

            remplir(modelFilms, controleur.parFilm());
            remplir(modelSalles, controleur.parSalle());
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Accès refusé", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplir(DefaultTableModel model, List<Object[]> lignes) {
        model.setRowCount(0);
        for (Object[] ligne : lignes) {
            model.addRow(ligne);
        }
    }

    private String format(double valeur) {
        return String.format(Locale.FRANCE, "%.1f", valeur);
    }

    // ===== COMPOSANTS =====
    private RoundedPanel creerCarte(String titre, String valeur) {
        RoundedPanel carte = new RoundedPanel(new BorderLayout(), UITheme.BG_CARD);
        carte.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblTitre = new JLabel(titre.toUpperCase());
        lblTitre.setForeground(UITheme.TEXT_SECONDARY);
        lblTitre.setFont(GeneralFont.getfont(14));

        JLabel lblValeur = new JLabel(valeur);
        lblValeur.setForeground(UITheme.ACCENT);
        lblValeur.setFont(GeneralFont.getfont(30));

        carte.add(lblTitre, BorderLayout.NORTH);
        carte.add(lblValeur, BorderLayout.CENTER);
        return carte;
    }

    private DefaultTableModel creerModele(String[] colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private RoundedPanel creerBloc(String titre, DefaultTableModel model) {
        RoundedPanel bloc = new RoundedPanel(new BorderLayout(0, 10), UITheme.BG_CARD);
        bloc.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setForeground(UITheme.ACCENT);
        lblTitre.setFont(GeneralFont.getfont(18));

        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(GeneralFont.getfont(15));
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setGridColor(UITheme.BG_MAIN);
        table.setSelectionBackground(UITheme.ACCENT);
        table.setSelectionForeground(UITheme.ACCENT_TEXT);

        // colonnes centrées, sauf la première (nom)
        DefaultTableCellRenderer centre = new DefaultTableCellRenderer();
        centre.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 1; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centre);
        }

        JTableHeader entete = table.getTableHeader();
        entete.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                c.setBackground(UITheme.BG_MAIN);
                c.setForeground(UITheme.TEXT_SECONDARY);
                setHorizontalAlignment(column == 0 ? LEFT : CENTER);
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.BG_CARD);

        bloc.add(lblTitre, BorderLayout.NORTH);
        bloc.add(scroll, BorderLayout.CENTER);
        return bloc;
    }
}
