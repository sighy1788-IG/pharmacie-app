package pharmacie.ui;

import pharmacie.util.Icons;
import pharmacie.util.Icons.Type;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.BoxLayout;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Composants graphiques « modernes » dessinés en Java2D : bandeau, onglets, boutons arrondis,
 * cartes de statistiques, badge et pied de page.
 */
public final class Widgets {

    public static final Color TEAL_DARK = new Color(0x0B5E55);
    public static final Color TEAL = new Color(0x179C8A);
    public static final Color BG = new Color(0xF2F8F7);
    public static final Color PINK = new Color(0xFDE4E7);
    public static final Color RED = new Color(0xD90A1E);

    private Widgets() { }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    private static Color mix(Color c, Color to, float t) {
        return new Color((int) (c.getRed() + (to.getRed() - c.getRed()) * t),
                (int) (c.getGreen() + (to.getGreen() - c.getGreen()) * t),
                (int) (c.getBlue() + (to.getBlue() - c.getBlue()) * t));
    }

    // =====================================================================================
    /** Bouton arrondi (pilule) avec icône et ombre légère. */
    public static class PillButton extends JButton {
        private final Color fond;
        private final Icon icone;

        public PillButton(String texte, Icon icone, Color fond, Color texteCouleur, ActionListener action) {
            super(texte);
            this.fond = fond;
            this.icone = icone;
            setForeground(texteCouleur);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (action != null) addActionListener(action);
            FontMetrics fm = getFontMetrics(getFont());
            int w = fm.stringWidth(texte) + (icone == null ? 0 : icone.getIconWidth() + 10) + 40;
            setPreferredSize(new Dimension(w, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight() - 3;
            Color base = fond;
            if (getModel().isPressed()) base = mix(fond, Color.BLACK, 0.2f);
            else if (getModel().isRollover()) base = mix(fond, Color.WHITE, 0.15f);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fillRoundRect(1, 3, w - 2, h, h, h);
            g2.setPaint(new GradientPaint(0, 0, mix(base, Color.WHITE, 0.18f), 0, h, base));
            g2.fillRoundRect(0, 0, w - 1, h, h, h);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(getText());
            int iw = icone == null ? 0 : icone.getIconWidth() + 8;
            int x = (w - (tw + iw)) / 2;
            if (icone != null) {
                icone.paintIcon(this, g2, x, (h - icone.getIconHeight()) / 2);
            }
            g2.setColor(getForeground());
            g2.drawString(getText(), x + iw, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Onglet de navigation (bouton à bascule) avec icône. */
    public static class TabButton extends JToggleButton {
        private final Type type;

        public TabButton(String texte, Type type) {
            super(texte);
            this.type = type;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            FontMetrics fm = getFontMetrics(getFont());
            setPreferredSize(new Dimension(fm.stringWidth(texte) + 22 + 10 + 40, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();
            boolean sel = isSelected();
            if (sel) {
                g2.setPaint(new GradientPaint(0, 0, new Color(0x12806F), 0, h, TEAL_DARK));
                g2.fillRoundRect(0, 0, w - 1, h - 2, 16, 16);
                g2.setColor(new Color(0xC6E36B));
                g2.fillRoundRect(14, h - 5, w - 28, 3, 3, 3);
            } else {
                g2.setColor(new Color(0, 0, 0, 25));
                g2.fillRoundRect(1, 3, w - 2, h - 5, 16, 16);
                g2.setColor(getModel().isRollover() ? new Color(0xEAF6F3) : Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 3, 16, 16);
                g2.setColor(new Color(0xCFE3DF));
                g2.drawRoundRect(0, 0, w - 2, h - 4, 16, 16);
            }
            Color couleur = sel ? Color.WHITE : TEAL_DARK;
            Icon ic = Icons.of(type, 22, couleur);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(getText());
            int x = (w - (tw + 32)) / 2;
            ic.paintIcon(this, g2, x, (h - 4 - 22) / 2);
            g2.setColor(couleur);
            g2.drawString(getText(), x + 32, (h - 4 + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Pastille « utilisateur connecté » du bandeau. */
    static class UserPill extends JComponent {
        private final String texte;
        private final Font police = new Font("Segoe UI", Font.BOLD, 14);

        UserPill(String texte) {
            this.texte = texte;
            FontMetrics fm = getFontMetrics(police);
            setPreferredSize(new Dimension(fm.stringWidth(texte) + 74, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(0, 40, 36, 150));
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g2.setColor(new Color(255, 255, 255, 90));
            g2.drawRoundRect(0, 0, w - 2, h - 2, h, h);
            Icons.of(Type.USER, 22, Color.WHITE).paintIcon(this, g2, 16, (h - 22) / 2);
            g2.setFont(police);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texte, 48, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Bandeau supérieur : dégradé vert, logo, titre, électrocardiogramme, utilisateur et déconnexion. */
    public static class Header extends JPanel {
        private final JPanel droite = new JPanel(new GridBagLayout());
        private final Font fTitre = new Font("Segoe UI", Font.BOLD, 34);
        private final Font fSous = new Font("Georgia", Font.ITALIC, 19);

        public Header(String texteUtilisateur, ActionListener deconnexion) {
            super(new BorderLayout());
            setOpaque(true);
            setPreferredSize(new Dimension(100, 118));
            droite.setOpaque(false);
            droite.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
            JPanel ligne = new JPanel();
            ligne.setOpaque(false);
            ligne.setLayout(new BoxLayout(ligne, BoxLayout.X_AXIS));
            ligne.add(new UserPill(texteUtilisateur));
            ligne.add(javax.swing.Box.createHorizontalStrut(14));
            ligne.add(new PillButton("Déconnexion", Icons.of(Type.POWER, 20, new Color(0xE0242F)),
                    new Color(0xF4F8F7), new Color(0x1B2B29), deconnexion));
            droite.add(ligne);
            add(droite, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();

            // fond dégradé
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0, new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(0x08574E), new Color(0x138F7F), new Color(0x5CC3B2)}));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(w * 0.9f, h * 0.2f, 260f, new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, 80), new Color(255, 255, 255, 0)}));
            g2.fillRect(0, 0, w, h);

            // reflets (étagères floues)
            g2.setColor(new Color(255, 255, 255, 22));
            for (int i = 0; i < 9; i++) {
                int x = w - 60 - i * 46;
                g2.fillRoundRect(x, 10 + (i % 3) * 8, 26, 30 + (i % 2) * 14, 8, 8);
                g2.fillRoundRect(x + 8, 56 + (i % 3) * 6, 22, 26, 8, 8);
            }

            // capsules décoratives
            dessinerCapsule(g2, w - 150, h - 42, 92, 34, -22, new Color(0x2FA36B));
            dessinerCapsule(g2, w - 70, h - 78, 70, 28, 14, new Color(0x1B8F6E));

            // logo : croix verte + caducée
            int lx = 26, ly = 16, ls = 86;
            g2.setColor(new Color(255, 255, 255, 60));
            dessinerCroix(g2, lx - 5, ly - 5, ls + 10);
            g2.setColor(Color.WHITE);
            dessinerCroix(g2, lx, ly, ls);
            g2.setColor(new Color(0x16A05E));
            dessinerCroix(g2, lx + 4, ly + 4, ls - 8);
            dessinerCaducee(g2, lx + ls / 2.0, ly + 6, ls - 12);

            // titre + sous-titre
            int tx = lx + ls + 26;
            g2.setFont(fTitre);
            g2.setColor(Color.WHITE);
            g2.drawString("Gestion de Pharmacie", tx, 58);
            int finTitre = tx + g2.getFontMetrics().stringWidth("Gestion de Pharmacie");
            g2.setFont(fSous);
            g2.setColor(new Color(255, 255, 255, 230));
            g2.drawString("\u2014 Santé \u2022 Confiance \u2022 Bien-être", tx, 92);

            // électrocardiogramme entre le titre et l'utilisateur
            int debut = finTitre + 30;
            int fin = droite.getX() - 20;
            if (fin - debut > 160) {
                dessinerEcg(g2, debut, fin, 62);
            }
            g2.dispose();
        }

        private void dessinerCroix(Graphics2D g, double x, double y, double s) {
            Graphics2D c = (Graphics2D) g.create();
            c.translate(x, y);
            Icons.paint(c, Type.CROSS, s);
            c.dispose();
        }

        private void dessinerCaducee(Graphics2D g, double cx, double y, double s) {
            Graphics2D c = (Graphics2D) g.create();
            c.setColor(Color.WHITE);
            c.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            c.draw(new Path2D.Double(new java.awt.geom.Line2D.Double(cx, y + s * 0.22, cx, y + s * 0.92)));
            Path2D serpent = new Path2D.Double();
            for (int i = 0; i <= 40; i++) {
                double t = i / 40.0;
                double px = cx + s * 0.16 * Math.sin(t * Math.PI * 3);
                double py = y + s * 0.28 + t * s * 0.58;
                if (i == 0) serpent.moveTo(px, py); else serpent.lineTo(px, py);
            }
            c.draw(serpent);
            c.draw(new java.awt.geom.Arc2D.Double(cx - s * 0.2, y + s * 0.02, s * 0.4, s * 0.3, 180, 180,
                    java.awt.geom.Arc2D.OPEN));
            c.dispose();
        }

        private void dessinerCapsule(Graphics2D g, int x, int y, int l, int e, double angle, Color c1) {
            Graphics2D c = (Graphics2D) g.create();
            c.rotate(Math.toRadians(angle), x + l / 2.0, y + e / 2.0);
            RoundRectangle2D caps = new RoundRectangle2D.Double(x, y, l, e, e, e);
            Area gauche = new Area(caps);
            gauche.intersect(new Area(new Rectangle2D.Double(x, y, l / 2.0, e)));
            Area droiteMoitie = new Area(caps);
            droiteMoitie.subtract(gauche);
            c.setColor(c1);
            c.fill(gauche);
            c.setColor(new Color(255, 255, 255, 235));
            c.fill(droiteMoitie);
            c.dispose();
        }

        private void dessinerEcg(Graphics2D g, int x0, int x1, int yBase) {
            Graphics2D c = (Graphics2D) g.create();
            c.setColor(new Color(255, 255, 255, 235));
            c.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int l = x1 - x0;
            double u = Math.min(1.0, l / 330.0);
            Path2D p = new Path2D.Double();
            p.moveTo(x0, yBase);
            p.lineTo(x0 + l * 0.45, yBase);
            p.lineTo(x0 + l * 0.45 + 8 * u, yBase - 8 * u);
            p.lineTo(x0 + l * 0.45 + 16 * u, yBase + 4 * u);
            p.lineTo(x0 + l * 0.45 + 28 * u, yBase - 54 * u);
            p.lineTo(x0 + l * 0.45 + 42 * u, yBase + 32 * u);
            p.lineTo(x0 + l * 0.45 + 54 * u, yBase - 18 * u);
            p.lineTo(x0 + l * 0.45 + 64 * u, yBase);
            p.lineTo(x1, yBase);
            c.draw(p);
            c.dispose();
        }
    }

    // =====================================================================================
    /** Carte de statistique : pastille d'icône colorée, titre et valeur. */
    public static class StatCard extends JPanel {
        private final Color fond;
        private final Color badge;
        private final Type type;
        private final Color couleurIcone;

        public StatCard(String titre, JLabel valeur, Type type, Color fond, Color badge, Color couleurIcone) {
            super(new BorderLayout());
            this.fond = fond;
            this.badge = badge;
            this.type = type;
            this.couleurIcone = couleurIcone;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 88, 14, 8));

            JLabel t = new JLabel(titre);
            t.setFont(new Font("Segoe UI", Font.BOLD, 14));
            t.setForeground(new Color(0x25403B));
            valeur.setFont(new Font("Segoe UI", Font.BOLD, 34));
            valeur.setForeground(new Color(0x14302B));
            valeur.setHorizontalAlignment(SwingConstants.LEFT);

            JPanel texte = new JPanel();
            texte.setOpaque(false);
            texte.setLayout(new BoxLayout(texte, BoxLayout.Y_AXIS));
            t.setAlignmentX(LEFT_ALIGNMENT);
            valeur.setAlignmentX(LEFT_ALIGNMENT);
            texte.add(javax.swing.Box.createVerticalGlue());
            texte.add(t);
            texte.add(valeur);
            texte.add(javax.swing.Box.createVerticalGlue());
            add(texte, BorderLayout.CENTER);
            setPreferredSize(new Dimension(200, 112));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(0, 60, 50, 28));
            g2.fillRoundRect(2, 4, w - 4, h - 6, 24, 24);
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, w - 3, h - 5, 24, 24);
            g2.setColor(mix(fond, couleurIcone, 0.25f));
            g2.drawRoundRect(0, 0, w - 4, h - 6, 24, 24);
            int d = 58;
            int bx = 14, by = (h - 5 - d) / 2;
            g2.setPaint(new GradientPaint(0, by, mix(badge, Color.WHITE, 0.35f), 0, by + d, badge));
            g2.fill(new Ellipse2D.Double(bx, by, d, d));
            g2.setColor(new Color(255, 255, 255, 140));
            g2.draw(new Ellipse2D.Double(bx + 1, by + 1, d - 2, d - 2));
            Icons.of(type, 32, couleurIcone).paintIcon(this, g2, bx + (d - 32) / 2, by + (d - 32) / 2);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Panneau blanc à coins arrondis. */
    public static class RoundPanel extends JPanel {
        public RoundPanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(new Color(0, 60, 50, 20));
            g2.fillRoundRect(1, 3, getWidth() - 3, getHeight() - 4, 22, 22);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 22, 22);
            g2.setColor(new Color(0xD3E4E0));
            g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 5, 22, 22);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Pastille de message colorée (ex. « Attention : Stock à surveiller ! »). */
    public static class Badge extends JComponent {
        private String texte = " ";
        private Color couleur = RED;
        private Type icone = Type.BELL;
        private final Font police = new Font("Segoe UI", Font.BOLD, 14);

        public void definir(String texte, Color couleur, Type icone) {
            this.texte = texte;
            this.couleur = couleur;
            this.icone = icone;
            FontMetrics fm = getFontMetrics(police);
            setPreferredSize(new Dimension(fm.stringWidth(texte) + 60, 36));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, mix(couleur, Color.WHITE, 0.15f), 0, h, couleur));
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            Icons.of(icone, 20, Color.WHITE).paintIcon(this, g2, 16, (h - 20) / 2);
            g2.setFont(police);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texte, 42, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // =====================================================================================
    /** Pied de page : vagues vertes, bouton Actualiser, slogan et feuilles. */
    public static class Footer extends JPanel {
        private final Font police = new Font("Georgia", Font.ITALIC, 22);

        public Footer(ActionListener actualiser) {
            super(new BorderLayout());
            setOpaque(true);
            setPreferredSize(new Dimension(100, 88));
            JPanel gauche = new JPanel(new GridBagLayout());
            gauche.setOpaque(false);
            gauche.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 0));
            gauche.add(new PillButton("Actualiser", Icons.of(Type.REFRESH, 22, Color.WHITE),
                    new Color(0x0E6F63), Color.WHITE, actualiser));
            add(gauche, BorderLayout.WEST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, h, new Color(0xE2F3EF)));
            g2.fillRect(0, 0, w, h);

            // vagues
            Path2D v1 = new Path2D.Double();
            v1.moveTo(0, h * 0.55);
            v1.curveTo(w * 0.15, h * 0.2, w * 0.3, h * 0.95, w * 0.5, h);
            v1.lineTo(0, h);
            v1.closePath();
                        g2.setColor(new Color(23, 156, 138, 90));
            g2.fill(v1);
            Path2D v2 = new Path2D.Double();
            v2.moveTo(w, h * 0.45);
            v2.curveTo(w * 0.85, h * 0.2, w * 0.72, h * 0.9, w * 0.55, h);
            v2.lineTo(w, h);
            v2.closePath();
            g2.setColor(new Color(23, 156, 138, 80));
            g2.fill(v2);

            // slogan
            String slogan = "Une meilleure gestion pour une meilleure santé";
            g2.setFont(police);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(slogan);
            int x = (w - tw) / 2;
            int y = h / 2 + 8;
            g2.setColor(TEAL_DARK);
            g2.drawString(slogan, x, y);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(alpha(TEAL, 200));
            g2.drawLine(Math.max(260, x - 190), y - 8, x - 18, y - 8);
            g2.drawLine(x + tw + 18, y - 8, Math.min(w - 170, x + tw + 190), y - 8);

            // feuilles + caducée
            dessinerFeuille(g2, w - 82, h - 18, 46, 20, -50, new Color(0x3DAA5C));
            dessinerFeuille(g2, w - 52, h - 20, 46, 20, -130, new Color(0x2E8B57));
            g2.setColor(TEAL_DARK);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(w - 66, h - 64, w - 66, h - 14);
            g2.draw(new java.awt.geom.Arc2D.Double(w - 80, h - 72, 28, 20, 180, 180, java.awt.geom.Arc2D.OPEN));
            g2.dispose();
        }

        private void dessinerFeuille(Graphics2D g, double cx, double cy, double l, double e, double angle, Color c) {
            Graphics2D f = (Graphics2D) g.create();
            f.rotate(Math.toRadians(angle), cx, cy);
            f.setColor(c);
            f.fill(new Ellipse2D.Double(cx, cy - e / 2, l, e));
            f.dispose();
        }
    }
}
