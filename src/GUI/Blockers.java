package GUI;

import java.util.ArrayList;

import static GUI.AssetManager.GetImage;
import static GUI.AssetManager.GetKey;

public class Blockers extends hasTarget implements PowerCard{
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
            recipient.inflicted.setIcon((GetImage(GetKey(this), 90, 90)));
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
