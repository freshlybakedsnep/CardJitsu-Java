package GUI.CardVariants;

import GUI.Behaviors.Phase;
import GUI.Player;

import static GUI.Behaviors.AssetManager.GetImage;
import static GUI.Behaviors.AssetManager.GetKey;

public class Morphers extends Targeting implements PowerCard{
    String msg;

    @Override public void GetTarget(String target) {
        this.target = switch(target){
            case "fire" -> "water";
            case "snow" -> "fire";
            case "water" -> "snow";
            default -> "";
        };
        msg = "Turns all %s cards into %s cards for one turn.".formatted(GetTarget(), Card.types[getType()]);
    }

    @Override
    public String GetCardHint() {
        return msg;
    }

    @Override
    public void TriggerEffect(Player recipient, Phase phase) {
        msg = "All %s cards turn into %s cards this turn.".formatted(this.target, Card.types[getType()]);
        if(phase == Phase.DUEL) {
            String type = Card.types[recipient.playedCard.getType()];
            if (type.equals(target)) {
                recipient.playedCard.setType(this.getType());
                recipient.pcCardAffected.setIcon((GetImage(GetKey(this), 90, 90)));
            }
        }
    }
}
