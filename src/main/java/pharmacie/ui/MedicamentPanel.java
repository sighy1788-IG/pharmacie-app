package pharmacie.ui;

import pharmacie.dao.MedicamentDAO;
import pharmacie.model.Medicament;
import pharmacie.util.PharmacieException;
import pharmacie.util.UIUtil;

import java.util.List;

public class MedicamentPanel extends CrudPanel<Medicament> {
    private final MedicamentDAO dao = new MedicamentDAO();

    public MedicamentPanel() {
        super(new String[]{"ID", "Nom", "Description", "Prix (DH)", "Quantité", "Seuil min."},
              new String[]{"Nom", "Description", "Prix unitaire (DH)", "Quantité en stock", "Seuil minimal"});
    }

    @Override
    protected List<Medicament> lister() throws PharmacieException {
        return dao.lister();
    }

    @Override
    protected List<Medicament> rechercher(String terme) throws PharmacieException {
        return dao.rechercher(terme);
    }

    @Override
    protected Object[] ligne(Medicament m) {
        return new Object[]{m.getId(), m.getNom(), m.getDescription(), m.getPrix(), m.getQuantite(), m.getSeuilMin()};
    }

    @Override
    protected String[] valeursFormulaire(Medicament m) {
        return new String[]{m.getNom(), m.getDescription(), String.valueOf(m.getPrix()),
                String.valueOf(m.getQuantite()), String.valueOf(m.getSeuilMin())};
    }

    @Override
    protected void enregistrer(Medicament existant, String[] v) throws PharmacieException {
        String nom = UIUtil.requis(v[0], "Le nom");
        double prix = UIUtil.decimal(v[2], "Le prix");
        int quantite = UIUtil.entier(v[3], "La quantité");
        int seuil = UIUtil.entier(v[4], "Le seuil minimal");
        if (prix < 0) throw new PharmacieException("Le prix ne peut pas être négatif.");
        if (quantite < 0) throw new PharmacieException("La quantité ne peut pas être négative.");
        if (seuil < 0) throw new PharmacieException("Le seuil minimal ne peut pas être négatif.");

        Medicament m = existant != null ? existant : new Medicament();
        m.setNom(nom);
        m.setDescription(v[1]);
        m.setPrix(prix);
        m.setQuantite(quantite);
        m.setSeuilMin(seuil);
        if (existant == null) dao.ajouter(m); else dao.modifier(m);
    }

    @Override
    protected void supprimer(Medicament m) throws PharmacieException {
        dao.supprimer(m.getId());
    }

    @Override
    protected boolean surligner(Medicament m) {
        return m.isStockFaible();
    }
}
