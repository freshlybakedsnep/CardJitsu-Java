package GUI;

import static GUI.AssetManager.GetImage;
import static GUI.AssetManager.GetKey;

public class Morphers extends hasTarget implements PowerCard{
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
                recipient.powerEffect.setIcon((GetImage(GetKey(this), 90, 90)));
            }
        }
    }
}
