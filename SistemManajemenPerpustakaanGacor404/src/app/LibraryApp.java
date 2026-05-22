package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.LoginView;

/**
 * Entry point aplikasi perpustakaan digital Gacor404.
 */
public class LibraryApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
        });
    }
}
