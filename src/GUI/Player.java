package GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.*;

import static GUI.AssetManager.getImage;
import static GUI.AssetManager.hex;

public class Player{
    static class ScoreTracker {
        private final Set<String> uniqueColors = new LinkedHashSet<>();
        Map<String, ArrayList<JLabel>> byColor = new HashMap<>();

        public void add(ScoreCard item) {
            uniqueColors.add(item.col);
            byColor.computeIfAbsent(item.col, k -> new ArrayList<>()).add(item.sc);
        }
    }
    static class ScoreCard{
        JLabel sc = new JLabel();
        String col;

        public ScoreCard(Card card){
            col = card.getColor();
            sc.setPreferredSize(new Dimension(75,75));
            sc.setBackground(hex(card.getColor()));
            sc.setOpaque(true);
            sc.setIcon((getImage(Card.types[card.getType()], 65, 65)));
            sc.setBorder(BorderFactory.createMatteBorder(5,5,5,5, Color.white));
        }
    }

    private final ScoreTracker[] scores = new ScoreTracker[3];
    private final EventHandler eventHandler;
    private final PlayerField field;
    private final CardPool deck;
    private final ButtonGroup selection = new ButtonGroup();
    private int index;

    String name;
    boolean isAffected, isWinner, canPlay;
    InteractiveCard cardPreview = new InteractiveCard(2.5);
    InteractiveCard[] hand = new InteractiveCard[5];
    Card playedCard;
    int blockedCards;

    JLabel powerEffect, inflicted;
    final JButton lockCardButton,
            startButton;

    public Player(String name, PlayerField field, CardPool deck, EventHandler eventHandler){
        this.eventHandler = eventHandler;
        this.field = field;
        this.deck = deck;
        setName(name);

        scores[0] = new ScoreTracker();
        scores[1] = new ScoreTracker();
        scores[2] = new ScoreTracker();

        lockCardButton = this.field.lock;
            lockCardButton.setVisible(false);
            lockCardButton.addActionListener(e -> lockInCard());

        startButton = this.field.start;
            startButton.setVisible(false);
            startButton.addActionListener(e -> {
                showHand(true);
                startButton.setVisible(false);

                lockCardButton.setVisible(blockedCards == 5);
                canPlay = (blockedCards != 5);
            });

        powerEffect = this.field.pcIndicator;
        inflicted = this.field.inflicted;       // for blocker symbol

        for(int x=0; x<hand.length; x++){
            hand[x] = field.playerCards[x];
            selection.add(hand[x].button);

            int i = x;
            hand[x].button.addItemListener(e -> selectCard(e, i));
        }

        cardPreview = field.previewCard;
        cardPreview.button.addActionListener(e -> returnCard());
    }

    public void setName(String name){
        this.field.name.setText(name);
        this.name = name;
    }

    public void drawHand(){
        blockedCards = 0;
        for(InteractiveCard card : hand){
            if(card.card == null){
                Card c = deck.draw();
                card.setCard(c);
            }
            card.cardContainer.setVisible(true);
            card.enable();

            card.isBlocked = false;
        }
    }

    private void showHand(boolean visible){
        for(InteractiveCard card: hand){
            card.flipCard(visible);
        }
    }

    private void selectCard(ItemEvent e, int index){
        InteractiveCard card = hand[index];
        this.index = index;

        if(e.getStateChange() == ItemEvent.SELECTED){
            if(playedCard != null){
                returnCard();
            }
            playedCard = card.getCard();
            card.cardContainer.setVisible(false);

            cardPreview.setCard(playedCard);
            cardPreview.cardContainer.setVisible(true);
            cardPreview.flipCard(true);

            lockCardButton.setVisible(true);
            cardPreview.button.setEnabled(true);
        }
    }

    private void returnCard(){
        if(playedCard == null) return;

        for(InteractiveCard card : hand){
            if(card.getCard() == playedCard){
                card.cardContainer.setVisible(true);
                card.button.setSelected(false);
                break;
            }
        }

        cardPreview.cardContainer.setVisible(false);
        selection.clearSelection();
        lockCardButton.setVisible(false);
        playedCard = null;
    }

    private void lockInCard(){
        showHand(false);
        lockCardButton.setVisible(false);
        cardPreview.cardContainer.setVisible(true);
        cardPreview.flipCard(false);
        cardPreview.button.setEnabled(false);
        if(canPlay){
            hand[index].card = null;
            selection.clearSelection();
        }else{
            Random ran = new Random();
            hand[ran.nextInt(0,5)].cardContainer.setVisible(false);
        }

        eventHandler.rotation.remove(this);
        eventHandler.rotateTurn();

        inflicted.setIcon(null);
    }

    public void initialize(){
        drawHand();
        showHand(false);
        startButton.setVisible(false);
        powerEffect.setIcon(null);
        cardPreview.cardContainer.setVisible(false);
        cardPreview.enable();
        lockCardButton.setVisible(false);
        canPlay = false;
        checkWin();
    }

    public void turnStart(){
        startButton.setVisible(true);
    }

    public void scorePoint(){
        int type = playedCard.getType();
        ScoreCard point = new ScoreCard(playedCard);
        scores[type].add(point);
        field.scoreStack[type].add(point);
    }

    private void checkWin(){
        JLabel[] src = new JLabel[3];
        boolean elementalWin = true;
        for (ScoreTracker score : scores) {
            Set<String > uni = score.uniqueColors;
            if (uni.size() >= 3) {
                isWinner = true;
                int x = 0;
                for (String col : uni) {
                    src[x++] = score.byColor.get(col).getFirst();
                }
                break;
            }
            if (uni.isEmpty() && elementalWin) {
                elementalWin = false;
            }
        }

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
        if(isWinner){
            for(int i=0; i<3; i++){
                src[i].setVisible(false);
                eventHandler.scoreCard[i].setIcon(src[i].getIcon());
                eventHandler.scoreCard[i].setBackground(src[i].getBackground());
            }
        }
    }

    public void newPlayer(String pname){
        for(int x=0; x<3; x++){
            scores[x].uniqueColors.clear();
            scores[x].byColor.clear();
            field.scoreStack[x].container.removeAll();
            field.scoreStack[x].depth = 0;
            field.scoreStack[x].container.revalidate();
            field.scoreStack[x].container.repaint();
        }
        for(InteractiveCard card: hand){
            card.card = null;
        }
        field.inflicted.setIcon(null);
        isWinner = false;
        setName(pname);
    }

}
