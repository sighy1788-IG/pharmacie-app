package pharmacie.ui;

import pharmacie.dao.ApprovisionnementDAO;
import pharmacie.model.Approvisionnement;
import pharmacie.model.Fournisseur;
import pharmacie.model.LigneApprovisionnement;
import pharmacie.model.Medicament;
import pharmacie.model.Utilisateur;
import pharmacie.util.PharmacieException;
import pharmacie.util.Session;
import pharmacie.util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Fenêtre d'enregistrement d'un approvisionnement auprès d'un fournisseur. */
public class ApprovisionnementDialog extends JDialog {
    private final ApprovisionnementDAO dao = new ApprovisionnementDAO();
    private final JComboBox<Fournisseur> comboFournisseur;
    private final JComboBox<Medicament> comboMedicament;
    private final JSpinner spinQuantite = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField champPrix = new JTextField("0.00", 8);
    private final DefaultTableModel modele =
            UIUtil.modeleNonEditable("Médicament", "Quantité", "Prix d'achat (DH)", "Sous-total (DH)");
    private final JTable table = UIUtil.creerTable(modele);
    private final List<LigneApprovisionnement> lignes = new ArrayList<>();
    private final JLabel labelTotal = new JLabel();
    private boolean enregistre = false;

    public ApprovisionnementDialog(Window parent, List<Fournisseur> fournisseurs, List<Medicament> medicaments) {
        super(parent, "Nouvel approvisionnement", ModalityType.APPLICATION_MODAL);
        comboFournisseur = new JComboBox<>(fournisseurs.toArray(new Fournisseur[0]));
        comboMedicament = new JComboBox<>(medicaments.toArray(new Medicament[0]));

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ligne1.add(new JLabel("Fournisseur :"));
        ligne1.add(comboFournisseur);
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ligne2.add(new JLabel("Médicament :"));
        ligne2.add(comboMedicament);
        ligne2.add(new JLabel("Quantité :"));
        ligne2.add(spinQuantite);
        ligne2.add(new JLabel("Prix d'achat :"));
        ligne2.add(champPrix);
        ligne2.add(UIUtil.bouton("Ajouter la ligne", e -> ajouterLigne()));
        JPanel haut = new JPanel(new GridLayout(2, 1));
        haut.add(ligne1);
        haut.add(ligne2);

        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gauche.add(UIUtil.bouton("Retirer la ligne", e -> retirerLigne()));
        labelTotal.setFont(labelTotal.getFont().deriveFont(Font.BOLD, 14f));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        droite.add(labelTotal);
        droite.add(UIUtil.bouton("Enregistrer", e -> enregistrer()));
        droite.add(UIUtil.bouton("Annuler", e -> dispose()));
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(gauche, BorderLayout.WEST);
        bas.add(droite, BorderLayout.EAST);

        setLayout(new BorderLayout(6, 6));
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        mettreAJourTable();

        setSize(820, 460);
        setLocationRelativeTo(parent);
    }

    public boolean isEnregistre() {
        return enregistre;
    }

    private void ajouterLigne() {
        Medicament m = (Medicament) comboMedicament.getSelectedItem();
        if (m == null) {
            UIUtil.erreur(this, "Sélectionnez un médicament.");
            return;
        }
        try {
            double prix = UIUtil.decimal(champPrix.getText(), "Le prix d'achat");
            if (prix < 0) throw new PharmacieException("Le prix d'achat ne peut pas être négatif.");
            int quantite = (Integer) spinQuantite.getValue();
            LigneApprovisionnement existante = null;
            for (LigneApprovisionnement l : lignes) {
                if (l.getIdMedicament() == m.getId()) existante = l;
            }
            if (existante != null) {
                existante.setQuantite(existante.getQuantite() + quantite);
                existante.setPrixAchat(prix);
            } else {
                lignes.add(new LigneApprovisionnement(m.getId(), m.getNom(), quantite, prix));
            }
            mettreAJourTable();
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    private void retirerLigne() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Sélectionnez une ligne à retirer.");
            return;
        }
        lignes.remove(table.convertRowIndexToModel(row));
        mettreAJourTable();
    }

    private void mettreAJourTable() {
        modele.setRowCount(0);
        double total = 0;
        for (LigneApprovisionnement l : lignes) {
            modele.addRow(new Object[]{l.getNomMedicament(), l.getQuantite(), l.getPrixAchat(), l.getSousTotal()});
            total += l.getSousTotal();
        }
        labelTotal.setText("Total : " + UIUtil.formatMontant(total));
    }

    private void enregistrer() {
        Fournisseur f = (Fournisseur) comboFournisseur.getSelectedItem();
        if (f == null) {
            UIUtil.erreur(this, "Sélectionnez un fournisseur.");
            return;
        }
        if (lignes.isEmpty()) {
            UIUtil.erreur(this, "Ajoutez au moins un médicament.");
            return;
        }
        Approvisionnement a = new Approvisionnement();
        a.setIdFournisseur(f.getId());
        Utilisateur u = Session.getUtilisateur();
        if (u != null) a.setIdUtilisateur(u.getId());
        for (LigneApprovisionnement l : lignes) a.ajouterLigne(l);
        try {
            dao.enregistrer(a);
            enregistre = true;
            UIUtil.info(this, "Approvisionnement n° " + a.getId() + " enregistré. Le stock a été mis à jour.");
            dispose();
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }
}
