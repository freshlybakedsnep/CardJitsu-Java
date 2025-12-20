package GUI.CardVariants;

import GUI.Behaviors.Phase;
import GUI.Player;

import static GUI.Behaviors.AssetManager.GetImage;
import static GUI.Behaviors.AssetManager.GetKey;

public class NumberChange extends Card implements PowerCard{
    String msg = "Lower numbers score higher next turn.";
    public int shift = 0;
    // shift = 0, invert to negative

    public void changeShift(int shift){
        this.shift = shift;
        if(shift == 0){
            msg = "Lower numbers score higher this turn.";
        }else{
            msg = (shift>0? "Increases own": "Decreases opponent's") + " card value by " + shift + " next turn.";
        }
    }

    @Override
    public String GetCardHint() {
        return msg;
    }

    @Override
    public void TriggerEffect(Player recipient, Phase phase) {
        if(shift == 0) {
            msg = "Lower numbers score higher this turn.";
        }else{
            msg = "The next card played by " + recipient.name + (shift>0? " increases": " decreases") + " by " + shift + ".";
        }

        if (phase == Phase.DUEL) {
            if (shift == 0) {
                recipient.playedCard.setNumber(-recipient.playedCard.getNumber());
                recipient.pcCardAffected.setToolTipText("Lower card value scores higher.");
            } else {
                recipient.playedCard.setNumber(recipient.playedCard.getNumber() + shift);
                recipient.pcCardAffected.setIcon((GetImage(GetKey(this), 65, 65)));
                recipient.pcCardAffected.setToolTipText("Card value" + (shift > 0 ? " increased" : " decreased") + " by " + shift + ".");
            }
        }
    }
}
