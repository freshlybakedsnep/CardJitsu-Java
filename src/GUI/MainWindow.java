package GUI;

import javax.swing.*;
import java.awt.*;

import static GUI.AssetManager.*;

public class MainWindow {
    private final JFrame window;
    private final Settings settings;
    private final Tutorial instructions;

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
        instructions = new Tutorial();
    }

    public void initialize(){
        // window specifications
        {
            window.setResizable(false);
            window.setTitle("Console Java");
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            window.setSize(1280, 720);
            window.setLocationRelativeTo(null);
            window.add(mainPanel);
        }

        // buttons
        JButton buttonStart = new JButton("New Game");
            buttonStart.addActionListener(e -> {
                scenes.show(mainPanel, "game");
                window.revalidate();
                game.startGame();
            });

        JButton buttonContinue = new JButton("Continue");
            buttonContinue.addActionListener(e -> {
                scenes.show(mainPanel, "game");
                if (game.logic.current_phase != Phase.DUEL) game.logic.RotateTurn();
            });
            buttonContinue.setEnabled(false);

        JButton buttonTutorial = new JButton("Tutorial");
        buttonTutorial.addActionListener(e -> {
            instructions.update(0);
            tabs.show(tabHolder, "rules");
        });
        instructions.buttonExitTutorial.addActionListener(e -> tabs.show(tabHolder, "none"));

        JButton buttonSettings = new JButton("Settings");
            buttonSettings.addActionListener(e-> tabs.show(tabHolder, "settings"));

        styleButton(getGameFont("UI"), 24, buttonStart, buttonContinue, buttonTutorial, buttonSettings);
        resizeButton(new Dimension(120, 50), buttonStart, buttonContinue, buttonTutorial, buttonSettings);

        // return to main menu
        game.buttonToTitle.addActionListener(e -> {
            scenes.show(mainPanel, "main");
            buttonContinue.setEnabled(game.logic.current_phase != Phase.OVER);
        });

        // save settings
        settings.buttonSave.addActionListener(e -> {
            tabs.show(tabHolder, "none");
            buttonContinue.setEnabled(false);
        });

        // title menu contents
        {
            titleMenu.setSize(1280, 720);
            titleMenu.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(5, 5, 5, 5);

            JLabel logo = new JLabel((getImage("logo", 600, 290)));
            titleMenu.add(logo, gbc);
            gbc.gridy++;
            titleMenu.add(buttonStart, gbc);
            gbc.gridy++;
            titleMenu.add(buttonContinue, gbc);
            gbc.gridy++;
            titleMenu.add(buttonTutorial, gbc);
            gbc.gridy++;
            titleMenu.add(buttonSettings, gbc);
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
        tabHolder.add(wrap(settings.window), "settings");
        tabHolder.add(wrap(instructions.pane), "rules");
        tabHolder.setOpaque(false);

        titleScreen.add(titleMenu, Integer.valueOf(0));
        titleScreen.add(titleTabs, Integer.valueOf(1));

        mainPanel.add(titleScreen, "main");
        mainPanel.add(game.screens, "game");

        window.setVisible(true);
    }

    private JPanel wrap(JComponent c){
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

}
