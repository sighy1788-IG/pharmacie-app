package pharmacie.ui;

import pharmacie.dao.FournisseurDAO;
import pharmacie.model.Fournisseur;
import pharmacie.util.PharmacieException;
import pharmacie.util.UIUtil;

import java.util.List;

public class FournisseurPanel extends CrudPanel<Fournisseur> {
    private final FournisseurDAO dao = new FournisseurDAO();

    public FournisseurPanel() {
        super(new String[]{"ID", "Nom", "Téléphone", "Email", "Adresse"},
              new String[]{"Nom", "Téléphone", "Email", "Adresse"});
    }

    @Override
    protected List<Fournisseur> lister() throws PharmacieException {
        return dao.lister();
    }

    @Override
    protected List<Fournisseur> rechercher(String terme) throws PharmacieException {
        return dao.rechercher(terme);
    }

    @Override
    protected Object[] ligne(Fournisseur f) {
        return new Object[]{f.getId(), f.getNom(), f.getTelephone(), f.getEmail(), f.getAdresse()};
    }

    @Override
    protected String[] valeursFormulaire(Fournisseur f) {
        return new String[]{f.getNom(), f.getTelephone(), f.getEmail(), f.getAdresse()};
    }

    @Override
    protected void enregistrer(Fournisseur existant, String[] v) throws PharmacieException {
        String nom = UIUtil.requis(v[0], "Le nom");
        String email = UIUtil.emailOptionnel(v[2]);
        Fournisseur f = existant != null ? existant : new Fournisseur();
        f.setNom(nom);
        f.setTelephone(v[1]);
        f.setEmail(email);
        f.setAdresse(v[3]);
        if (existant == null) dao.ajouter(f); else dao.modifier(f);
    }

    @Override
    protected void supprimer(Fournisseur f) throws PharmacieException {
        dao.supprimer(f.getId());
    }
}
