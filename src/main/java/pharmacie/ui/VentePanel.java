package pharmacie.ui;

import pharmacie.dao.ClientDAO;
import pharmacie.dao.MedicamentDAO;
import pharmacie.dao.VenteDAO;
import pharmacie.model.Client;
import pharmacie.model.LigneVente;
import pharmacie.model.Medicament;
import pharmacie.model.Utilisateur;
import pharmacie.model.Vente;
import pharmacie.util.PharmacieException;
import pharmacie.util.Refreshable;
import pharmacie.util.Session;
import pharmacie.util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class VentePanel extends JPanel implements Refreshable {
    private static final Client CLIENT_PASSAGE = new Client(0, "Client de passage", "", "", "", "");

    private final VenteDAO venteDAO = new VenteDAO();
    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final ClientDAO clientDAO = new ClientDAO();

    // nouvelle vente
    private final JComboBox<Client> comboClient = new JComboBox<>();
    private final JComboBox<Medicament> comboMedicament = new JComboBox<>();
    private final JSpinner spinQuantite = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final DefaultTableModel modelePanier =
            UIUtil.modeleNonEditable("Médicament", "Prix unitaire (DH)", "Quantité", "Sous-total (DH)");
    private final JTable tablePanier = UIUtil.creerTable(modelePanier);
    private final List<LigneVente> panier = new ArrayList<>();
    private final JLabel labelTotal = new JLabel();

    // historique
    private final DefaultTableModel modeleHistorique =
            UIUtil.modeleNonEditable("N°", "Date", "Client", "Vendeur", "Montant (DH)");
    private final JTable tableHistorique = UIUtil.creerTable(modeleHistorique);
    private List<Vente> ventes = new ArrayList<>();

    public VentePanel() {
        super(new BorderLayout());
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Nouvelle vente", construireOngletNouvelleVente());
        onglets.addTab("Historique des ventes", construireOngletHistorique());
        add(onglets, BorderLayout.CENTER);
        mettreAJourPanier();
    }

    // ------------------------------------------------------------ construction UI
    private JPanel construireOngletNouvelleVente() {
        comboClient.setPreferredSize(new Dimension(220, 26));
        comboMedicament.setPreferredSize(new Dimension(380, 26));
        comboMedicament.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                                                          boolean selectionne, boolean focus) {
                super.getListCellRendererComponent(liste, valeur, index, selectionne, focus);
                if (valeur instanceof Medicament) {
                    Medicament m = (Medicament) valeur;
                    setText(m.getNom() + " - " + UIUtil.formatMontant(m.getPrix())
                            + " (stock : " + m.getQuantite() + ")");
                }
                return this;
            }
        });

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ligne1.add(new JLabel("Client :"));
        ligne1.add(comboClient);
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ligne2.add(new JLabel("Médicament :"));
        ligne2.add(comboMedicament);
        ligne2.add(new JLabel("Quantité :"));
        ligne2.add(spinQuantite);
        ligne2.add(UIUtil.bouton("Ajouter au panier", e -> ajouterAuPanier()));
        JPanel haut = new JPanel(new GridLayout(2, 1));
        haut.add(ligne1);
        haut.add(ligne2);

        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gauche.add(UIUtil.bouton("Retirer la ligne", e -> retirerDuPanier()));
        gauche.add(UIUtil.bouton("Vider le panier", e -> {
            panier.clear();
            mettreAJourPanier();
        }));
        labelTotal.setFont(labelTotal.getFont().deriveFont(Font.BOLD, 16f));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        droite.add(labelTotal);
        droite.add(UIUtil.bouton("Enregistrer la vente", e -> enregistrerVente()));
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(gauche, BorderLayout.WEST);
        bas.add(droite, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(haut, BorderLayout.NORTH);
        p.add(new JScrollPane(tablePanier), BorderLayout.CENTER);
        p.add(bas, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construireOngletHistorique() {
        tableHistorique.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) afficherDetail();
            }
        });
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(UIUtil.bouton("Détail de la vente", e -> afficherDetail()));
        bas.add(UIUtil.bouton("Actualiser", e -> refresh()));
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tableHistorique), BorderLayout.CENTER);
        p.add(bas, BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------ données
    @Override
    public void refresh() {
        try {
            comboClient.removeAllItems();
            comboClient.addItem(CLIENT_PASSAGE);
            for (Client c : clientDAO.lister()) comboClient.addItem(c);

            comboMedicament.removeAllItems();
            for (Medicament m : medicamentDAO.lister()) comboMedicament.addItem(m);

            ventes = venteDAO.lister();
            modeleHistorique.setRowCount(0);
            for (Vente v : ventes) {
                modeleHistorique.addRow(new Object[]{v.getId(), UIUtil.formatDate(v.getDate()),
                        v.getNomClient(), v.getNomUtilisateur(), v.getMontantTotal()});
            }
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    // ------------------------------------------------------------ panier
    private LigneVente trouverLigne(int idMedicament) {
        for (LigneVente l : panier) {
            if (l.getIdMedicament() == idMedicament) return l;
        }
        return null;
    }

    private void ajouterAuPanier() {
        Medicament m = (Medicament) comboMedicament.getSelectedItem();
        if (m == null) {
            UIUtil.erreur(this, "Sélectionnez un médicament.");
            return;
        }
        int quantite = (Integer) spinQuantite.getValue();
        LigneVente existante = trouverLigne(m.getId());
        int dejaDansPanier = existante == null ? 0 : existante.getQuantite();
        if (dejaDansPanier + quantite > m.getQuantite()) {
            UIUtil.erreur(this, "Stock insuffisant pour " + m.getNom() + " : "
                    + m.getQuantite() + " unité(s) disponible(s).");
            return;
        }
        if (existante != null) {
            existante.setQuantite(dejaDansPanier + quantite);
        } else {
            panier.add(new LigneVente(m.getId(), m.getNom(), quantite, m.getPrix()));
        }
        spinQuantite.setValue(1);
        mettreAJourPanier();
    }

    private void retirerDuPanier() {
        int row = tablePanier.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Sélectionnez une ligne à retirer.");
            return;
        }
        panier.remove(tablePanier.convertRowIndexToModel(row));
        mettreAJourPanier();
    }

    /** Recalcule automatiquement le montant total. */
    private void mettreAJourPanier() {
        modelePanier.setRowCount(0);
        double total = 0;
        for (LigneVente l : panier) {
            modelePanier.addRow(new Object[]{l.getNomMedicament(), l.getPrixUnitaire(),
                    l.getQuantite(), l.getSousTotal()});
            total += l.getSousTotal();
        }
        labelTotal.setText("Total : " + UIUtil.formatMontant(total));
    }

    private void enregistrerVente() {
        if (panier.isEmpty()) {
            UIUtil.erreur(this, "Le panier est vide : ajoutez au moins un médicament.");
            return;
        }
        Vente vente = new Vente();
        Client client = (Client) comboClient.getSelectedItem();
        vente.setIdClient(client == null ? 0 : client.getId());
        Utilisateur u = Session.getUtilisateur();
        if (u != null) vente.setIdUtilisateur(u.getId());
        for (LigneVente l : panier) vente.ajouterLigne(l);
        try {
            venteDAO.enregistrer(vente);
            UIUtil.info(this, "Vente n° " + vente.getId() + " enregistrée.\nMontant total : "
                    + UIUtil.formatMontant(vente.getMontantTotal()));
            panier.clear();
            mettreAJourPanier();
            refresh(); // stock et historique à jour
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
            refresh();
        }
    }

    // ------------------------------------------------------------ détail
    private void afficherDetail() {
        int row = tableHistorique.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Sélectionnez une vente dans le tableau.");
            return;
        }
        Vente v = ventes.get(tableHistorique.convertRowIndexToModel(row));
        try {
            List<Object[]> rows = new ArrayList<>();
            for (LigneVente l : venteDAO.lignes(v.getId())) {
                rows.add(new Object[]{l.getNomMedicament(), l.getPrixUnitaire(), l.getQuantite(), l.getSousTotal()});
            }
            UIUtil.afficherTableau(this,
                    "Vente n° " + v.getId() + " - " + UIUtil.formatDate(v.getDate()) + " - " + v.getNomClient(),
                    new String[]{"Médicament", "Prix unitaire (DH)", "Quantité", "Sous-total (DH)"},
                    rows, "Total : " + UIUtil.formatMontant(v.getMontantTotal()));
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }
}
