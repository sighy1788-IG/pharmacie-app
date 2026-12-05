package pharmacie.util;

import javax.swing.Icon;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Icônes vectorielles dessinées avec Java2D (aucune image à ajouter au projet).
 * Chaque icône est dessinée dans une grille de 100 x 100 puis mise à l'échelle.
 */
public final class Icons {

    public enum Type { HOME, PILL, TRUCK, PEOPLE, CART, BOX, BAG, ALERT, ALERT_CIRCLE, BELL, POWER, REFRESH, USER, BARCODE, CROSS }

    private Icons() { }

    /** Crée une icône Swing de la taille (en pixels) et de la couleur demandées. */
    public static Icon of(Type type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                paint(g2, type, size);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }

            @Override
            public int getIconHeight() { return size; }
        };
    }

    /** Dessine l'icône à l'origine (0,0) avec la couleur courante de g, dans un carré de « s » pixels. */
    public static void paint(Graphics2D g0, Type type, double s) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(s / 100.0, s / 100.0);
        Color c = g.getColor();
        switch (type) {
            case HOME: {
                Path2D p = new Path2D.Double();
                p.moveTo(50, 8); p.lineTo(94, 48); p.lineTo(82, 48); p.lineTo(82, 90);
                p.lineTo(60, 90); p.lineTo(60, 62); p.lineTo(40, 62); p.lineTo(40, 90);
                p.lineTo(18, 90); p.lineTo(18, 48); p.lineTo(6, 48); p.closePath();
                g.fill(p);
                break;
            }
            case PILL: {
                AffineTransform old = g.getTransform();
                g.rotate(Math.toRadians(-45), 50, 50);
                RoundRectangle2D caps = new RoundRectangle2D.Double(10, 31, 80, 38, 38, 38);
                g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(caps);
                Area half = new Area(caps);
                half.intersect(new Area(new Rectangle2D.Double(10, 31, 40, 38)));
                g.fill(half);
                g.setTransform(old);
                break;
            }
            case TRUCK: {
                g.fill(new RoundRectangle2D.Double(4, 24, 54, 44, 8, 8));
                Path2D cab = new Path2D.Double();
                cab.moveTo(62, 38); cab.lineTo(80, 38); cab.lineTo(96, 54); cab.lineTo(96, 68); cab.lineTo(62, 68);
                cab.closePath();
                g.fill(cab);
                g.fill(new Ellipse2D.Double(14, 62, 22, 22));
                g.fill(new Ellipse2D.Double(66, 62, 22, 22));
                g.setColor(new Color(255, 255, 255, 230));
                g.fill(new Ellipse2D.Double(20, 68, 10, 10));
                g.fill(new Ellipse2D.Double(72, 68, 10, 10));
                break;
            }
            case PEOPLE: {
                g.fill(new Ellipse2D.Double(36, 14, 28, 28));
                g.fill(new Arc2D.Double(22, 48, 56, 68, 0, 180, Arc2D.CHORD));
                g.setColor(withAlpha(c, 190));
                g.fill(new Ellipse2D.Double(6, 28, 22, 22));
                g.fill(new Ellipse2D.Double(72, 28, 22, 22));
                g.fill(new Arc2D.Double(0, 56, 32, 44, 0, 180, Arc2D.CHORD));
                g.fill(new Arc2D.Double(68, 56, 32, 44, 0, 180, Arc2D.CHORD));
                break;
            }
            case CART: {
                g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D h = new Path2D.Double();
                h.moveTo(5, 14); h.lineTo(20, 14); h.lineTo(32, 68); h.lineTo(82, 68);
                g.draw(h);
                Path2D basket = new Path2D.Double();
                basket.moveTo(24, 28); basket.lineTo(94, 28); basket.lineTo(84, 58); basket.lineTo(33, 58);
                basket.closePath();
                g.fill(basket);
                g.fill(new Ellipse2D.Double(32, 76, 16, 16));
                g.fill(new Ellipse2D.Double(68, 76, 16, 16));
                break;
            }
            case BOX: {
                Path2D hex = new Path2D.Double();
                hex.moveTo(50, 6); hex.lineTo(92, 27); hex.lineTo(92, 73); hex.lineTo(50, 94);
                hex.lineTo(8, 73); hex.lineTo(8, 27); hex.closePath();
                g.fill(hex);
                Path2D top = new Path2D.Double();
                top.moveTo(50, 6); top.lineTo(92, 27); top.lineTo(50, 48); top.lineTo(8, 27); top.closePath();
                g.setColor(new Color(255, 255, 255, 95));
                g.fill(top);
                g.setColor(new Color(255, 255, 255, 200));
                g.setStroke(new BasicStroke(4f));
                g.drawLine(50, 48, 50, 94);
                break;
            }
            case BAG: {
                Path2D neck = new Path2D.Double();
                neck.moveTo(34, 8); neck.lineTo(66, 8); neck.lineTo(58, 30); neck.lineTo(42, 30); neck.closePath();
                g.fill(neck);
                g.fill(new Ellipse2D.Double(12, 26, 76, 70));
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("$", 50 - fm.stringWidth("$") / 2f, 80);
                break;
            }
            case ALERT: {
                Path2D t = new Path2D.Double();
                t.moveTo(50, 6); t.lineTo(96, 90); t.lineTo(4, 90); t.closePath();
                g.fill(t);
                g.setColor(Color.WHITE);
                g.fill(new RoundRectangle2D.Double(44, 34, 12, 30, 6, 6));
                g.fill(new Ellipse2D.Double(43.5, 71, 13, 13));
                break;
            }
            case ALERT_CIRCLE: {
                g.fill(new Ellipse2D.Double(2, 2, 96, 96));
                g.setColor(Color.WHITE);
                g.fill(new RoundRectangle2D.Double(43, 20, 14, 38, 7, 7));
                g.fill(new Ellipse2D.Double(42.5, 66, 15, 15));
                break;
            }
            case BELL: {
                Path2D b = new Path2D.Double();
                b.moveTo(18, 74); b.curveTo(18, 40, 30, 20, 50, 20);
                b.curveTo(70, 20, 82, 40, 82, 74); b.closePath();
                g.fill(b);
                g.fill(new RoundRectangle2D.Double(10, 70, 80, 10, 10, 10));
                g.fill(new Ellipse2D.Double(41, 82, 18, 14));
                g.fill(new Ellipse2D.Double(43, 8, 14, 14));
                break;
            }
            case POWER: {
                g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(16, 20, 68, 68, 125, 290, Arc2D.OPEN));
                g.drawLine(50, 8, 50, 50);
                break;
            }
            case REFRESH: {
                g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(16, 16, 68, 68, 50, 250, Arc2D.OPEN));
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(70, 4); arrow.lineTo(96, 30); arrow.lineTo(60, 36); arrow.closePath();
                g.fill(arrow);
                break;
            }
            case USER: {
                g.fill(new Ellipse2D.Double(32, 8, 36, 36));
                g.fill(new Arc2D.Double(14, 52, 72, 80, 0, 180, Arc2D.CHORD));
                break;
            }
            case BARCODE: {
                double[][] bars = {{8, 6}, {19, 3}, {26, 8}, {38, 3}, {45, 6}, {55, 9}, {68, 3}, {75, 6}, {85, 4}};
                for (double[] b : bars) {
                    g.fill(new Rectangle2D.Double(b[0], 14, b[1], 72));
                }
                break;
            }
            case CROSS: {
                g.fill(new RoundRectangle2D.Double(34, 4, 32, 92, 10, 10));
                g.fill(new RoundRectangle2D.Double(4, 34, 92, 32, 10, 10));
                break;
            }
            default:
                break;
        }
        g.dispose();
    }

    private static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** Utilisé pour rendre un composant semi-transparent. */
    public static AlphaComposite alpha(float a) {
        return AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a);
    }
}
