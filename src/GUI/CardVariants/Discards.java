package GUI.CardVariants;

import GUI.Behaviors.Phase;
import GUI.Player;

import java.util.ArrayList;
import java.util.Collections;

import static GUI.Behaviors.AssetManager.GetImage;
import static GUI.Behaviors.AssetManager.GetKey;

public class Discards extends Targeting implements PowerCard{
    public enum range {ST, AOE}
    public range focus;

    public void SetFocus(range f){
        focus = f;
    }

    @Override
    public String GetCardHint() {
        return "Removes %s %s card%s from your opponent's hand.".formatted(
                focus == range.ST? "a random" : "all",
                this.target,
                focus == range.ST? "" : "s"
        );
    }

    @Override
    public void TriggerEffect(Player recipient, Phase phase) {
        if(phase == Phase.IDLE){
            recipient.pcHandAffected.setIcon(null);
            recipient.pcHandAffected.setToolTipText(null);
        }

        if(phase == Phase.DONE) {
            recipient.pcHandAffected.setIcon((GetImage(GetKey(this), 90, 90)));
            recipient.pcHandAffected.setToolTipText(GetCardHint());
            ArrayList<Integer> targets = GetApplicableTargets(recipient);

            Collections.shuffle(targets);
            for (int x : targets) {
                recipient.hand[x].card = null;
                recipient.hand[x].cardContainer.setVisible(false);
                if (focus == range.ST) break;
            }
        }
    }
}
