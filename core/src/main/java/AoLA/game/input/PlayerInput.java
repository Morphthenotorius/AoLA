package AoLA.game.input;

/** Input abstraction for player movement, sprint, attack, and transformation controls. */
public interface PlayerInput {
    /** Returns the requested value.
     * @return horizontal movement input, from -1 to 1
     */
    float getMoveX();
    /** Returns the requested value.
     * @return vertical movement input, from -1 to 1
     */
    float getMoveY();
    /** Returns the requested value.
     * @return whether sprint is held
     */
    boolean isSprintHeld();
    /** Returns the requested value.
     * @return whether attack was just pressed
     */
    boolean isAttackJustPressed();
    /** Returns the requested value.
     * @return whether transformation was just pressed
     */
    boolean isTransformJustPressed();
}
