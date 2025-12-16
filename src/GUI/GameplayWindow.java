package GUI;

import javax.swing.*;
import java.awt.*;

import static GUI.AssetManager.*;

public class GameplayWindow {

    final EventHandler eventHandler;
    final private Player playerL, playerR;

    PlayerField left, right;
    JLayeredPane screens = new JLayeredPane();

    // Pause menu, how to play, etc.
    JPanel uiPane = new JPanel();
    JPanel cardsPane = new JPanel(new BorderLayout(0,0));
    JPanel scorePane = new JPanel(new BorderLayout(0,0));

    JButton buttonToTitle;
    CardPool deck = new CardPool();

    public GameplayWindow(){
        eventHandler = new EventHandler();

        screens.setBounds(0,0,1280,720);
        scorePane.setBounds(0,0,1270, 720);
        cardsPane.setBounds(0,0,1270, 720);
        uiPane.setBounds(0,0,1280, 720);

        screens.add(scorePane, Integer.valueOf(0));             // displays each player's score
            screens.add(cardsPane, Integer.valueOf(1));         // where most shit happens
                screens.add(uiPane, Integer.valueOf(2));        // some stuff that needs to be on top (like menu screens)

        left = new PlayerField(new FlowLayout(FlowLayout.LEFT));
        right = new PlayerField(new FlowLayout(FlowLayout.RIGHT));

        cardsPane.add(left.field, BorderLayout.WEST);
        cardsPane.add(right.field, BorderLayout.EAST);
        cardsPane.setOpaque(false);

        scorePane.add(left.scorer, BorderLayout.WEST);
        scorePane.add(right.scorer, BorderLayout.EAST);

        createUiItems();

        playerL = new Player("Player 1", left, deck, eventHandler);
        playerR = new Player("Player 2", right, deck, eventHandler);
    }

    private void createUiItems(){
        uiPane.setLayout(new BorderLayout());
        uiPane.setOpaque(false);

        JPanel upperPanel = new JPanel(new GridBagLayout());
            upperPanel.setSize(1280, 400);
            upperPanel.setOpaque(false);
            GridBagConstraints gbcc = new GridBagConstraints();
                gbcc.gridx = gbcc.gridy = 0; gbcc.anchor = GridBagConstraints.CENTER;
                gbcc.insets = new Insets(5, 5, 5, 5);
                gbcc.weightx = 1;

            buttonToTitle = new JButton("Back");
                buttonToTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
                buttonToTitle.setVisible(true);
                buttonToTitle.addActionListener(e -> {
                    if(eventHandler.getPhase() == Phase.BEGIN)
                        eventHandler.rotation.getFirst().initialize();
                });

            JLabel powerEffectSymbol = new JLabel();
                powerEffectSymbol.setMaximumSize(new Dimension(65, 156));
                powerEffectSymbol.setHorizontalAlignment(SwingConstants.CENTER);
                powerEffectSymbol.setAlignmentX(Component.CENTER_ALIGNMENT);

        upperPanel.add(buttonToTitle, gbcc);
        gbcc.gridy++;
        upperPanel.add(powerEffectSymbol, gbcc);

        JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setOpaque(false);
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(10, 5, 10, 5);

            JLabel message = new JLabel();
                message.setFont(getGameFont("Styled").deriveFont(Font.PLAIN, 64));
                message.setOpaque(false);
                message.setVisible(false);
                gbc.gridx = 0;
            centerPanel.add(message, gbc);

            JPanel winningCards = new JPanel();
                winningCards.setOpaque(false);
                winningCards.setLayout(new FlowLayout(FlowLayout.CENTER));
                JLabel[] scoreCard = new JLabel[3];
                    for(int i=0; i<3; i++){
                        scoreCard[i] = new JLabel();
                        scoreCard[i].setPreferredSize(new Dimension(75, 75));
                        scoreCard[i].setBorder(BorderFactory.createMatteBorder(5,5,5,5, Color.white));
                        scoreCard[i].setOpaque(true);
                        winningCards.add(scoreCard[i]);
                    }
                gbc.gridy = 1;
            centerPanel.add(winningCards, gbc);

        centerPanel.add(Box.createVerticalStrut(5));

            JButton buttonShowCards = new JButton("Reveal");
                styleButton(getGameFont("UI"), 24, buttonShowCards);
                resizeButton(new Dimension(150, 130), buttonShowCards);
                buttonShowCards.setVerticalAlignment(SwingConstants.TOP);
                buttonShowCards.setVerticalTextPosition(SwingConstants.BOTTOM);
                buttonShowCards.setIcon((getImage("deck", 120, 91)));
                buttonShowCards.setVisible(false);

            JButton buttonNextRound = new JButton("Continue");
                buttonNextRound.setVisible(false);

        centerPanel.add(buttonNextRound);
        centerPanel.add(buttonShowCards, gbc);

            JButton buttonPlayAgain = new JButton("Play Again");
                buttonPlayAgain.setVisible(false);
            gbc.gridy = 2;

        centerPanel.add(Box.createVerticalStrut(5));
        centerPanel.add(buttonPlayAgain, gbc);
        centerPanel.add(Box.createVerticalStrut(40));

        uiPane.add(centerPanel, BorderLayout.CENTER);
        uiPane.add(upperPanel, BorderLayout.NORTH);

        // Link the created components to the eventHandler
        eventHandler.setButtons(buttonShowCards, buttonNextRound, buttonPlayAgain);
        eventHandler.setLinks(powerEffectSymbol, message, scoreCard, winningCards);

        styleButton(getGameFont("UI"), 24, buttonNextRound, buttonPlayAgain, buttonToTitle);
        resizeButton(new Dimension(80, 40), buttonToTitle);
        resizeButton(new Dimension(120, 40), buttonNextRound, buttonPlayAgain);
    }

    public void startGame(){
        eventHandler.preGame(playerL, playerR);
    }
}

