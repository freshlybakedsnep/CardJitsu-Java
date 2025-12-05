package GUI;
import javax.swing.*;

// this is basically just for launching the window
public class Launcher {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow main = new MainWindow();
            main.initialize();
        });
    }
}