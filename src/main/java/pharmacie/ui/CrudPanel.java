package pharmacie.ui;

import pharmacie.util.PharmacieException;
import pharmacie.util.Refreshable;
import pharmacie.util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panneau générique : tableau + recherche + boutons Ajouter / Modifier / Supprimer.
 * Les sous-classes fournissent l'accès aux données (DAO) et la conversion formulaire.
 */
public abstract class CrudPanel<T> extends JPanel implements Refreshable {
    private final String[] libellesFormulaire;
    private final DefaultTableModel modele;
    private final JTable table;
    private final JTextField champRecherche = new JTextField(22);
    private List<T> elements = new ArrayList<>();

    protected CrudPanel(String[] colonnes, String[] libellesFormulaire) {
        super(new BorderLayout(8, 8));
        this.libellesFormulaire = libellesFormulaire;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = UIUtil.modeleNonEditable(colonnes);
        table = UIUtil.creerTable(modele, i -> i < elements.size() && surligner(elements.get(i)));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        haut.add(new JLabel("Rechercher (nom ou ID) :"));
        haut.add(champRecherche);
        haut.add(UIUtil.bouton("Rechercher", e -> recharger()));
        haut.add(UIUtil.bouton("Afficher tout", e -> {
            champRecherche.setText("");
            recharger();
        }));
        champRecherche.addActionListener(e -> recharger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bas.add(UIUtil.bouton("Ajouter", e -> ouvrirFormulaire(null)));
        bas.add(UIUtil.bouton("Modifier", e -> modifierSelection()));
        bas.add(UIUtil.bouton("Supprimer", e -> supprimerSelection()));
        bas.add(UIUtil.bouton("Actualiser", e -> recharger()));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
    }

    // ------------------------------------------------ à implémenter
    protected abstract List<T> lister() throws PharmacieException;
    protected abstract List<T> rechercher(String terme) throws PharmacieException;
    protected abstract Object[] ligne(T element);
    protected abstract String[] valeursFormulaire(T element);
    /** Crée (existant == null) ou modifie l'élément à partir des valeurs du formulaire. */
    protected abstract void enregistrer(T existant, String[] valeurs) throws PharmacieException;
    protected abstract void supprimer(T element) throws PharmacieException;

    /** Vrai si la ligne doit être affichée en rouge (ex : stock faible). */
    protected boolean surligner(T element) {
        return false;
    }

    // ------------------------------------------------ comportement
    @Override
    public void refresh() {
        recharger();
    }

    private void recharger() {
        try {
            String terme = champRecherche.getText().trim();
            elements = terme.isEmpty() ? lister() : rechercher(terme);
            modele.setRowCount(0);
            for (T element : elements) modele.addRow(ligne(element));
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }

    private T selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            UIUtil.info(this, "Sélectionnez d'abord une ligne dans le tableau.");
            return null;
        }
        return elements.get(table.convertRowIndexToModel(ligne));
    }

    private void modifierSelection() {
        T element = selection();
        if (element != null) ouvrirFormulaire(element);
    }

    private void ouvrirFormulaire(T existant) {
        String titre = existant == null ? "Ajouter" : "Modifier";
        String[] valeurs = existant == null ? new String[libellesFormulaire.length] : valeursFormulaire(existant);
        while (true) {
            String[] saisie = UIUtil.formulaire(this, titre, libellesFormulaire, valeurs);
            if (saisie == null) return; // annulé
            try {
                enregistrer(existant, saisie);
                recharger();
                return;
            } catch (PharmacieException e) {
                UIUtil.erreur(this, e.getMessage());
                valeurs = saisie; // on réaffiche la saisie pour correction
            }
        }
    }

    private void supprimerSelection() {
        T element = selection();
        if (element == null) return;
        if (!UIUtil.confirmer(this, "Voulez-vous vraiment supprimer l'élément sélectionné ?")) return;
        try {
            supprimer(element);
            recharger();
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }
}
