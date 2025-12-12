package GUI;
import static GUI.UIManager.getImage;
import static GUI.UIManager.getKey;

import javax.swing.*;
import java.util.*;

public class EventHandler{
    ArrayList<Player> rotation = new ArrayList<>();
    private Player p1, p2;
    JButton showCardButton, continueRoundButton, restartButton;
    JLabel power, message;
    JLabel[] scoreCard;
    JPanel winningCards;

    boolean onGoing = false;

    PowerCard powerCard;

    public void preGame(Player player1, Player player2){
        this.p1 = player1;
        this.p2 = player2;
        randomizeOrder();
    }

    public void setLinks(JLabel power, JLabel message, JLabel[] scoreCard, JPanel winningCards){
        this.winningCards = winningCards;
        this.scoreCard = scoreCard;
        this.power = power;
        this.message = message;

        winningCards.setVisible(false);
    }

    public void setButtons(JButton show, JButton cont, JButton restart){
        this.showCardButton = show;
        this.continueRoundButton = cont;
        this.restartButton = restart;

        show.addActionListener(e -> postGame());
        cont.addActionListener(e -> {
            preGame();
            cont.setVisible(false);
        });
        restart.addActionListener(e -> newGame());
    }

    private void randomizeOrder(){
        rotation.clear();
        rotation.add(p1);
        rotation.add(p2);
        Collections.shuffle(rotation);
    }

    private void enterPhase(Phase phase){
        power.setIcon(null);
        power.setToolTipText(null);
        if(powerCard != null){
            if(p1.isAffected) powerCard.triggerEffect(p1, phase);
            if(p2.isAffected) powerCard.triggerEffect(p2, phase);
            if(!(powerCard instanceof Discards || powerCard instanceof Blockers) && phase == Phase.BEGIN) {
                power.setIcon(new ImageIcon(getImage(getKey(powerCard), 90, 90)));
            }
            power.setToolTipText(powerCard.getCardHint());
        }
    }

    public void rotateTurn(){
        if(!rotation.isEmpty()){
            rotation.getFirst().turnStart();
        }else{
            showCardButton.setVisible(true);
        }
    }

    public void preGame(){
        p1.initialize();
        p2.initialize();
        if(!p1.isWinner && !p2.isWinner) {
            enterPhase(Phase.BEGIN);
            rotateTurn();
        }else{
            onGoing = false;
            message.setVisible(true);
            winningCards.setVisible(true);
            restartButton.setVisible(true);
            winningCards.repaint();
            message.setText((p1.isWinner? p1.name : p2.name ) + " Wins!");
        }
    }

    public void postGame(){
        enterPhase(Phase.COMBAT);
        showCardButton.setVisible(false);
        p1.cardPreview.flipCard(p1.canPlay);
        p2.cardPreview.flipCard(p2.canPlay);

        compareCards();
        continueRoundButton.setVisible(true);
    }

    private void compareCards(){
        p1.isAffected = p2.isAffected = false;
        Player winner = null, loser = null;

        if(!p1.canPlay || !p2.canPlay){
            winner = (p1.canPlay? p1 : p2);
            loser = (p1.canPlay? p2 : p1);
        }else{
            switch(compareType(p1.playedCard, p2.playedCard)){
                case 1 -> {
                    winner = p1; loser = p2;
                }
                case -1 -> {
                    winner = p2; loser = p1;
                }
            }
        }

        if (winner != null){
            winner.scorePoint();
            loser.cardPreview.disable();

            boolean r = (powerCard instanceof NumberChange n && n.shift == 0);

            if(!loser.canPlay){
                if(r) winner.powerEffect.setIcon(new ImageIcon (getImage(getKey(powerCard), 90, 90)));
                setPowerCard(winner, loser);
            }else{
                switch(compareNumber(p1.playedCard.getNumber(), p2.playedCard.getNumber())){
                    case 1 -> {
                        if(r) p1.powerEffect.setIcon(new ImageIcon (getImage(getKey(powerCard), 90, 90)));
                        setPowerCard(p1, p2);
                    }
                    case -1 -> {
                        if(r) p2.powerEffect.setIcon(new ImageIcon (getImage(getKey(powerCard), 90, 90)));
                        setPowerCard(p2, p1);
                    }
                    case 0 -> powerCard = null;
                }
            }
            rotation.add(winner);
            rotation.add(loser);

        }else{
            p1.cardPreview.background.setEnabled(false);
            p1.cardPreview.background.repaint();
            p2.cardPreview.background.setEnabled(false);
            p2.cardPreview.background.repaint();
            powerCard = null;
            randomizeOrder();
        }
        enterPhase(Phase.END);
    }

    private int compareType(Card p1, Card p2){
        return switch(Math.floorMod(p1.getType() - p2.getType(), 3)){
            case 1 -> -1;
            case 2 -> 1;
            default -> compareNumber(p1.getNumber(), p2.getNumber());
        };
    }

    private int compareNumber(int a, int b){
        return Integer.signum(a - b);
    }

    private void setPowerCard(Player partyA, Player partyB){
        if(!(partyA.playedCard instanceof PowerCard)) {
            powerCard = null;
            return;
        }
        powerCard = (PowerCard)partyA.playedCard;

        partyA.cardPreview.background.setEnabled(true);
        partyB.cardPreview.background.setEnabled(false);

        switch(powerCard){
            case hasTarget card -> {
                partyA.isAffected = (card instanceof Morphers);
                partyB.isAffected = true;
            }
            case NumberChange x -> {
                if(x.shift >= 0) partyA.isAffected = true;
                if(x.shift <= 0) partyB.isAffected = true;
            }
            default -> {}
        }
    }

    public void newGame(){
        onGoing = true;
        continueRoundButton.setVisible(false);
        showCardButton.setVisible(false);
        restartButton.setVisible(false);
        message.setVisible(false);
        winningCards.setVisible(false);

        for(int x=0; x<3; x++){
            scoreCard[x].setIcon(null);
            scoreCard[x].setBackground(null);
        }

        powerCard = null;

        p1.newPlayer(p1.name);
        p2.newPlayer(p2.name);
        randomizeOrder();
        preGame();
    }
}
