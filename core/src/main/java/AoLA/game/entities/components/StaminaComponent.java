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

    public StaminaComponent(float maxStamina, float drainRate, float regenRate, float sprintMultiplier) {
        this.maxStamina = maxStamina;
        this.drainRate = drainRate;
        this.regenRate = regenRate;
        this.sprintMultiplier = sprintMultiplier;
        this.stamina = maxStamina;
    }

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

    public float speedMultiplier() {
        return sprinting ? sprintMultiplier : 1f;
    }

    public float getStamina() {
        return stamina;
    }

    public float getMaxStamina() {
        return maxStamina;
    }

    public boolean isSprinting() {
        return sprinting;
    }
}
