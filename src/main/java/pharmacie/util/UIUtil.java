package pharmacie.util;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.IntPredicate;

/** Méthodes utilitaires pour l'interface Swing et la validation de saisie. */
public final class UIUtil {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color COULEUR_ALERTE = new Color(180, 0, 0);

    private UIUtil() { }

    // Palette de l'application (vert pharmacie)
    public static final Color VERT = new Color(0x1B7F79);
    public static final Color VERT_CLAIR = new Color(0xE8F3EE);
    public static final Color ROUGE = new Color(0xB03A2E);

    /** Applique le thème Nimbus avec les couleurs de la pharmacie (à appeler avant de créer les fenêtres). */
    public static void initLookAndFeel() {
        try {
            // les couleurs doivent être définies AVANT de choisir le Look and Feel
            UIManager.put("nimbusBase", VERT);
            UIManager.put("nimbusBlueGrey", new Color(0x6FA39F));
            UIManager.put("control", new Color(0xF4F8F7));
            UIManager.put("nimbusSelectionBackground", VERT);
            UIManager.put("nimbusFocus", VERT);
            UIManager.put("Table.alternateRowColor", new Color(0xEEF6F4));
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // on garde le look par défaut
        }
    }

    // ---------------------------------------------------------- messages
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmer(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ---------------------------------------------------------- formats
    public static String formatMontant(double montant) {
        return String.format(Locale.US, "%,.2f DH", montant);
    }

    public static String formatDate(LocalDateTime date) {
        return date == null ? "" : date.format(FORMAT_DATE);
    }

    // ---------------------------------------------------------- validation
    public static String requis(String valeur, String champ) throws PharmacieException {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new PharmacieException(champ + " est obligatoire.");
        }
        return valeur.trim();
    }

    public static int entier(String valeur, String champ) throws PharmacieException {
        try {
            return Integer.parseInt(requis(valeur, champ));
        } catch (NumberFormatException e) {
            throw new PharmacieException(champ + " doit être un nombre entier.");
        }
    }

    public static double decimal(String valeur, String champ) throws PharmacieException {
        try {
            return Double.parseDouble(requis(valeur, champ).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new PharmacieException(champ + " doit être un nombre valide.");
        }
    }

    public static String emailOptionnel(String valeur) throws PharmacieException {
        String v = valeur == null ? "" : valeur.trim();
        if (!v.isEmpty() && !v.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new PharmacieException("L'adresse email n'est pas valide.");
        }
        return v;
    }

    // ---------------------------------------------------------- composants
    public static JButton bouton(String texte, ActionListener action) {
        JButton b = new JButton(texte);
        b.addActionListener(action);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        if (texte.startsWith("Supprimer") || texte.startsWith("Déconnexion")) {
            b.setForeground(ROUGE);   // actions sensibles en rouge
        }
        return b;
    }

    /** Modèle de tableau non éditable (le tri respecte le type des valeurs). */
    public static DefaultTableModel modeleNonEditable(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int column) {
                if (getRowCount() > 0 && getValueAt(0, column) != null) {
                    return getValueAt(0, column).getClass();
                }
                return Object.class;
            }
        };
    }

    public static JTable creerTable(DefaultTableModel modele) {
        return creerTable(modele, null);
    }

    /**
     * Crée une table triable. Les lignes pour lesquelles {@code alerte} renvoie vrai
     * (indice dans le modèle) sont affichées en rouge.
     */
    public static JTable creerTable(DefaultTableModel modele, IntPredicate alerte) {
        JTable table = new JTable(modele);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer rendu = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur, boolean selectionne,
                                                           boolean focus, int ligne, int colonne) {
                Object affiche = valeur instanceof Double ? String.format(Locale.US, "%.2f", (Double) valeur) : valeur;
                Component c = super.getTableCellRendererComponent(t, affiche, selectionne, focus, ligne, colonne);
                setHorizontalAlignment(valeur instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                boolean enAlerte = alerte != null && alerte.test(t.convertRowIndexToModel(ligne));
                if (selectionne) {
                    c.setForeground(t.getSelectionForeground());
                } else {
                    c.setForeground(enAlerte ? COULEUR_ALERTE : t.getForeground());
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, rendu);
        table.setDefaultRenderer(Number.class, rendu);
        table.setDefaultRenderer(Double.class, rendu);
        return table;
    }

    /**
     * Affiche un formulaire (une zone de texte par libellé).
     * @return les valeurs saisies, ou null si l'utilisateur annule.
     */
    public static String[] formulaire(Component parent, String titre, String[] libelles, String[] valeurs) {
        JPanel panneau = new JPanel(new GridBagLayout());
        JTextField[] champs = new JTextField[libelles.length];
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < libelles.length; i++) {
            champs[i] = new JTextField(valeurs != null && valeurs[i] != null ? valeurs[i] : "", 26);
            g.gridx = 0; g.gridy = i; g.fill = GridBagConstraints.NONE; g.weightx = 0;
            panneau.add(new JLabel(libelles[i] + " :"), g);
            g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
            panneau.add(champs[i], g);
        }
        int choix = JOptionPane.showConfirmDialog(parent, panneau, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) return null;
        String[] resultat = new String[champs.length];
        for (int i = 0; i < champs.length; i++) resultat[i] = champs[i].getText().trim();
        return resultat;
    }

    /** Affiche un tableau en lecture seule dans une boîte de dialogue. */
    public static void afficherTableau(Component parent, String titre, String[] colonnes,
                                       List<Object[]> lignes, String pied) {
        DefaultTableModel modele = modeleNonEditable(colonnes);
        for (Object[] l : lignes) modele.addRow(l);
        JTable table = creerTable(modele);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(560, 220));
        JPanel panneau = new JPanel(new BorderLayout(6, 6));
        panneau.add(scroll, BorderLayout.CENTER);
        if (pied != null) {
            JLabel l = new JLabel(pied, SwingConstants.RIGHT);
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
            panneau.add(l, BorderLayout.SOUTH);
        }
        JOptionPane.showMessageDialog(parent, panneau, titre, JOptionPane.PLAIN_MESSAGE);
    }
}