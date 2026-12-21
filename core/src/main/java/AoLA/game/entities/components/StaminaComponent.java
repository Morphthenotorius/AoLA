package AoLA.game.entities.components;

/** Tracks sprint stamina drain, regeneration, and exhaustion recovery. */
public class StaminaComponent {
    private static final float EXHAUSTION_RECOVERY_RATIO = 0.3f;

    private final float maxStamina;
    private final float drainRate;
    private final float regenRate;
    private final float sprintMultiplier;

    private float stamina;
    private boolean sprinting;
    private boolean exhausted;

    /** Creates a full stamina meter with the supplied sprint settings.
     * @param maxStamina maximum stamina
     * @param drainRate stamina spent per second while sprinting
     * @param regenRate stamina restored per second when not sprinting
     * @param sprintMultiplier movement-speed multiplier while sprinting
     */
    public StaminaComponent(float maxStamina, float drainRate, float regenRate, float sprintMultiplier) {
        this.maxStamina = maxStamina;
        this.drainRate = drainRate;
        this.regenRate = regenRate;
        this.sprintMultiplier = sprintMultiplier;
        this.stamina = maxStamina;
    }

    /** Updates sprinting, stamina and exhaustion recovery.
     * @param delta elapsed time in seconds
     * @param hasMoveInput whether movement is requested
     * @param sprintHeld whether the sprint control is held
     */
    public void update(float delta, boolean hasMoveInput, boolean sprintHeld) {
        if (hasMoveInput && sprintHeld && !exhausted && stamina > 0f) {
            sprinting = true;
            stamina = Math.max(0f, stamina - drainRate * delta);
            if (stamina == 0f) {
                exhausted = true;
                sprinting = false;
            }
            return;
        }

        sprinting = false;
        stamina = Math.min(maxStamina, stamina + regenRate * delta);
        if (exhausted && stamina >= maxStamina * EXHAUSTION_RECOVERY_RATIO) {
            exhausted = false;
        }
    }

    /** Returns the requested value.
     * @return sprint multiplier while sprinting, otherwise one
     */
    public float speedMultiplier() {
        return sprinting ? sprintMultiplier : 1f;
    }

    /** Returns the requested value.
     * @return current stamina
     */
    public float getStamina() {
        return stamina;
    }

    /** Returns the requested value.
     * @return maximum stamina
     */
    public float getMaxStamina() {
        return maxStamina;
    }

    /** Returns the requested value.
     * @return whether sprinting is active
     */
    public boolean isSprinting() {
        return sprinting;
    }
}
