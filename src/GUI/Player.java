package GUI;

import GUI.Behaviors.CardPool;
import GUI.Behaviors.GameLogic;
import GUI.CardVariants.Card;
import GUI.CardVariants.InteractiveCard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.*;

import static GUI.Behaviors.AssetManager.GetImage;
import static GUI.Behaviors.AssetManager.HexMe;

public class Player{
    // static classes to keep track of the player's score
    private static class ScoreTracker {
        // uses a hash-set to prevent duplicates, also determines if the player has won
        private final Set<String> uniqueColors = new LinkedHashSet<>();

        // map with arraylist of JLabels as value for repeated color additions
        Map<String, ArrayList<JLabel>> byColor = new HashMap<>();

        public void add(ScoreCard item) {
            // basically just gets the color of the card that won the round and adds it to the tracker
            uniqueColors.add(item.col);
            byColor.computeIfAbsent(item.col, k -> new ArrayList<>()).add(item.sc);
        }
    }
    public static class ScoreCard{
        // the UI component of scoring
        JLabel sc = new JLabel();
        String col;

        public ScoreCard(Card card){
            col = card.getColor();

            // simply create a UI element with winning card's type and color
            sc.setPreferredSize(new Dimension(75,75));
            sc.setBackground(HexMe(card.getColor()));
            sc.setOpaque(true);
            sc.setIcon((GetImage(Card.types[card.getType()], 65, 65)));
            sc.setBorder(BorderFactory.createMatteBorder(5,5,5,5, Color.white));
        }
    }

    // one for each element/type
    private final ScoreTracker[] scores = new ScoreTracker[3];

    // stores/tracks components created outside the classes scope
    private final GameLogic logic;
    private final PlayerField field;
    private final CardPool deck;
    public InteractiveCard cardPreview;

    // creates UI elements for the players cards, button group to replicate the selection mechanism (only one can be selected type)
    public InteractiveCard[] hand = new InteractiveCard[5];
    private final ButtonGroup selection = new ButtonGroup();

    // simply tracks the index of the card used from hand
    private int pickedCardIndex;

    public String name;

    // boolean trackers for gameplay
    public boolean isAffected, // to determine if the player is being affected by an active power card effect
            isWinner,
            canPlay;    // always true unless player cannot play any cards due to Blockers
    public int blockedCards;   // tracker for cards blocked

    public Card playedCard;

    // GUI elements to determine which was affected by the active power card
    public JLabel pcCardAffected,  //
            pcHandAffected;

    final JButton lockCardButton,
            startTurnButton;

    // initializes, stores, and tracks the relevant components
    public Player(String name, PlayerField field, CardPool deck, GameLogic logic){
        this.logic = logic;
        this.field = field;
        this.deck = deck;
        this.field.name.setText(name);
        this.name = name;

        cardPreview = field.cardPreview;
        cardPreview.button.addActionListener(e -> returnCard());

        scores[0] = new ScoreTracker();
        scores[1] = new ScoreTracker();
        scores[2] = new ScoreTracker();

        lockCardButton = this.field.lock;
            lockCardButton.setVisible(false);
            lockCardButton.addActionListener(e -> lockInCard());

        startTurnButton = this.field.start;
            startTurnButton.setVisible(false);
            startTurnButton.addActionListener(e -> {
                showHand(true);
                startTurnButton.setVisible(false);

                lockCardButton.setVisible(blockedCards == 5);
                canPlay = (blockedCards != 5);
            });

        pcCardAffected = this.field.cardAffected;   // NumberChange, Morphers
        pcHandAffected = this.field.handAffected;   // Blockers, Discards

        // creates the card objects for player's hand and links it to the button group
        for(int x=0; x<hand.length; x++){
            hand[x] = field.playerCards[x];
            selection.add(hand[x].button);

            // uses lambda to fix how they are called when selected/clicked
            int i = x;
            hand[x].button.addItemListener(e -> selectCard(e, i));
        }
    }

    public void DrawHand(){
        // reset tracker
        blockedCards = 0;

        // iterate through the player's hand (5)
        for(InteractiveCard card : hand){

            // if any card is null, draw from the card pool (deck) then store it as that value
            if(card.GetCard() == null){
                Card c = deck.Draw();
                card.SetCard(c);
            }

            // enables the card for display
            card.cardContainer.setVisible(true);
            card.Enable();
            card.isBlocked = false;
        }
    }

    // simply iterates through the player's hand and flips the card's face depending on the boolean
    private void showHand(boolean visible){
        for(InteractiveCard card: hand){
            card.FlipCard(visible);
        }
    }

    // called when clicking a card from hand
    private void selectCard(ItemEvent e, int index){
        // gets which card it is based on index, then update the tracker that we picked this specific index
        InteractiveCard card = hand[index];
        this.pickedCardIndex = index;

        // note: a toggle button is used for the SELECTED state
        if(e.getStateChange() == ItemEvent.SELECTED){
            if(playedCard != null){
                returnCard();
            }

            // update playedCard to this card
            playedCard = card.GetCard();

            // hide it so that we can't select it
            card.cardContainer.setVisible(false);

            // tells cardPreview that this is the card we played
            cardPreview.SetCard(playedCard);
            cardPreview.cardContainer.setVisible(true);
            cardPreview.FlipCard(true);
            cardPreview.button.setEnabled(true);

            // shows the button to end turn / lock card
            lockCardButton.setVisible(true);
        }
    }

    // called when clicking preview card
    private void returnCard(){
        // halts method early if played card is empty
        if(playedCard == null) return;

        // using loops to compare value references
        for(InteractiveCard card : hand){
            if(card.GetCard() == playedCard){
                card.cardContainer.setVisible(true);
                card.button.setSelected(false);
                break;
            }
        }

        // hides card preview and button
        cardPreview.cardContainer.setVisible(false);
        lockCardButton.setVisible(false);

        // clears selection
        selection.clearSelection();
        playedCard = null;
    }

    private void lockInCard(){
        // hides player's hand and card preview (flips it over) and button
        showHand(false);
        cardPreview.cardContainer.setVisible(true);
        cardPreview.button.setEnabled(false);
        cardPreview.FlipCard(false);
        lockCardButton.setVisible(false);

        // reset the value of the card at selected index
        if(canPlay){
            hand[pickedCardIndex].card = null;
            selection.clearSelection();
        }

        // if all cards are blocked, randomly pick one card to hide from view
        // (to replicate that the player has played a card), since opponent doesnt know that we can play a card
        else{
            Random ran = new Random();
            hand[ran.nextInt(0,5)].cardContainer.setVisible(false);
        }

        // removes the player from rotation, then proceeds to next player's turn (or next phase)
        logic.playerRotation.remove(this);
        logic.RotateTurn();

        // removes the indicator of previous card effect (if any)
        pcHandAffected.setIcon(null);
    }

    public void Initialize(){
        // to fill any blank/null cards and ensure that it is interactable
        DrawHand();

        // "defaults" state of UI elements
        showHand(false);
        pcCardAffected.setIcon(null);
        lockCardButton.setVisible(false);
        startTurnButton.setVisible(false);
        cardPreview.cardContainer.setVisible(false);
        cardPreview.Enable();

        // checks if the player has won
        checkWin();
    }

    // just makes the button visible lmao
    public void StartTurn(){
        startTurnButton.setVisible(true);
    }

    // simply gets the played card's type, create a scorecard, then add it to the tracker
    public void ScorePoint(){
        int type = playedCard.getType();
        ScoreCard point = new ScoreCard(playedCard);
        scores[type].add(point);

        // adds the scorecard created to the UI tracker
        field.scoreStack[type].add(point);
    }

    private void checkWin(){
        // to store the scorecard that made the player win
        JLabel[] src = new JLabel[3];

        // boolean for second check
        boolean elementalWin = true;

        // first check, type win (three diff colors in one type)
        for (ScoreTracker score : scores) {
            Set<String > uni = score.uniqueColors;

            // checks if there are three different colors
            if (uni.size() >= 3) {
                isWinner = true;
                int x = 0;
                for (String col : uni) {
                    // gets the first instance of the color
                    src[x++] = score.byColor.get(col).getFirst();
                }
                elementalWin = false;   // no longer need to do second check
                break;
            }

            if (uni.isEmpty() && elementalWin) {
                elementalWin = false;
            }
        }

        // second check, elemental win (one of each type, in diff colors)
        // bruteforce checking through all possible combinations
        if(elementalWin){
            BruteForce:
            for(String colA : scores[0].uniqueColors){
                for(String colB : scores[1].uniqueColors){
                    for(String colC : scores[2].uniqueColors){
                        if(!colA.equals(colB) && !colA.equals(colC) && !colC.equals(colB)){
                            isWinner = true;
                            src[0] = scores[0].byColor.get(colA).getFirst();
                            src[1] = scores[1].byColor.get(colB).getFirst();
                            src[2] = scores[2].byColor.get(colC).getFirst();
                            break BruteForce;
                        }
                    }}}
        }

        // required check
        if(isWinner){
            // update end game message
            for(int i=0; i<3; i++){
                src[i].setVisible(false);
                logic.endGameScoreCard[i].setIcon(src[i].getIcon());
                logic.endGameScoreCard[i].setBackground(src[i].getBackground());
            }
        }
    }

    // clears all related fields for gameplay
    public void ResetPlayer(){
        for(int x=0; x<3; x++){
            // reset the local tracker
            scores[x].uniqueColors.clear();
            scores[x].byColor.clear();

            // reset the UI equivalent
            field.scoreStack[x].container.removeAll();
            field.scoreStack[x].container.revalidate();
            field.scoreStack[x].container.repaint();
            field.scoreStack[x].depth = 0;
        }

        // reset the cards in hand
        for(InteractiveCard card: hand){
            card.card = null;
        }

        // reset any icons
        field.handAffected.setIcon(null);
        isWinner = false;

        playedCard = null;
    }
}
