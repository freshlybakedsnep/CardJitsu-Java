package GUI;

import javax.swing.*;
import java.awt.*;

public class MainWindow {
    private final JFrame window;

    // holds all our scenes
    CardLayout scenes = new CardLayout();
    JPanel mainPanel = new JPanel(scenes);

    JPanel titleScreen = new JPanel();

    GameplayWindow game = new GameplayWindow();
    JButton play = new JButton("Play");

    public MainWindow(){
        window = new JFrame();
    }

    public void initialize(){
        window.setResizable(false);
        window.setTitle("CardJitsu Java");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setSize(1280, 720);
        window.setLocationRelativeTo(null);
        window.add(mainPanel);

        titleScreen.setBackground(Color.pink);
        titleScreen.add(play);

        mainPanel.add(titleScreen, "main");
        mainPanel.add(game.screens, "game");

        play.addActionListener(e -> {
            scenes.show(mainPanel, "game");
            window.revalidate();
            game.startGame();
        });

        window.setVisible(true);
    }
}
