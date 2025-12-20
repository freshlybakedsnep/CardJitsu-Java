package GUI.CardVariants;

import GUI.Behaviors.Phase;
import GUI.Player;

import java.util.ArrayList;

import static GUI.Behaviors.AssetManager.GetImage;
import static GUI.Behaviors.AssetManager.GetKey;

public class Blockers extends Targeting implements PowerCard{
    String msg;

    @Override
    public String GetCardHint() {
        return msg;
    }

    @Override public void GetTarget(String target) {
        this.target = switch(target){
            case "fire" -> "snow";
            case "snow" -> "water";
            case "water" -> "fire";
            default -> "";
        };
        msg = "Blocks your opponent from playing %s cards next turn.".formatted(GetTarget());
    }

    @Override
    public void TriggerEffect(Player recipient, Phase phase) {
        msg = "Cannot play %s cards this turn.".formatted(this.target);
        if(phase == Phase.DONE) {
            recipient.pcHandAffected.setIcon((GetImage(GetKey(this), 90, 90)));
            recipient.pcHandAffected.setToolTipText(GetCardHint());
        }
        if(phase == Phase.IDLE){
            ArrayList<Integer> targets = GetApplicableTargets(recipient);
            for(int x : targets){
                recipient.hand[x].isBlocked = true;
                recipient.hand[x].Disable();
                recipient.hand[x].button.setToolTipText("You cannot play this card!");
                recipient.blockedCards++;
            }
            if(recipient.blockedCards == 5){
                recipient.playedCard = null;
            }
        }
    }
}
