package pharmacie.ui;

import pharmacie.dao.UtilisateurDAO;
import pharmacie.model.Utilisateur;
import pharmacie.util.PharmacieException;
import pharmacie.util.Session;
import pharmacie.util.UIUtil;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final UtilisateurDAO dao = new UtilisateurDAO();
    private final JTextField champLogin = new JTextField(18);
    private final JPasswordField champMotDePasse = new JPasswordField(18);
    private final JLabel labelErreur = new JLabel(" ");

    public LoginFrame() {
        super("Pharmacie - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titre = new JLabel("Gestion de Pharmacie", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        labelErreur.setForeground(new Color(180, 0, 0));
        labelErreur.setHorizontalAlignment(SwingConstants.CENTER);

        JButton boutonConnexion = UIUtil.bouton("Se connecter", e -> seConnecter());

        JPanel formulaire = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        formulaire.add(titre, g);
        g.gridwidth = 1; g.gridy = 1;
        formulaire.add(new JLabel("Login :"), g);
        g.gridx = 1;
        formulaire.add(champLogin, g);
        g.gridx = 0; g.gridy = 2;
        formulaire.add(new JLabel("Mot de passe :"), g);
        g.gridx = 1;
        formulaire.add(champMotDePasse, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        formulaire.add(labelErreur, g);
        g.gridy = 4;
        formulaire.add(boutonConnexion, g);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        contenu.add(formulaire, BorderLayout.CENTER);
        setContentPane(contenu);
        getRootPane().setDefaultButton(boutonConnexion); // touche Entrée

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void seConnecter() {
        String login = champLogin.getText().trim();
        String motDePasse = new String(champMotDePasse.getPassword());
        if (login.isEmpty() || motDePasse.isEmpty()) {
            labelErreur.setText("Saisissez votre login et votre mot de passe.");
            return;
        }
        try {
            Utilisateur utilisateur = dao.authentifier(login, motDePasse);
            if (utilisateur == null) {
                labelErreur.setText("Login ou mot de passe incorrect.");
                champMotDePasse.setText("");
                return;
            }
            Session.ouvrir(utilisateur);
            new MainFrame(utilisateur).setVisible(true);
            dispose();
        } catch (PharmacieException e) {
            UIUtil.erreur(this, e.getMessage());
        }
    }
}
