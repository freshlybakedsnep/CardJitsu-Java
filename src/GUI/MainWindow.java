package GUI;

import javax.swing.*;
import java.awt.*;
import static GUI.Assets.getImage;

public class MainWindow {
    private final JFrame window;
    private final Settings settings;
    private final Instructions instructions;

    // holds all our scenes
    CardLayout scenes = new CardLayout();
    JPanel mainPanel = new JPanel(scenes);

    JLayeredPane titleScreen = new JLayeredPane();
        JPanel titleMenu = new JPanel();
        JPanel titleTabs = new JPanel();
        CardLayout tabs = new CardLayout();
            JPanel tabHolder = new JPanel(tabs);


    GameplayWindow game = new GameplayWindow();

    public MainWindow(){
        window = new JFrame();
        settings = new Settings(game.deck);
        instructions = new Instructions();
    }

    public void initialize(){
        // window specifications
        {
            window.setResizable(false);
            window.setTitle("CardJitsu Java");
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            window.setSize(1280, 720);
            window.setLocationRelativeTo(null);
            window.add(mainPanel);
        }

        // buttons
        JButton newGame = new JButton("New Game");
            newGame.addActionListener(e -> {
                scenes.show(mainPanel, "game");
                window.revalidate();
                game.startGame();
            });
            lameButton(newGame);

        JButton continueGame = new JButton("Continue Game");
            continueGame.addActionListener(e -> scenes.show(mainPanel, "game"));
            lameButton(continueGame);
            continueGame.setEnabled(false);

        // return to main menu
        game.quit.addActionListener(e -> {
            scenes.show(mainPanel, "main");
            continueGame.setEnabled(game.eventHandler.onGoing);
        });

        JButton rules = new JButton("How to play");
        lameButton(rules);
        rules.addActionListener(e -> {
            instructions.update(0);
            tabs.show(tabHolder, "rules");
        });
        instructions.close.addActionListener(e -> tabs.show(tabHolder, "none"));

        JButton settingsBtn = new JButton("Settings");
        settingsBtn.addActionListener(e-> tabs.show(tabHolder, "settings"));
        lameButton(settingsBtn);
        // save settings
        settings.saveBtn.addActionListener(e -> {
            tabs.show(tabHolder, "none");
            continueGame.setEnabled(false);
        });
        // title menu contents
        {
            titleMenu.setSize(1280, 720);
            titleMenu.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(5, 5, 5, 5);

            JLabel logo = new JLabel(new ImageIcon(getImage("logo", 600, 290)));
            titleMenu.add(logo, gbc);
            gbc.gridy++;
            titleMenu.add(newGame, gbc);
            gbc.gridy++;
            titleMenu.add(continueGame, gbc);
            gbc.gridy++;
            titleMenu.add(rules, gbc);
            gbc.gridy++;
            titleMenu.add(settingsBtn, gbc);
        }

        titleTabs.setSize(1280, 720);
        titleTabs.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = gbc.gridy = 0;  gbc.anchor = GridBagConstraints.CENTER;
        titleTabs.add(tabHolder, gbc);
        titleTabs.setOpaque(false);

        JPanel blank = new JPanel();
        blank.setOpaque(false);

        tabHolder.add(blank, "none");
        tabHolder.add(settings.pane, "settings");
        tabHolder.add(instructions.pane, "rules");
        tabHolder.setOpaque(false);

        titleScreen.add(titleMenu, Integer.valueOf(0));
        titleScreen.add(titleTabs, Integer.valueOf(1));

        mainPanel.add(titleScreen, "main");
        mainPanel.add(game.screens, "game");


        window.setVisible(true);
    }

    private void lameButton(AbstractButton btn){
        btn.setFont(Assets.basic.deriveFont(Font.PLAIN, 24));
        btn.setFocusable(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 50));
        btn.setPreferredSize(new Dimension(160, 50));
    }
}
