package pharmacie.ui;

import pharmacie.dao.ClientDAO;
import pharmacie.model.Client;
import pharmacie.util.PharmacieException;
import pharmacie.util.UIUtil;

import java.util.List;

public class ClientPanel extends CrudPanel<Client> {
    private final ClientDAO dao = new ClientDAO();

    public ClientPanel() {
        super(new String[]{"ID", "Nom", "Prénom", "Téléphone", "Email", "Adresse"},
              new String[]{"Nom", "Prénom", "Téléphone", "Email", "Adresse"});
    }

    @Override
    protected List<Client> lister() throws PharmacieException {
        return dao.lister();
    }

    @Override
    protected List<Client> rechercher(String terme) throws PharmacieException {
        return dao.rechercher(terme);
    }

    @Override
    protected Object[] ligne(Client c) {
        return new Object[]{c.getId(), c.getNom(), c.getPrenom(), c.getTelephone(), c.getEmail(), c.getAdresse()};
    }

    @Override
    protected String[] valeursFormulaire(Client c) {
        return new String[]{c.getNom(), c.getPrenom(), c.getTelephone(), c.getEmail(), c.getAdresse()};
    }

    @Override
    protected void enregistrer(Client existant, String[] v) throws PharmacieException {
        String nom = UIUtil.requis(v[0], "Le nom");
        String email = UIUtil.emailOptionnel(v[3]);
        Client c = existant != null ? existant : new Client();
        c.setNom(nom);
        c.setPrenom(v[1]);
        c.setTelephone(v[2]);
        c.setEmail(email);
        c.setAdresse(v[4]);
        if (existant == null) dao.ajouter(c); else dao.modifier(c);
    }

    @Override
    protected void supprimer(Client c) throws PharmacieException {
        dao.supprimer(c.getId());
    }
}
