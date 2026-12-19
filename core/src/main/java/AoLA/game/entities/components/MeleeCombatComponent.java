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
    private static final float HITBOX_PAD = 14f;
    private static final float ASSIST_RANGE = 100f;
    private static final float ASSIST_HIT_REACH = 54f;
    private static final float ASSIST_MIN_ALIGNMENT = 0.5f;
    private static final float ATTACK_BUFFER_WINDOW = 0.10f;
    private static final int COMBO_LENGTH = 3;
    private static final float COMBO_RESET_WINDOW = 0.98f;
    private static final int FINISHER_BONUS_DAMAGE = 14;
    private static final float FINISHER_KNOCKBACK_MULTIPLIER = 2.35f;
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
    private float assistDirX;
    private float assistDirY;
    private float bufferTimer;
    private int comboCount;
    private float comboResetTimer;
    private boolean finisherAttack;
    private Runnable onSwing;

    public MeleeCombatComponent(AttackStats stats, CollisionManager collisionManager) {
        this.stats = stats;
        this.collisionManager = collisionManager;
    }

    public void updateCooldown(float delta) {
        stats.update(delta);
        bufferTimer = Math.max(0f, bufferTimer - delta);
        if (!attacking && comboResetTimer > 0f) {
            comboResetTimer = Math.max(0f, comboResetTimer - delta);
            if (comboResetTimer == 0f) {
                comboCount = 0;
            }
        }
    }

    public void queueAttack(boolean pressed) {
        if (pressed) {
            bufferTimer = ATTACK_BUFFER_WINDOW;
        }
    }

    public boolean consumeBufferedAttack() {
        if (bufferTimer > 0f) {
            bufferTimer = 0f;
            return true;
        }
        return false;
    }

    public boolean canAttack(Living owner, boolean hurt) {
        return owner.isAlive() && !hurt && stats.isReady();
    }

    public void startAttack(Living owner, List<? extends Living> targets) {
        attacking = true;
        attackTime = 0f;
        impactProcessed = false;
        advanceCombo();

        Direction dir = owner.getCurrentDirection();
        assistDirX = dir.dx();
        assistDirY = dir.dy();

        Living bestTarget = findAssistTarget(owner, targets);
        if (bestTarget != null) {
            float dx = bestTarget.getCenterX() - owner.getCenterX();
            float dy = bestTarget.getCenterY() - owner.getCenterY();
            float dist = (float) Math.hypot(dx, dy);
            if (dist >= 0.001f) {
                assistDirX = dx / dist;
                assistDirY = dy / dist;
            }
        }
    }

    public void cancel() {
        attacking = false;
        attackTime = 0f;
        bufferTimer = 0f;
        finisherAttack = false;
    }

    public boolean triggerImmediate(Living owner, List<? extends Living> targets) {
        advanceCombo();
        if (onSwing != null) {
            onSwing.run();
        }
        return performHit(owner, targets);
    }

    private void advanceCombo() {
        comboCount = (comboCount % COMBO_LENGTH) + 1;
        finisherAttack = (comboCount == COMBO_LENGTH);
        comboResetTimer = COMBO_RESET_WINDOW;
    }

    public boolean updateAttack(Living owner, float delta, List<? extends Living> targets) {
        if (!attacking) {
            return false;
        }

        attackTime += delta;

        if (attackTime >= LUNGE_START && attackTime <= LUNGE_END) {
            float step = LUNGE_SPEED * delta;
            collisionManager.move(owner, assistDirX * step, assistDirY * step);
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
        int damage = finisherAttack ? stats.getDamage() + FINISHER_BONUS_DAMAGE : stats.getDamage();
        float knockback = finisherAttack
            ? stats.getKnockbackForce() * FINISHER_KNOCKBACK_MULTIPLIER
            : stats.getKnockbackForce();
        for (Living target : targets) {
            if (target == owner || !target.isAlive()) {
                continue;
            }
            if (!target.getBounds().overlaps(hitbox) && !isInAssistCone(owner, target)) {
                continue;
            }
            if (!collisionManager.canReachWithAttack(owner, target)) {
                continue;
            }

            int oldHealth = target.getHealth();
            target.takeDamage(damage);
            if (target.getHealth() < oldHealth) {
                target.applyKnockback(owner.getPosition(), knockback);
                hit = true;
            }
        }
        return hit;
    }

    private Living findAssistTarget(Living owner, List<? extends Living> targets) {
        Direction dir = owner.getCurrentDirection();
        float fx = dir.dx();
        float fy = dir.dy();

        Living bestTarget = null;
        float bestDist = Float.MAX_VALUE;

        for (Living target : targets) {
            if (target == owner || !target.isAlive()) {
                continue;
            }

            float dx = target.getCenterX() - owner.getCenterX();
            float dy = target.getCenterY() - owner.getCenterY();
            float dist = (float) Math.hypot(dx, dy);
            if (dist > ASSIST_RANGE) {
                continue;
            }

            if (dist >= 0.001f) {
                float nx = dx / dist;
                float ny = dy / dist;
                float alignment = fx * nx + fy * ny;
                if (alignment < ASSIST_MIN_ALIGNMENT) {
                    continue;
                }
            }

            if (!collisionManager.canReachWithAttack(owner, target)) {
                continue;
            }

            if (dist < bestDist) {
                bestDist = dist;
                bestTarget = target;
            }
        }

        return bestTarget;
    }

    private boolean isInAssistCone(Living owner, Living target) {
        float dx = target.getCenterX() - owner.getCenterX();
        float dy = target.getCenterY() - owner.getCenterY();
        float dist = (float) Math.hypot(dx, dy);
        if (dist > ASSIST_HIT_REACH) {
            return false;
        }
        if (dist < 0.001f) {
            return true;
        }

        Direction dir = owner.getCurrentDirection();
        float alignment = dir.dx() * (dx / dist) + dir.dy() * (dy / dist);
        return alignment >= ASSIST_MIN_ALIGNMENT;
    }

    private void positionHitbox(Rectangle bounds, Direction dir) {
        boolean horizontal = (dir == Direction.LEFT || dir == Direction.RIGHT);
        float x = dir == Direction.LEFT ? bounds.x - ATTACK_RANGE : (horizontal ? bounds.x : bounds.x - HITBOX_PAD);
        float y = dir == Direction.DOWN ? bounds.y - ATTACK_RANGE : (horizontal ? bounds.y - HITBOX_PAD : bounds.y);
        float w = horizontal ? bounds.width + ATTACK_RANGE : bounds.width + HITBOX_PAD * 2f;
        float h = horizontal ? bounds.height + HITBOX_PAD * 2f : bounds.height + ATTACK_RANGE;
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

    public boolean isFinisherAttack() {
        return finisherAttack;
    }

    public void setOnSwing(Runnable onSwing) {
        this.onSwing = onSwing;
    }
}
