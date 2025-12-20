package GUI.Behaviors;

public enum Phase {
    IDLE,   // idle phase, 'walang nangyayari~'
    PICK,   // a player is currently picking
    DUEL,   // players have finished picking and power card effects are applied
    DONE,   // post-match results
    OVER    // the round is over, only here briefly if the game is not yet finished.
}
