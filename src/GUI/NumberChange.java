package GUI;

import static GUI.AssetManager.GetImage;
import static GUI.AssetManager.GetKey;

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
    public String getCardHint() {
        return msg;
    }

    @Override
    public void triggerEffect(Player recipient, Phase phase) {
        if(shift == 0) {
            msg = "Lower numbers score higher this turn.";
        }else{
            msg = "The next card played by " + recipient.name + (shift>0? " increases": " decreases") + " by " + shift + ".";
        }

        if (phase == Phase.DUEL) {
            if (shift == 0) {
                recipient.playedCard.setNumber(-recipient.playedCard.getNumber());
                recipient.powerEffect.setToolTipText("Lower card value scores higher.");
            } else {
                recipient.playedCard.setNumber(recipient.playedCard.getNumber() + shift);
                recipient.powerEffect.setIcon((GetImage(GetKey(this), 65, 65)));
                recipient.powerEffect.setToolTipText("Card value" + (shift > 0 ? " increased" : " decreased") + " by " + shift + ".");
            }
        }
    }
}
