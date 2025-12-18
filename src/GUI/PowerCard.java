package GUI;

import java.util.*;

import static GUI.AssetManager.getImage;
import static GUI.AssetManager.getKey;

public interface PowerCard {
    String getCardHint();
    void triggerEffect(Player recipient, Phase phase);
}

class Blockers extends hasTarget implements PowerCard{
    String msg;

    @Override
    public String getCardHint() {
        return msg;
    }

    @Override public void setTarget(String target) {
        this.target = switch(target){
            case "fire" -> "snow";
            case "snow" -> "water";
            case "water" -> "fire";
            default -> "";
        };
        msg = "Blocks your opponent from playing %s cards next turn.".formatted(getTarget());
    }

    @Override
    public void triggerEffect(Player recipient, Phase phase) {
        msg = "Cannot play %s cards this turn.".formatted(this.target);
        if(phase == Phase.DONE) {
            recipient.inflicted.setIcon((getImage(getKey(this), 90, 90)));
            recipient.inflicted.setToolTipText(getCardHint());
        }
        if(phase == Phase.PREP){
            ArrayList<Integer> targets = getApplicableTargets(recipient);
            for(int x : targets){
                recipient.hand[x].isBlocked = true;
                recipient.hand[x].disable();
                recipient.hand[x].button.setToolTipText("You cannot play this card!");
                recipient.blockedCards++;
            }
            if(recipient.blockedCards == 5){
                recipient.playedCard = null;
            }
        }
    }
}

class Morphers extends hasTarget implements PowerCard{
    String msg;

    @Override public void setTarget(String target) {
        this.target = switch(target){
            case "fire" -> "water";
            case "snow" -> "fire";
            case "water" -> "snow";
            default -> "";
        };
        msg = "Turns all %s cards into %s cards for one turn.".formatted(getTarget(), Card.types[getType()]);
    }

    @Override
    public String getCardHint() {
        return msg;
    }

    @Override
    public void triggerEffect(Player recipient, Phase phase) {
        msg = "All %s cards turn into %s cards this turn.".formatted(this.target, Card.types[getType()]);
        if(phase == Phase.DUEL) {
            String type = Card.types[recipient.playedCard.getType()];
            if (type.equals(target)) {
                recipient.playedCard.setType(this.getType());
                recipient.powerEffect.setIcon((getImage(getKey(this), 90, 90)));
            }
        }
    }
}

class Discards extends hasTarget implements PowerCard{
    enum range {ST, AOE}
    range focus;

    public void setFocus(range f){
        focus = f;
    }

    @Override
    public String getCardHint() {
        return "Removes %s %s card%s from your opponent's hand.".formatted(
                focus == range.ST? "a random" : "all",
                this.target,
                focus == range.ST? "" : "s"
        );
    }

    @Override
    public void triggerEffect(Player recipient, Phase phase) {
        if(phase == Phase.PREP){
            recipient.inflicted.setIcon(null);
            recipient.inflicted.setToolTipText(null);
        }

        if(phase == Phase.DONE) {
            recipient.inflicted.setIcon((getImage(getKey(this), 90, 90)));
            recipient.inflicted.setToolTipText(getCardHint());
            ArrayList<Integer> targets = getApplicableTargets(recipient);

            Collections.shuffle(targets);
            for (int x : targets) {
                recipient.hand[x].card = null;
                recipient.hand[x].cardContainer.setVisible(false);
                if (focus == range.ST) break;
            }
        }
    }
}