package GUI;
import static GUI.AssetManager.getImage;
import static GUI.AssetManager.getKey;

import javax.swing.*;
import java.util.*;

public class EventHandler{

    private Phase phase = Phase.BEGIN;

    JButton showCardButton, continueRoundButton, restartButton;
    JLabel power, message;
    JLabel[] scoreCard;
    JPanel winningCards;

    private final List<Player> players = new ArrayList<>();
    private Player p1, p2;
    ArrayList<Player> rotation = new ArrayList<>();

    Boolean onGoing = false;
    PowerCard powerCard;


    public Phase getPhase(){
        return this.phase;
    }

    private void enterPhase(Phase phase){
        this.phase = phase;
        power.setIcon(null);
        power.setToolTipText(null);

        if (powerCard == null) return;

        for(Player player : players){
            if(player.isAffected) powerCard.triggerEffect(player, phase);
        }

        if(!(powerCard instanceof Discards || powerCard instanceof Blockers) && phase == Phase.BEGIN) {
            power.setIcon((getImage(getKey(powerCard), 90, 90)));
        }
        power.setToolTipText(powerCard.getCardHint());
    }

    public void preGame(Player player1, Player player2){
        this.p1 = player1;
        this.p2 = player2;
        players.clear();
        players.add(this.p1);
        players.add(this.p2);
        newGame();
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

        show.addActionListener(e -> postPick());
        cont.addActionListener(e -> {
            prePick();
            cont.setVisible(false);
        });
        restart.addActionListener(e -> newGame());
    }

    private void randomizeOrder(){
        rotation.clear();
        rotation.addAll(players);
        Collections.shuffle(rotation);
    }

    public void rotateTurn(){
        if(!rotation.isEmpty()){
            rotation.getFirst().turnStart();
        }else{
            showCardButton.setVisible(true);
        }
    }

    public void prePick(){
        for(Player player : players){
            player.initialize();
            if(player.isWinner){
                message.setText(player.name + " Wins!");
                message.setVisible(true);
                winningCards.setVisible(true);
                restartButton.setVisible(true);
                winningCards.repaint();
                rotation.remove(player);
                break;
            }
        }
        if(rotation.size() > 1){
            enterPhase(Phase.BEGIN);
            rotateTurn();
        }else{
            rotation.clear();
            onGoing = false;
        }
    }

    public void postPick(){
        enterPhase(Phase.COMBAT);
        showCardButton.setVisible(false);
        continueRoundButton.setVisible(true);
        for(Player player : players){
            player.cardPreview.flipCard(player.canPlay);
        }
        compareCards();
    }

    private void compareCards(){
        Player winner = null, loser = null;
        for(Player player : players) player.isAffected = false;

        if(!p1.canPlay || !p2.canPlay){
            winner = (p1.canPlay? p1 : p2);
            loser =  (p1.canPlay? p2 : p1);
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
                if(r) winner.powerEffect.setIcon((getImage(getKey(powerCard), 90, 90)));
                setPowerCard(winner, loser);
            }else{
                switch(compareNumber(p1.playedCard.getNumber(), p2.playedCard.getNumber())){
                    case 1 -> {
                        if(r) p1.powerEffect.setIcon((getImage(getKey(powerCard), 90, 90)));
                        setPowerCard(p1, p2);
                    }
                    case -1 -> {
                        if(r) p2.powerEffect.setIcon((getImage(getKey(powerCard), 90, 90)));
                        setPowerCard(p2, p1);
                    }
                    case 0 -> matchDraw();

                }
            }
            rotation.add(winner);
            rotation.add(loser);

        }else{
            matchDraw();
        }
        enterPhase(Phase.END);
    }

    private void matchDraw(){
        powerCard = null;
        for(Player p: players){
            p.cardPreview.background.setIcon(p.cardPreview.background.getDisabledIcon());
        }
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
        partyA.cardPreview.background.setDisabledIcon(partyA.cardPreview.background.getIcon());
        partyB.cardPreview.background.setIcon(partyB.cardPreview.background.getDisabledIcon());

        powerCard = (partyA.playedCard instanceof PowerCard) ? (PowerCard) partyA.playedCard : null;

        if (powerCard == null) return;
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
        continueRoundButton.setVisible(false);
        showCardButton.setVisible(false);
        restartButton.setVisible(false);
        winningCards.setVisible(false);
        message.setVisible(false);

        for(int x=0; x<3; x++){
            scoreCard[x].setIcon(null);
            scoreCard[x].setBackground(null);
        }
        powerCard = null;
        onGoing = true;
        rotation.clear();

        p1.newPlayer(p1.name);
        p2.newPlayer(p2.name);
        randomizeOrder();
        prePick();
    }
}
