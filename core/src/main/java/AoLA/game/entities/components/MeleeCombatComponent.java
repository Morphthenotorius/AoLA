package AoLA.game.entities.components;

import AoLA.game.Enums.Direction;
import AoLA.game.Utilities.AttackStats;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

/** Manages melee attack timing, lunge movement, hitbox checks, and swing callbacks. */
public class MeleeCombatComponent {
    private static final float ATTACK_RANGE = 28f;
    private static final float PUNCH_DURATION = 0.24f;
    private static final float LUNGE_START = 0.03f;
    private static final float LUNGE_END = 0.11f;
    private static final float LUNGE_SPEED = 140f;
    private static final float IMPACT_TIME = 0.08f;

    private static final float FRAME_1_END = 0.04f;
    private static final float FRAME_2_END = 0.08f;
    private static final float FRAME_3_END = 0.17f;

    private final AttackStats stats;
    private final CollisionManager collisionManager;
    private final Rectangle hitbox = new Rectangle();

    private boolean attacking;
    private float attackTime;
    private boolean impactProcessed;
    private Runnable onSwing;

    public MeleeCombatComponent(AttackStats stats, CollisionManager collisionManager) {
        this.stats = stats;
        this.collisionManager = collisionManager;
    }

    public void updateCooldown(float delta) {
        stats.update(delta);
    }

    public boolean canAttack(Living owner, boolean hurt) {
        return owner.isAlive() && !hurt && stats.isReady();
    }

    public void startAttack() {
        attacking = true;
        attackTime = 0f;
        impactProcessed = false;
    }

    public void cancel() {
        attacking = false;
        attackTime = 0f;
    }

    public boolean triggerImmediate(Living owner, List<? extends Living> targets) {
        if (onSwing != null) {
            onSwing.run();
        }
        return performHit(owner, targets);
    }

    public boolean updateAttack(Living owner, float delta, List<? extends Living> targets) {
        if (!attacking) {
            return false;
        }

        attackTime += delta;
        Direction dir = owner.getCurrentDirection();

        if (attackTime >= LUNGE_START && attackTime <= LUNGE_END) {
            float step = LUNGE_SPEED * delta;
            collisionManager.move(owner, dir.dx() * step, dir.dy() * step);
        }

        boolean hit = false;
        if (!impactProcessed && attackTime >= IMPACT_TIME) {
            impactProcessed = true;
            if (onSwing != null) {
                onSwing.run();
            }
            hit = performHit(owner, targets);
        }

        if (attackTime >= PUNCH_DURATION) {
            attacking = false;
        }
        return hit;
    }

    public boolean performHit(Living owner, List<? extends Living> targets) {
        stats.resetTimer();
        positionHitbox(owner.getBounds(), owner.getCurrentDirection());

        boolean hit = false;
        for (Living target : targets) {
            if (target == owner || !target.isAlive()) {
                continue;
            }
            if (!target.getBounds().overlaps(hitbox)) {
                continue;
            }
            if (!collisionManager.canReachWithAttack(owner, target)) {
                continue;
            }

            int oldHealth = target.getHealth();
            target.takeDamage(stats.getDamage());
            if (target.getHealth() < oldHealth) {
                target.applyKnockback(owner.getPosition(), stats.getKnockbackForce());
                hit = true;
            }
        }
        return hit;
    }

    private void positionHitbox(Rectangle bounds, Direction dir) {
        float x = dir == Direction.LEFT ? bounds.x - ATTACK_RANGE : bounds.x;
        float y = dir == Direction.DOWN ? bounds.y - ATTACK_RANGE : bounds.y;
        float w = (dir == Direction.LEFT || dir == Direction.RIGHT)
            ? bounds.width + ATTACK_RANGE
            : bounds.width;
        float h = (dir == Direction.UP || dir == Direction.DOWN)
            ? bounds.height + ATTACK_RANGE
            : bounds.height;
        hitbox.set(x, y, w, h);
    }

    public int getFrameIndex() {
        if (attackTime < FRAME_1_END) return 0;
        if (attackTime < FRAME_2_END) return 1;
        if (attackTime < FRAME_3_END) return 2;
        return 3;
    }

    public boolean isAttacking() {
        return attacking;
    }

    public void setOnSwing(Runnable onSwing) {
        this.onSwing = onSwing;
    }
}
