package GUI;

import java.util.*;
import javax.swing.*;
import static GUI.AssetManager.*;

public class GameLogic {
    Phase current_phase = Phase.OVER;

    private Player p1, p2;
    final ArrayList<Player> playerRotation = new ArrayList<>();

    private PowerCard activatedPC;

    private JButton buttonShow, buttonFinish, buttonRestart;
    private JLabel endGameMessage, activePCIndicator;
    private JPanel endGameWinCards;
    JLabel[] endGameScoreCard;

    private void phaseChange(Phase phase){
        current_phase = phase;
        activePCIndicator.setIcon(null);
        activePCIndicator.setToolTipText(null);

        if(activatedPC == null) return;
        if(p1.isAffected) activatedPC.triggerEffect(p1, phase);
        if(p2.isAffected) activatedPC.triggerEffect(p2, phase);

        if(!(activatedPC instanceof Discards || activatedPC instanceof Blockers)){
            if (current_phase != Phase.DUEL && current_phase != Phase.DONE) {
                activePCIndicator.setIcon(GetImage(GetKey(activatedPC), 90, 90));
                activePCIndicator.setToolTipText(activatedPC.getCardHint());
            }
        }

    }

    public void LinkButts(JButton show, JButton finish, JButton load){
        this.buttonShow = show;
        show.addActionListener(e -> {
            show.setVisible(false);
            finish.setVisible(true);
            p1.cardPreview.flipCard(p1.canPlay);
            p2.cardPreview.flipCard(p2.canPlay);
            phaseChange(Phase.DUEL);
            Duel();
            phaseChange(Phase.DONE);
        });

        this.buttonFinish = finish;
        finish.addActionListener(e -> {
            finish.setVisible(false);
            Prepare();
        });

        this.buttonRestart = load;
        load.addActionListener(e -> NewGame());
    }

    public void LinkLabs(JLabel power, JLabel msg, JLabel[] sc, JPanel wc){
        endGameMessage = msg;
        activePCIndicator = power;
        endGameWinCards = wc;
        endGameScoreCard = sc;
        wc.setVisible(false);
    }

    public void PreGame(Player p1, Player p2){
        this.p1 = p1;
        this.p2 = p2;
        NewGame();
    }

    public void Prepare(){
        phaseChange(Phase.OVER);
        p1.initialize();
        p2.initialize();
        Player winner = !(p1.isWinner || p2.isWinner)? null : p1.isWinner? p1 : p2;
        if (winner == null){
            phaseChange(Phase.PREP);
            RotateTurn();
        } else {
            playerRotation.clear();
            endGameMessage.setText(winner.name + " Wins!");
            endGameMessage.setVisible(true);
            endGameWinCards.setVisible(true);
            endGameWinCards.repaint();
            buttonRestart.setVisible(true);
        }
    }

    public void RotateTurn(){
        if(!playerRotation.isEmpty()){
            phaseChange(Phase.PICK);
            playerRotation.getFirst().turnStart();
        }else{
            phaseChange(Phase.PREP);
            buttonShow.setVisible(true);
        }
    }

    public void Duel(){
        p1.isAffected = false; p2.isAffected = false;
        Player winner = null, loser = null;
        if(p1.canPlay && p2.canPlay){
            switch(compareType(p1.playedCard, p2.playedCard)){
                case 1 -> {
                    winner = p1; loser = p2;
                }
                case -1 -> {
                    winner = p2; loser = p1;
                }
            }
        } else {
            winner = p1.canPlay? p1 : p2;
            loser = p1.canPlay? p2 : p1;
        }

        if (winner == null){
            matchDraw();
        }else{
            winner.scorePoint();
            loser.cardPreview.disable();

            playerRotation.add(winner);
            playerRotation.add(loser);

            boolean r = (activatedPC instanceof NumberChange n && n.shift == 0);
            Player[] party = new Player[] {winner, loser};
            if(loser.canPlay){
                int x = compareNumber(p1.playedCard.getNumber(), p2.playedCard.getNumber());
                if (x != 0) {
                    party = x > 0
                            ? new Player[] {p1, p2}
                            : new Player[] {p2, p1};
                }else{
                    winner.cardPreview.powerEffect.setEnabled(false);
                    return;
                }
            }
            if(r) party[0].powerEffect.setIcon(GetImage(GetKey(activatedPC), 90, 90));
            updateActivatedPC(party[0], party[1]);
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
        return Integer.signum(a-b);
    }

    private void updateActivatedPC(Player partyA, Player partyB){
        activatedPC = partyA.playedCard instanceof PowerCard p?  p : null;
        partyA.cardPreview.powerEffect.setEnabled(true);
        partyB.cardPreview.powerEffect.setEnabled(false);

        if(activatedPC == null) return;
        switch(activatedPC){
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

    private void matchDraw(){
        activatedPC = null;
        p1.cardPreview.background.setIcon(p1.cardPreview.background.getDisabledIcon());
        p2.cardPreview.background.setIcon(p2.cardPreview.background.getDisabledIcon());
        randomizeOrder();
    }

    private void randomizeOrder(){
        playerRotation.clear();
        playerRotation.add(p1);
        playerRotation.add(p2);
        Collections.shuffle(playerRotation);
    }

    public void NewGame(){
        buttonShow.setVisible(false);
        buttonFinish.setVisible(false);
        buttonRestart.setVisible(false);

        endGameWinCards.setVisible(false);
        endGameMessage.setVisible(false);

        activatedPC = null;

        p1.newPlayer();
        p2.newPlayer();

        randomizeOrder();
        Prepare();
    }
}
