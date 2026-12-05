package pharmacie.ui;

import pharmacie.dao.ApprovisionnementDAO;
import pharmacie.dao.FournisseurDAO;
import pharmacie.dao.MedicamentDAO;
import pharmacie.model.Approvisionnement;
import pharmacie.model.Fournisseur;
import pharmacie.model.LigneApprovisionnement;
import pharmacie.model.Medicament;
import pharmacie.util.PharmacieException;
import pharmacie.util.Refreshable;
import pharmacie.util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class StockPanel extends JPanel implements Refreshable {
    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private final ApprovisionnementDAO approDAO = new ApprovisionnementDAO();

    private final DefaultTableModel modeleStock =
            UIUtil.modeleNonEditable("ID", "Médicament", "Prix (DH)", "Quantité", "Seuil min.", "Statut");
    private final DefaultTableModel modeleAppro =
            UIUtil.modeleNonEditable("N°", "Date", "Fournisseur", "Enregistré par", "Montant (DH)");
    private final JCheckBox seulementFaible = new JCheckBox("Afficher uniquement le stock faible");
    private List<Medicament> medicaments = new ArrayList<>();
    private List<Approvisionnement> approvisionnements = new ArrayList<>();
    private final JTable tableAppro;

    public StockPanel() {
        super(new BorderLayout());
        JTable tableStock = UIUtil.creerTable(modeleStock,
                i -> i < medicaments.size() && medicaments.get(i).isStockFaible());
        tableAppro = UIUtil.creerTable(modeleAppro);

        // --- onglet état du stock
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        seulementFaible.addActionListener(e -> chargerStock());
        haut.add(seulementFaible);
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(UIUtil.bouton("Nouvel approvisionnement...", e -> nouvelApprovisionnement()));
        bas.add(UIUtil.bouton("Actualiser", e -> refresh()));
        JPanel ongletStock = new JPanel(new BorderLayout(8, 8));
        ongletStock.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ongletStock.add(haut, BorderLayout.NORTH);
        ongletStock.add(new JScrollPane(tableStock), BorderLayout.CENTER);
        ongletStock.add(bas, BorderLayout.SOUTH);

        // --- onglet historique des approvisionnements
        JPanel basAppro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        basAppro.add(UIUtil.bouton("Voir le détail", e -> afficherDetail()));
        basAppro.add(UIUtil.bouton("Actualiser", e -> refresh()));
        tableAppro.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) afficherDetail();
            }
        });
        JPanel ongletAppro = new JPanel(new BorderLayout(8, 8));
        ongletAppro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ongletAppro.add(new JScrollPane(tableAppro), BorderLayout.CENTER);
        ongletAppro.add(basAppro, BorderLayout.SOUTH);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("État du stock", ongletStock);
        onglets.addTab("Approvisionnements", ongletAppro);
        add(onglets, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        chargerStock();
        chargerApprovisionnements();
    }

    private void chargerStock() {
        try {
            medicaments = seulementFaible.isSelected() ? medicamentDAO.listerStockFaible() : medicamentDAO.lister();
            modeleStock.setRowCount(0);
            for (Medicament m : medicaments) {
                modeleStock.addRow(new Object[]{m.getId(), m.getNom(), m.getPrix(), m.getQuantite(),
                        m.getSeuilMin(), m.isStockFaible() ? "STOCK FAIBLE" : "OK"});
            }
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    private void chargerApprovisionnements() {
        try {
            approvisionnements = approDAO.lister();
            modeleAppro.setRowCount(0);
            for (Approvisionnement a : approvisionnements) {
                modeleAppro.addRow(new Object[]{a.getId(), UIUtil.formatDate(a.getDate()),
                        a.getNomFournisseur(), a.getNomUtilisateur(), a.getMontantTotal()});
            }
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    private void nouvelApprovisionnement() {
        try {
            List<Fournisseur> fournisseurs = fournisseurDAO.lister();
            List<Medicament> liste = medicamentDAO.lister();
            if (fournisseurs.isEmpty()) {
                UIUtil.info(this, "Ajoutez d'abord un fournisseur.");
                return;
            }
            if (liste.isEmpty()) {
                UIUtil.info(this, "Ajoutez d'abord un médicament.");
                return;
            }
            ApprovisionnementDialog dialogue =
                    new ApprovisionnementDialog(SwingUtilities.getWindowAncestor(this), fournisseurs, liste);
            dialogue.setVisible(true);
            if (dialogue.isEnregistre()) refresh();
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    private void afficherDetail() {
        int row = tableAppro.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Sélectionnez un approvisionnement.");
            return;
        }
        Approvisionnement a = approvisionnements.get(tableAppro.convertRowIndexToModel(row));
        try {
            List<Object[]> rows = new ArrayList<>();
            for (LigneApprovisionnement l : approDAO.lignes(a.getId())) {
                rows.add(new Object[]{l.getNomMedicament(), l.getQuantite(), l.getPrixAchat(), l.getSousTotal()});
            }
            UIUtil.afficherTableau(this, "Approvisionnement n° " + a.getId() + " - " + a.getNomFournisseur(),
                    new String[]{"Médicament", "Quantité", "Prix d'achat (DH)", "Sous-total (DH)"},
                    rows, "Total : " + UIUtil.formatMontant(a.getMontantTotal()));
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }
}
