package pharmacie.ui;

import pharmacie.model.Utilisateur;
import pharmacie.util.Icons;
import pharmacie.util.Refreshable;
import pharmacie.util.Session;
import pharmacie.util.UIUtil;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.Map;

/** Fenêtre principale : bandeau, barre d'onglets à icônes et zone de contenu. */
public class MainFrame extends JFrame {
    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);
    private final JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    private final ButtonGroup groupe = new ButtonGroup();
    private final Map<String, Component> ecrans = new HashMap<>();
    private final Map<String, Widgets.TabButton> boutons = new HashMap<>();

    public MainFrame(Utilisateur utilisateur) {
        super("Gestion de Pharmacie");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);

        String texte = "Connecté : " + utilisateur.getNom() + " (" + utilisateur.getRole() + ")";
        Widgets.Header entete = new Widgets.Header(texte, e -> deconnecter());

        barre.setBackground(new Color(0xE4F2EF));
        barre.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xCFE3DF)));
        contenu.setBackground(Widgets.BG);

        ajouter("Tableau de bord", Icons.Type.HOME, new DashboardPanel());
        ajouter("Médicaments", Icons.Type.PILL, new MedicamentPanel());
        ajouter("Fournisseurs", Icons.Type.TRUCK, new FournisseurPanel());
        ajouter("Clients", Icons.Type.PEOPLE, new ClientPanel());
        ajouter("Ventes", Icons.Type.CART, new VentePanel());
        ajouter("Stocks", Icons.Type.BOX, new StockPanel());

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(entete, BorderLayout.NORTH);
        haut.add(barre, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(contenu, BorderLayout.CENTER);

        afficher("Tableau de bord");
    }

    private void ajouter(String nom, Icons.Type icone, Component ecran) {
        Widgets.TabButton b = new Widgets.TabButton(nom, icone);
        b.addActionListener(e -> afficher(nom));
        groupe.add(b);
        barre.add(b);
        contenu.add(ecran, nom);
        ecrans.put(nom, ecran);
        boutons.put(nom, b);
    }

    /** Affiche l'écran demandé après avoir rechargé ses données. */
    private void afficher(String nom) {
        boutons.get(nom).setSelected(true);
        Component c = ecrans.get(nom);
        if (c instanceof Refreshable) {
            ((Refreshable) c).refresh();
        }
        cartes.show(contenu, nom);
    }

    private void deconnecter() {
        if (UIUtil.confirmer(this, "Voulez-vous vous déconnecter ?")) {
            Session.fermer();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
