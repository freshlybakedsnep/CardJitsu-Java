package GUI.CardVariants;

import GUI.Behaviors.Phase;
import GUI.Player;

public interface PowerCard {
    String GetCardHint();
    void TriggerEffect(Player recipient, Phase phase);
}