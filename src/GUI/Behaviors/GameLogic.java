package GUI.Behaviors;

import java.util.*;
import javax.swing.*;
import GUI.CardVariants.*;
import GUI.Player;

import static GUI.Behaviors.AssetManager.*;

public class GameLogic {

    // how it works:

    // 1. prepares the round
        // apply any applicable power card effect (blockers)
    // 2. determine player rotation (winner goes first, otherwise random)
        // enters IDLE until a players decides to start their turn
    // 3. empties rotation after each player PICKs
        // if a player exits/returns to title screen, simply hides their deck to prevent unintended cheating
    // 4. after both players PICKs, enters IDLE state until both players agree to show cards
    // 5. previous round's power card effects are applied to the played cards (MORPHERS or NumberChange)
    // 6. results determine winner and next round's active power card
    // 7. apply any applicable power card (discards)
    // rinse and repeat


    // default phase, tracks the current phase of the concurrent game
    public Phase current_phase = Phase.OVER;

    // fields to store the players
    private Player p1, p2;

    // determines turn order
    public final ArrayList<Player> playerRotation = new ArrayList<>();

    // keeps track of any active power card effects
    private PowerCard activatedPC;

    // stores the UI components
    private JButton buttonShow, buttonFinish, buttonRestart;
    private JLabel endGameMessage, activePCIndicator;
    private JPanel endGameWinCards;
    public JLabel[] endGameScoreCard;

    // is run each time the phase changes and to apply any active power card effects (if any)
    private void phaseChange(Phase phase){
        // updates tracker
        current_phase = phase;

        // resets each time phase changes
        activePCIndicator.setIcon(null);
        activePCIndicator.setToolTipText(null);

        // ensures that it ends checking early if no power card effect is applied
        if(activatedPC == null) return;

        // triggers the effect to the corresponding affected player
        if(p1.isAffected) activatedPC.TriggerEffect(p1, phase);
        if(p2.isAffected) activatedPC.TriggerEffect(p2, phase);

        // just changes the indicator shown in the UI
        if(!(activatedPC instanceof Discards || activatedPC instanceof Blockers)){
            if (current_phase != Phase.DUEL && current_phase != Phase.DONE) {
                activePCIndicator.setIcon(GetImage(GetKey(activatedPC), 90, 90));
                activePCIndicator.setToolTipText(activatedPC.GetCardHint());
            }
        }
    }

    // just links any button components prior to the match and gives it functionality
    public void LinkButts(JButton show, JButton finish, JButton load){
        // show - shows the cards played during that round
        this.buttonShow = show;
        show.addActionListener(e -> {
            show.setVisible(false);
            finish.setVisible(true);
            p1.cardPreview.FlipCard(p1.canPlay);
            p2.cardPreview.FlipCard(p2.canPlay);
            phaseChange(Phase.DUEL);
            Duel();
            phaseChange(Phase.DONE);
        });

        // finish - ends the round and proceeds to the next one (if applicable)
        this.buttonFinish = finish;
        finish.addActionListener(e -> {
            finish.setVisible(false);
            Prepare();
        });

        // restart/load - creates a new game
        this.buttonRestart = load;
        load.addActionListener(e -> NewGame());
    }

    // just sores the UI labels from outside scope
    public void LinkLabs(JLabel power, JLabel msg, JLabel[] sc, JPanel wc){
        endGameMessage = msg;
        activePCIndicator = power;
        endGameWinCards = wc;
        endGameScoreCard = sc;
        wc.setVisible(false);
    }

    // assigns the player variables for the game
    public void PreGame(Player p1, Player p2){
        this.p1 = p1;
        this.p2 = p2;
        NewGame();
    }

    // prepares the round after each instance
    public void Prepare(){
        // the previous round is finished
        phaseChange(Phase.OVER);

        // initializes each player for gameplay
        p1.Initialize();
        p2.Initialize();

        // checker to find if any player has already won, otherwise null
        Player winner = !(p1.isWinner || p2.isWinner)? null : p1.isWinner? p1 : p2;

        // if null, enter IDLE phase and rotate turns
        if (winner == null){
            phaseChange(Phase.IDLE);
            RotateTurn();
        }

        // otherwise, proceed to display end game UI
        else {
            playerRotation.clear();
            endGameMessage.setText(winner.name + " Wins!");
            endGameMessage.setVisible(true);
            endGameWinCards.setVisible(true);
            endGameWinCards.repaint();
            buttonRestart.setVisible(true);
        }
    }

    // turn order
    public void RotateTurn(){
        // if it isn't empty, gets the first element, then change phase to PICK
        if(!playerRotation.isEmpty()){
            phaseChange(Phase.PICK);
            playerRotation.getFirst().StartTurn();
        }
        // otherwise enters IDLE phase
        else{
            phaseChange(Phase.IDLE);
            buttonShow.setVisible(true);
        }
    }

    // this is where cards are compared
    public void Duel(){
        // refreshes states of both players (they are no longer being affected by the (any) active power card)
        p1.isAffected = false; p2.isAffected = false;

        // tracker to determine scoring + power card
        Player winner = null, loser = null;

        // checks if both players can play
        if(p1.canPlay && p2.canPlay){
            // compares card types
            switch(compareType(p1.playedCard, p2.playedCard)){
                case 1 -> {
                    winner = p1; loser = p2;
                }
                case -1 -> {
                    winner = p2; loser = p1;
                }

                // trackers remain null if neither player wins (draw)
            }
        }

        // if any player can play, automatically assigns which is which
        else {
            winner = p1.canPlay? p1 : p2;
            loser = p1.canPlay? p2 : p1;
        }

        // checks if there is a winner
        if (winner == null){
            matchDraw();
        }

        else{
            // winner gets the score
            winner.ScorePoint();
            loser.cardPreview.Disable();

            // update player rotation
            playerRotation.add(winner);
            playerRotation.add(loser);

            // checks if the active power card effect is a Reversal
            boolean r = (activatedPC instanceof NumberChange n && n.shift == 0);

            // defaulted sorter to reduce code repetition
            Player[] party = new Player[] {winner, loser};

            // determines which power card to apply
            // if loser can play (not blocked from playing any of their cards)
            if(loser.canPlay){
                int x = compareNumber(p1.playedCard.getNumber(), p2.playedCard.getNumber());
                if (x != 0) {
                    // updates sorter if values mismatch
                    party = x > 0
                            ? new Player[] {p1, p2}
                            : new Player[] {p2, p1};
                }

                // otherwise, neither power card (if any) is chosen
                else{
                    // reflects that in the UI, then halts the method early to prevent unintentional updates
                    winner.cardPreview.powerEffect.setEnabled(false);
                    return;
                }
            }

            // update UI to reflect applicable effects
            if(r) party[0].pcCardAffected.setIcon(GetImage(GetKey(activatedPC), 90, 90));

            // update the active power card effect
            updateActivatedPC(party[0], party[1]);
        }
    }

    private int compareType(Card p1, Card p2){
        // compares their types
        // 1 - fire, 2 - snow, 3 - water
        // uses difference + modulo to determine RPS dynamic
        // fire (1) - snow (2) = -1
            // -1 mod 3 = 2
        // fire (1) - water (3) = -2
            // -2 mod 3 = 1
        return switch(Math.floorMod(p1.getType() - p2.getType(), 3)){

            // switch case simplifies it to either positive (p1 wins) or negative (p2 wins)
            case 1 -> -1;
            case 2 -> 1;

            // if same types (0 mod 0), compares numbers instead
            default -> compareNumber(p1.getNumber(), p2.getNumber());
        };
    }

    // simply returns the sign of their difference == player 1 wins (1), player 2 wins (-1), draw (0)
    private int compareNumber(int a, int b){
        return Integer.signum(a-b);
    }

    private void updateActivatedPC(Player partyA, Player partyB){
        // gets the power card effect of the winner (partyA) if any
        activatedPC = partyA.playedCard instanceof PowerCard p?  p : null;

        // reflect it on the GUI
        partyA.cardPreview.powerEffect.setEnabled(true);
        partyB.cardPreview.powerEffect.setEnabled(false);

        // halts early if winner didn't use a power card
        if(activatedPC == null) return;

        // simply updates both parties isAffected values
        switch(activatedPC){
            // hasTarget always affects the opposing party
            case Targeting card -> {
                // winner is only affected if their power card was a morpher
                partyA.isAffected = (card instanceof Morphers);
                partyB.isAffected = true;
            }

            // shift determines which party is affected, both parties are always affected with Reversal
            case NumberChange x -> {
                if(x.shift >= 0) partyA.isAffected = true;
                if(x.shift <= 0) partyB.isAffected = true;
            }
            default -> {}
        }
    }

    private void matchDraw(){
        // resets the activated power card effect
        activatedPC = null;

        // reflect in UI
        p1.cardPreview.background.setIcon(p1.cardPreview.background.getDisabledIcon());
        p2.cardPreview.background.setIcon(p2.cardPreview.background.getDisabledIcon());

        // randomly determines next round's turn order
        randomizeOrder();
    }

    private void randomizeOrder(){
        // clears the rotation to prevent unintentional behaviors
        playerRotation.clear();

        // adds both players then shuffles
        playerRotation.add(p1);
        playerRotation.add(p2);
        Collections.shuffle(playerRotation);
    }

    public void NewGame(){
        // basically just hides unneeded GUI elements from display
        buttonShow.setVisible(false);
        buttonFinish.setVisible(false);
        buttonRestart.setVisible(false);
        endGameWinCards.setVisible(false);
        endGameMessage.setVisible(false);

        // reset active power card effect
        activatedPC = null;

        // prompts players to reset
        p1.ResetPlayer();
        p2.ResetPlayer();

        // randomize then prepare the round
        randomizeOrder();
        Prepare();
    }
}
