package GUI;

import javax.swing.*;
import java.awt.*;
import static GUI.Assets.getImage;

public class MainWindow {
    private final JFrame window;
    private final JPanel settings;

    // holds all our scenes
    CardLayout scenes = new CardLayout();
    JPanel mainPanel = new JPanel(scenes);

    JPanel menuWrapper = new JPanel(new GridBagLayout());

    JLayeredPane menuScreens = new JLayeredPane();
    JPanel titleScreen = new JPanel();

    GameplayWindow game = new GameplayWindow();

    public MainWindow(){
        menuWrapper.setPreferredSize(new Dimension(1280, 720));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        menuWrapper.add(menuScreens, gbc);

        window = new JFrame();
        settings = (new Settings(game.deck)).pane;
    }

    public void initialize(){
        window.setResizable(false);
        window.setTitle("CardJitsu Java");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setSize(1280, 720);
        window.setLocationRelativeTo(null);
        window.add(mainPanel);

        menuScreens.setSize(1280, 720);

        JButton newGame = new JButton("New Game");
        newGame.addActionListener(e -> {
            scenes.show(mainPanel, "game");
            window.revalidate();
            game.startGame();
        });
        lameButton(newGame);

        JButton continueGame = new JButton("Continue Game");
        lameButton(continueGame);
        continueGame.setEnabled(false);

        JButton rules = new JButton("How to play");
        lameButton(rules);

        JButton settingsBtn = new JButton("Settings");
        settingsBtn.addActionListener(e->{
            settings.setVisible(true);
        });
        lameButton(settingsBtn);

        titleScreen.setLayout(new BoxLayout(titleScreen, BoxLayout.Y_AXIS));
        titleScreen.setSize(1280, 720);

        JLabel logo = new JLabel(new ImageIcon(getImage("logo", 600, 290)));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleScreen.add(Box.createVerticalStrut(50));
        titleScreen.add(logo);
        titleScreen.add(Box.createVerticalStrut(15));
        titleScreen.add(newGame);
        titleScreen.add(Box.createVerticalStrut(15));
        titleScreen.add(continueGame);
        titleScreen.add(Box.createVerticalStrut(15));
        titleScreen.add(rules);
        titleScreen.add(Box.createVerticalStrut(15));
        titleScreen.add(settingsBtn);

        menuScreens.add(titleScreen, Integer.valueOf(0));
        menuScreens.add(settings, Integer.valueOf(1));

        mainPanel.add(menuScreens, "main");
        mainPanel.add(game.screens, "game");

        window.setVisible(true);
    }

    private void lameButton(AbstractButton btn){
        btn.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));
        btn.setFocusable(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 50));
        btn.setPreferredSize(new Dimension(160, 50));
    }
}
