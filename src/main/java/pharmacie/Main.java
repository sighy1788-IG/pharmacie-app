package pharmacie;

import pharmacie.ui.LoginFrame;
import pharmacie.util.UIUtil;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIUtil.initLookAndFeel();
            new LoginFrame().setVisible(true);
        });
    }
}
