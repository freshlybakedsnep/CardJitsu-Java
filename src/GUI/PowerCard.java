package GUI;

public interface PowerCard {
    String GetCardHint();
    void TriggerEffect(Player recipient, Phase phase);
}