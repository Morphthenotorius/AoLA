package AoLA.game.Utilities;

/** Tracks attack damage, knockback and cooldown timing.
 */
public class AttackStats {
    private final float cooldown;
    private float timer = 0f;
    private final int damage;
    private final float knockbackForce;

    /** Creates a attack stats instance.
     * @param cooldown attack cooldown in seconds
     * @param damage damage amount
     * @param knockbackForce knockback strength
     */
    public AttackStats(float cooldown, int damage, float knockbackForce) {
        this.cooldown = cooldown;
        this.damage = damage;
        this.knockbackForce = knockbackForce;
    }

    /** Update.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {
        if (timer > 0f) {
            timer -= delta;
        }
    }

    /** Checks whether ready.
     * @return true if the attack cooldown has expired
     */
    public boolean isReady() {
        return timer <= 0f;
    }

    /** Reset timer.
     */
    public void resetTimer() {
        timer = cooldown;
    }

    /** Returns damage.
     * @return damage
     */
    public int getDamage() { return damage; }
    /** Returns knockback force.
     * @return knockback force
     */
    public float getKnockbackForce() { return knockbackForce; }
}
