package GUI;

public interface PowerCard {
    String getCardHint();
    void triggerEffect(Player recipient, Phase phase);
}

