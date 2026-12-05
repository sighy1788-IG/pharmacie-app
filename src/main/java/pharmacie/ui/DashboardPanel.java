package pharmacie.ui;

import pharmacie.dao.ClientDAO;
import pharmacie.dao.FournisseurDAO;
import pharmacie.dao.MedicamentDAO;
import pharmacie.dao.VenteDAO;
import pharmacie.model.Medicament;
import pharmacie.util.Icons;
import pharmacie.util.Icons.Type;
import pharmacie.util.PharmacieException;
import pharmacie.util.Refreshable;
import pharmacie.util.UIUtil;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/** Tableau de bord : cartes de statistiques, médicaments en stock faible et pied de page. */
public class DashboardPanel extends JPanel implements Refreshable {
    private static final Font POLICE_CELLULE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Color ROUGE = new Color(0xD90A1E);
    private static final Color LIGNE = new Color(0xF1C7CD);

    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private final VenteDAO venteDAO = new VenteDAO();

    private final JLabel valMedicaments = new JLabel("0");
    private final JLabel valClients = new JLabel("0");
    private final JLabel valFournisseurs = new JLabel("0");
    private final JLabel valVentes = new JLabel("0");
    private final JLabel valCA = new JLabel("0.00 DH");
    private final Widgets.Badge badge = new Widgets.Badge();
    private final DefaultTableModel modeleStockFaible =
            UIUtil.modeleNonEditable("ID", "Médicament", "Quantité", "Seuil min.");

    public DashboardPanel() {
        super(new BorderLayout(0, 0));
        setBackground(Widgets.BG);

        // --- cartes
        valCA.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JPanel cartes = new JPanel(new GridLayout(1, 5, 12, 0));
        cartes.setOpaque(false);
        cartes.add(new Widgets.StatCard("Médicaments", valMedicaments, Type.PILL,
                new Color(0xE6F6F2), new Color(0x9BE0CD), new Color(0x1B8A78)));
        cartes.add(new Widgets.StatCard("Clients", valClients, Type.PEOPLE,
                new Color(0xE6F0FB), new Color(0xB5D6F6), new Color(0x1F5FBF)));
        cartes.add(new Widgets.StatCard("Fournisseurs", valFournisseurs, Type.TRUCK,
                new Color(0xF1E8FA), new Color(0xDCC3F2), new Color(0x6B35B5)));
        cartes.add(new Widgets.StatCard("Ventes", valVentes, Type.CART,
                new Color(0xE8F6EA), new Color(0xA8DDB0), new Color(0x2E8B3E)));
        cartes.add(new Widgets.StatCard("Chiffre d'affaires", valCA, Type.BAG,
                new Color(0xFDF3E3), new Color(0xF8DC9A), new Color(0xC27C0E)));

        // --- carte « stock faible »
        JLabel titre = new JLabel("Médicaments en stock faible (quantité < seuil minimal)",
                Icons.of(Type.ALERT, 34, ROUGE), SwingConstants.LEFT);
        titre.setIconTextGap(12);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titre.setForeground(new Color(0x1E2F2C));
        JPanel enteteCarte = new JPanel(new BorderLayout());
        enteteCarte.setOpaque(false);
        enteteCarte.add(titre, BorderLayout.WEST);
        JPanel zoneBadge = new JPanel(new java.awt.GridBagLayout());
        zoneBadge.setOpaque(false);
        zoneBadge.add(badge);
        enteteCarte.add(zoneBadge, BorderLayout.EAST);

        JTable table = creerTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xD3E4E0)));
        scroll.getViewport().setBackground(Color.WHITE);

        Widgets.RoundPanel carteStock = new Widgets.RoundPanel(new BorderLayout(0, 10));
        carteStock.setBorder(BorderFactory.createEmptyBorder(14, 14, 16, 14));
        carteStock.add(enteteCarte, BorderLayout.NORTH);
        carteStock.add(scroll, BorderLayout.CENTER);

        JPanel milieu = new JPanel(new BorderLayout(0, 14));
        milieu.setOpaque(false);
        milieu.setBorder(BorderFactory.createEmptyBorder(14, 12, 8, 12));
        milieu.add(cartes, BorderLayout.NORTH);
        milieu.add(carteStock, BorderLayout.CENTER);

        add(milieu, BorderLayout.CENTER);
        add(new Widgets.Footer(e -> refresh()), BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------ tableau
    private JTable creerTable() {
        JTable table = new JTable(modeleStockFaible);
        table.setRowHeight(46);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LIGNE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);

        TableCellRenderer cellule = (t, valeur, sel, foc, ligne, col) -> {
            JLabel l = new JLabel(valeur == null ? "" : String.valueOf(valeur));
            l.setFont(POLICE_CELLULE);
            l.setOpaque(true);
            l.setBackground(sel ? new Color(0xF6B9C1) : Widgets.PINK);
            l.setForeground(col >= 2 ? ROUGE : new Color(0x151515));
            l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            if (col == 3) {   // dernière colonne : icône d'alerte à droite
                JPanel p = new JPanel(new BorderLayout());
                p.setOpaque(true);
                p.setBackground(l.getBackground());
                l.setOpaque(false);
                p.add(l, BorderLayout.CENTER);
                p.add(new JLabel(Icons.of(Type.ALERT_CIRCLE, 28, ROUGE)) {{
                    setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
                }}, BorderLayout.EAST);
                return p;
            }
            return l;
        };
        for (Class<?> c : new Class<?>[]{Object.class, Number.class, Integer.class, String.class}) {
            table.setDefaultRenderer(c, cellule);
        }

        final Type[] icones = {Type.BARCODE, Type.PILL, Type.BOX, Type.ALERT};
        JTableHeader entete = table.getTableHeader();
        entete.setPreferredSize(new Dimension(100, 46));
        entete.setDefaultRenderer((t, valeur, sel, foc, ligne, col) -> {
            Icon ic = Icons.of(icones[Math.min(col, icones.length - 1)], 22, Color.WHITE);
            JLabel l = new JLabel(String.valueOf(valeur), ic, SwingConstants.LEFT);
            l.setIconTextGap(12);
            l.setFont(new Font("Segoe UI", Font.BOLD, 15));
            l.setForeground(Color.WHITE);
            l.setOpaque(true);
            l.setBackground(Widgets.TEAL_DARK);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, col == 0 ? 0 : 1, 0, 0, new Color(0x2C8277)),
                    BorderFactory.createEmptyBorder(0, 16, 0, 8)));
            return l;
        });
        return table;
    }

    // ------------------------------------------------------------ données
    @Override
    public void refresh() {
        try {
            afficher(medicamentDAO.compter(), clientDAO.compter(), fournisseurDAO.compter(),
                    venteDAO.compter(), venteDAO.chiffreAffaires(), medicamentDAO.listerStockFaible());
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    /** Affiche les valeurs (séparé de refresh() pour pouvoir être testé sans base de données). */
    void afficher(int medicaments, int clients, int fournisseurs, int ventes, double ca, List<Medicament> faibles) {
        valMedicaments.setText(String.valueOf(medicaments));
        valClients.setText(String.valueOf(clients));
        valFournisseurs.setText(String.valueOf(fournisseurs));
        valVentes.setText(String.valueOf(ventes));
        valCA.setText(UIUtil.formatMontant(ca));

        modeleStockFaible.setRowCount(0);
        for (Medicament m : faibles) {
            modeleStockFaible.addRow(new Object[]{m.getId(), m.getNom(), m.getQuantite(), m.getSeuilMin()});
        }
        if (faibles.isEmpty()) {
            badge.definir("Tous les stocks sont suffisants", new Color(0x2E9E5B), Type.HOME);
        } else {
            badge.definir("Attention : Stock à surveiller !", new Color(0xE5304B), Type.BELL);
        }
    }
}
