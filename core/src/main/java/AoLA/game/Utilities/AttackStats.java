package AoLA.game.Utilities;

public class AttackStats {
    private final float cooldown;
    private float timer = 0f;
    private final int damage;
    private final float knockbackForce;

    public AttackStats(float cooldown, int damage, float knockbackForce) {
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

    public int getDamage() { return damage; }
    public float getKnockbackForce() { return knockbackForce; }
}
