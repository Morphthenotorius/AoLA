package AoLA.game.input;

/** Input abstraction for player movement, sprint, attack, and transformation controls. */
public interface PlayerInput {
    float getMoveX();
    float getMoveY();
    boolean isSprintHeld();
    boolean isAttackJustPressed();
    boolean isTransformJustPressed();
}
