package GUI;

import GUI.Behaviors.Phase;

import javax.swing.*;
import java.awt.*;

import static GUI.Behaviors.AssetManager.*;

public class MainWindow {
    // the only frame that holds all our GUI elements
    private final JFrame window;

    // title screen panes (floating windows)
    private final Settings settings;
    private final Tutorial tutorial;

    // Card layout to hold all our scenes (Main Menu/Title Screen and Game Screen)
    private final CardLayout scenes = new CardLayout();
    // mainPanel just holds our card layout
    private final JPanel mainPanel = new JPanel(scenes);

    // creating sections >> indents for hierarchy
    // JLayeredPane to structure the z-axis of windows with the titleMenu at the back and opened tabs (titleTabs) at the front
    private final JLayeredPane titleScreen = new JLayeredPane();
        private final JPanel titleMenu = new JPanel();
        private final JPanel titleTabs = new JPanel();
        private final CardLayout tabs = new CardLayout();
            private final JPanel tabHolder = new JPanel(tabs);

    // the screen where the game runs
    private final GameplayWindow game = new GameplayWindow();

    // assigning the screens
    public MainWindow(){
        window = new JFrame();
        settings = new Settings(game.deck);
        tutorial = new Tutorial();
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

    // button elements
        // New Game - starts a new game by switching cards in cardlayout
        // also calls StartGame() which just reassigns the player elements
        JButton buttonStart = new JButton("New Game");
            buttonStart.addActionListener(e -> {
                scenes.show(mainPanel, "game");
                game.StartGame();
                window.revalidate();
            });

        // Continue - resumes any ongoing game by switching cards in cardlayout
        // is defaulted to not be enabled (as there isn't any concurring game running at the start)
        // if-logic to ensure that the current player can resume their turn (whoever is the first at the rotation)
        JButton buttonContinue = new JButton("Continue");
            buttonContinue.addActionListener(e -> {
                scenes.show(mainPanel, "game");
                if (game.logic.current_phase == Phase.PICK) game.logic.RotateTurn();
            });
            buttonContinue.setEnabled(false);

        // Tutorial - prompt titleTabs to display the Tutorial Pane
        // x is just our counter for tutorial pages, 0 to reset it (start from the first page)
        JButton buttonTutorial = new JButton("Tutorial");
        buttonTutorial.addActionListener(e -> {
            tutorial.Traverse(0);
            tabs.show(tabHolder, "rules");
        });

        // this just 'closes' the Tutorial Pane
        tutorial.buttonExitTutorial.addActionListener(e -> tabs.show(tabHolder, "none"));

        // Settings - similar mechanism to Tutorial
        JButton buttonSettings = new JButton("Settings");
            buttonSettings.addActionListener(e-> tabs.show(tabHolder, "settings"));

        // AssetManager Static methods to customize our buttons
        styleButton(getGameFont("UI"), 24, buttonStart, buttonContinue, buttonTutorial, buttonSettings);
        resizeButton(new Dimension(120, 50), buttonStart, buttonContinue, buttonTutorial, buttonSettings);

        // Back - seen only in GameScreen, just switches cardlayout to show our main menu
        // using dot notation to access the UI element
        // also decides whether the Continue button is enabled based on the concurrent game's phase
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
        // creating gbc to layout our elements and reusing for all grid bag layouts
        GridBagConstraints gbc = new GridBagConstraints();
        {
            titleMenu.setSize(1280, 720);
            titleMenu.setLayout(new GridBagLayout());
            gbc.gridx = gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(5, 5, 5, 5);

            JLabel logo = new JLabel((GetImage("logo", 600, 290)));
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
        gbc.gridx = gbc.gridy = 0;  gbc.anchor = GridBagConstraints.CENTER;
        titleTabs.add(tabHolder, gbc);
        titleTabs.setOpaque(false);

        // a transparent card to display nothing (basically just to show our titleMenu)
        // is the default card that is shown for our titleTabs
        JPanel blank = new JPanel();
        blank.setOpaque(false);

        // adding relevant tabs
        tabHolder.add(blank, "none");
        // using wrap() to encase the pane into a centered layout
        tabHolder.add(wrap(settings.window), "settings");
        tabHolder.add(wrap(tutorial.pane), "rules");
        tabHolder.setOpaque(false);

        // adding relevant layers of our titleMenu
        titleScreen.add(titleMenu, Integer.valueOf(0));
        titleScreen.add(titleTabs, Integer.valueOf(1));

        // adding relevant screens
        mainPanel.add(titleScreen, "main");
        mainPanel.add(game.screens, "game");

        // the magic happens.
        window.setVisible(true);
    }

    private JPanel wrap(JComponent c){
        // grid bag layout defaults any of its content to center
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

}
