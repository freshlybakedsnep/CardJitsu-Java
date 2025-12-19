package GUI;

import java.util.ArrayList;
import java.util.Collections;

import static GUI.AssetManager.GetImage;
import static GUI.AssetManager.GetKey;

public class Discards extends hasTarget implements PowerCard{
    public enum range {ST, AOE}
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
            recipient.inflicted.setIcon((GetImage(GetKey(this), 90, 90)));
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
