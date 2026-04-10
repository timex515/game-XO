package src;

import javax.swing.SwingUtilities;

public class XOGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SplashScreen();
        });
    }
}
