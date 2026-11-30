package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import util.GeneralFont;

/**
 * JButton avec coins arrondis. Trois styles :
 *  - normal   : transparent, surbrillance orange clair au survol (boutons du menu)
 *  - actif    : fond orange (page en cours)           -> setActive(true)
 *  - principal: fond orange, texte centré (actions)   -> setPrimary(true)
 *  - danger   : texte rouge (Quitter)                 -> setDanger(true)
 */
public class Roundedbutton extends JButton {

    private boolean hovered = false;
    private boolean active = false;
    private boolean primary = false;
    private boolean danger = false;
    private final int radius = UITheme.RADIUS;

    public Roundedbutton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setFocusable(false);
        setFont(GeneralFont.getfont(16));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        majCouleurTexte();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    /** Marque ce bouton comme étant la page actuellement affichée. */
    public void setActive(boolean active) {
        this.active = active;
        majCouleurTexte();
        repaint();
    }

    /** Bouton d'action : fond orange, texte blanc centré. */
    public void setPrimary(boolean primary) {
        this.primary = primary;
        setHorizontalAlignment(primary ? SwingConstants.CENTER : SwingConstants.LEFT);
        setBorder(primary ? BorderFactory.createEmptyBorder(10, 26, 10, 26)
                : BorderFactory.createEmptyBorder(12, 20, 12, 20));
        majCouleurTexte();
        repaint();
    }

    /** Bouton à effet destructeur / de sortie : texte rouge. */
    public void setDanger(boolean danger) {
        this.danger = danger;
        majCouleurTexte();
        repaint();
    }

    private void majCouleurTexte() {
        if (primary || active) {
            setForeground(UITheme.ACCENT_TEXT);
        } else if (danger) {
            setForeground(UITheme.DANGER);
        } else {
            setForeground(UITheme.TEXT_PRIMARY);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fond = null;
        if (primary) {
            fond = (hovered || getModel().isPressed()) ? UITheme.ACCENT_DARK : UITheme.ACCENT;
        } else if (active) {
            fond = UITheme.ACCENT;
        } else if (hovered) {
            fond = danger ? UITheme.DANGER_SOFT : UITheme.ACCENT_SOFT;
        }

        if (fond != null) {
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}