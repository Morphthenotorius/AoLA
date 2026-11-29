package AoLA.game.Utilities;

public class AttackStats {
    private final float cooldown;
    private float timer = 0f;
    private float damage;
    private float knockbackForce;

    public AttackStats(float cooldown, float damage, float knockbackForce) {
        this.cooldown = cooldown;
        this.damage = damage;
        this.knockbackForce = knockbackForce;
    }

    public void update(float delta) {
        if (timer > 0f) {
            timer -= delta;
        }
    }

    public boolean isReady() {
        return timer <= 0f;
    }

    public void resetTimer() {
        timer = cooldown;
    }

    public float getDamage() { return damage; }
    public float getKnockbackForce() { return knockbackForce; }
}
