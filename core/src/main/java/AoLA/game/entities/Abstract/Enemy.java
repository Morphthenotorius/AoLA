
package AoLA.game.entities.Abstract;

import AoLA.game.Enums.EnemyState;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

/** Base class for enemy movement, combat and animation.
 */
public abstract class Enemy extends Living {

    private static final float PLAYER_KNOCKBACK = 420f;
    private EnemyState currentState = EnemyState.PATROL;

    private final Player target;
    private final CollisionManager collisionManager;
    private boolean requiresLineOfSight = false;

    private final Vector2 pointA;
    private final Vector2 pointB;

    private Vector2 currentPatrolTarget;

    /** Detection radius. */
    protected float detectionRadius;
    /** Lose sight radius. */
    protected float loseSightRadius;
    /** Attack range. */
    protected float attackRange;

    /** Attack damage. */
    protected int attackDamage;
    /** Attack cooldown. */
    protected float attackCooldown;
    /** Attack timer. */
    protected float attackTimer;

    private boolean hasAttackAnimations = false;
    private boolean attackDamageApplied = false;
    private static final int ATTACK_HIT_FRAME = 3;
    private static final float STUN_DURATION = 5f;
    private float stunTimer;
    private Animation<TextureRegion>[][] mummyAttacks;
    private int mummyAttackIndex;
    private Animation<TextureRegion>[] hurtAnimations;

    private boolean attackAnimationPlaying = false;
    private float attackAnimationTime = 0f;

    private Animation<TextureRegion> attackDown;
    private Animation<TextureRegion> attackUp;
    private Animation<TextureRegion> attackLeft;
    private Animation<TextureRegion> attackRight;

    /** Creates a enemy instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param speed movement speed
     * @param maxHealth maximum health
     * @param attackDamage attack damage value
     * @param enemyName enemy name value
     * @param target player targeted by the enemy
     * @param width width in pixels
     * @param height height in pixels
     * @param collisionManager collision and movement manager
     * @param useNewSpriteFormat use new sprite format value
     */
    public Enemy(
        float startX,
        float startY,
        float endX,
        float endY,
        float speed,
        int maxHealth,
        int attackDamage,
        String enemyName,
        Player target,
        float width,
        float height,
        CollisionManager collisionManager,
        boolean useNewSpriteFormat
    ) {
        super(
            new Vector2(startX, startY),
            speed,
            maxHealth,
            width,
            height
        );

        this.target = target;
        this.collisionManager = collisionManager;
        this.attackDamage = attackDamage;

        this.pointA = new Vector2(startX, startY);
        this.pointB = new Vector2(endX, endY);
        this.currentPatrolTarget = this.pointB;

        if (collisionManager == null) {
            throw new IllegalArgumentException(
                "CollisionManager cannot be null"
            );
        }

        if (useNewSpriteFormat) {

            if ("arcane_mage".equalsIgnoreCase(enemyName)
                || "iron_knight".equalsIgnoreCase(enemyName)) {
                String name = "arcane_mage".equalsIgnoreCase(enemyName) ? "mage" : "knight";
                initPixelWalk("animations/" + name + "_walk.png");
                Animation<TextureRegion>[] attacks = createSheetAnimations(
                    loadPixelSheet("animations/" + name + "_attack.png"), false);
                attackDown = attacks[0];
                attackLeft = attacks[1];
                attackRight = attacks[2];
                attackUp = attacks[3];
                for (Animation<TextureRegion> animation : attacks) {
                    animation.setPlayMode(Animation.PlayMode.NORMAL);
                }
                initHurtSheet("animations/" + name + "_hurt.png");
                hasAttackAnimations = true;
            } else {
                initDirectionalAnimations("enemy_asset/" + enemyName, 6, 0.12f);
            }

            if ("bat".equalsIgnoreCase(enemyName) || "goblin".equalsIgnoreCase(enemyName)
                || "skeleton".equalsIgnoreCase(enemyName) || "zombie".equalsIgnoreCase(enemyName)
                || "ghost".equalsIgnoreCase(enemyName)) {
                String hurtPath = "enemy_asset/" + enemyName + "/hurt";
                @SuppressWarnings("unchecked")
                Animation<TextureRegion>[] reactions = (Animation<TextureRegion>[]) new Animation<?>[4];
                String[] directions = {"down", "left", "right", "up"};
                for (int i = 0; i < directions.length; i++) {
                    reactions[i] = loadDirectionalAnimation(hurtPath, "hurt_" + directions[i], 6, 0.08f);
                    reactions[i].setPlayMode(Animation.PlayMode.NORMAL);
                }
                hurtAnimations = reactions;
            }
            if ("bat".equalsIgnoreCase(enemyName)
                || "goblin".equalsIgnoreCase(enemyName)
                || "skeleton".equalsIgnoreCase(enemyName)
                || "zombie".equalsIgnoreCase(enemyName)
                || "ghost".equalsIgnoreCase(enemyName)) {
                hasAttackAnimations = true;

                String attackPath =
                    "enemy_asset/" + enemyName + "/attack";

                attackDown = loadDirectionalAnimation(
                    attackPath,
                    "attack_down",
                    6,
                    0.12f
                );

                attackUp = loadDirectionalAnimation(
                    attackPath,
                    "attack_up",
                    6,
                    0.12f
                );

                attackLeft = loadDirectionalAnimation(
                    attackPath,
                    "attack_left",
                    6,
                    0.12f
                );

                attackRight = loadDirectionalAnimation(
                    attackPath,
                    "attack_right",
                    6,
                    0.12f
                );

                attackDown.setPlayMode(Animation.PlayMode.NORMAL);
                attackUp.setPlayMode(Animation.PlayMode.NORMAL);
                attackLeft.setPlayMode(Animation.PlayMode.NORMAL);
                attackRight.setPlayMode(Animation.PlayMode.NORMAL);
            }

        } else {

            // Legacy animations for Skeleton, Mummy and IronKnight.
            String basePath = "enemy_asset/"
                + enemyName
                + "_asset/"
                + enemyName;

            initAnimations(
                basePath + "_down",
                basePath + "_up",
                basePath + "_left",
                basePath + "_right",
                4,
                0.15f
            );
        }
    }

    /** Creates a enemy instance.
     * @param startX starting x-coordinate
     * @param startY starting y-coordinate
     * @param endX ending x-coordinate
     * @param endY ending y-coordinate
     * @param speed movement speed
     * @param maxHealth maximum health
     * @param attackDamage attack damage value
     * @param enemyName enemy name value
     * @param target player targeted by the enemy
     * @param width width in pixels
     * @param height height in pixels
     * @param collisionManager collision and movement manager
     */
    public Enemy(
        float startX,
        float startY,
        float endX,
        float endY,
        float speed,
        int maxHealth,
        int attackDamage,
        String enemyName,
        Player target,
        float width,
        float height,
        CollisionManager collisionManager
    ) {
        this(
            startX,
            startY,
            endX,
            endY,
            speed,
            maxHealth,
            attackDamage,
            enemyName,
            target,
            width,
            height,
            collisionManager,
            false
        );
    }

    @Override
    public void update(float delta) {

        updateCombatEffects(delta);
        updateKnockback(delta, collisionManager);
        if (isStunned()) {
            stunTimer = Math.max(0f, stunTimer - delta);
            if (!isStunned()) {
                health = maxHealth;
            }
            return;
        }
        if (hurtTimer > 0f) {
            stopAnimation();
            return;
        }
        updateAttackAnimation(delta);

        if (!canAct()) {
            stopAnimation();
            return;
        }
        if (attackAnimationPlaying) {
            stopAnimation();
            return;
        }

        updateCooldowns(delta);
        updateState();
        executeState(delta);
    }

    /** Loads the mummy attack animations. */
    @SuppressWarnings("unchecked")
    protected void initMummyAttacks() {
        String[] directions = {"down", "left", "right", "up"};
        mummyAttacks = (Animation<TextureRegion>[][]) new Animation<?>[4][];
        for (int i = 0; i < directions.length; i++) {
            Texture sheet = loadPixelSheet("animations/mummy_" + directions[i] + "_attacks.png");
            mummyAttacks[i] = createSheetAnimations(sheet, i == 1);
            for (Animation<TextureRegion> animation : mummyAttacks[i]) {
                animation.setPlayMode(Animation.PlayMode.NORMAL);
            }
        }
        hasAttackAnimations = true;
    }

    /** Init hurt sheet.
     * @param path asset path
     */
    protected void initHurtSheet(String path) {
        hurtAnimations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> animation : hurtAnimations) {
            animation.setPlayMode(Animation.PlayMode.NORMAL);
        }
    }

    /** Checks whether stunned.
     * @return true while the enemy is stunned
     */
    public boolean isStunned() {
        return stunTimer > 0f;
    }

    @Override
    public void takeDamage(int damage) {
        if (isStunned()) {
            return;
        }
        int oldHealth = health;
        super.takeDamage(damage);
        if (health < oldHealth) {
            hurtTimer = 0.5f;
            attackAnimationPlaying = false;
            if (!isAlive()) {
                stunTimer = STUN_DURATION;
                stopAnimation();
            }
        }
    }

    /** Checks whether reacting to damage.
     * @return true while the damage reaction is active
     */
    public boolean isReactingToDamage() {
        return hurtTimer > 0f;
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        if (hurtTimer > 0f && hurtAnimations != null) {
            int direction;
            switch (currentDirection) {
                case LEFT: direction = 1; break;
                case RIGHT: direction = 2; break;
                case UP: direction = 3; break;
                default: direction = 0; break;
            }
            return hurtAnimations[direction].getKeyFrame(0.5f - hurtTimer, false);
        }
        return super.getCurrentFrame();
    }

    private void updateAttackAnimation(float delta) {

        if (!attackAnimationPlaying) {
            return;
        }

        attackAnimationTime += delta;

        Animation<TextureRegion> animation =
            getAttackAnimation();

        if (animation == null) {
            attackAnimationPlaying = false;
            attackAnimationTime = 0f;
            return;
        }
        Object[] frames = animation.getKeyFrames();
        int hitFrame = Math.min(ATTACK_HIT_FRAME, frames.length - 1);
        if (!attackDamageApplied
            && animation.getKeyFrameIndex(attackAnimationTime) >= hitFrame) {

            attackDamageApplied = true;

            boolean targetInRange =
                position.dst(target.getPosition()) <= attackRange;

            boolean canHitTarget =
                !requiresLineOfSight
                    || collisionManager.hasLineOfSight(this, target);

            if (target.isAlive() && targetInRange && canHitTarget) {
                hitTarget();
            }
        }

        // Finish attack animation.
        if (animation.isAnimationFinished(attackAnimationTime)) {

            attackAnimationPlaying = false;
            attackAnimationTime = 0f;
        }
    }

    private Animation<TextureRegion> getAttackAnimation() {
        if (mummyAttacks != null) {
            int direction;
            switch (currentDirection) {
                case LEFT: direction = 1; break;
                case RIGHT: direction = 2; break;
                case UP: direction = 3; break;
                default: direction = 0; break;
            }
            return mummyAttacks[direction][mummyAttackIndex];
        }
        switch (currentDirection) {

            case UP:
                return attackUp;

            case LEFT:
                return attackLeft;

            case RIGHT:
                return attackRight;

            case DOWN:
            default:
                return attackDown;
        }
    }

    private void startAttackAnimation() {

        if (!hasAttackAnimations) {
            return;
        }

        attackDamageApplied = false;
        if (mummyAttacks != null) mummyAttackIndex = com.badlogic.gdx.math.MathUtils.random(3);
        attackAnimationPlaying = true;
        attackAnimationTime = 0f;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isStunned() && hurtTimer <= 0f) {
            float previousColor = batch.getPackedColor();
            batch.setColor(0.55f, 0.75f, 1f, 0.8f);
            drawFrame(batch, getCurrentFrame());
            batch.setPackedColor(previousColor);
            return;
        }
        if (hurtTimer > 0f && hurtAnimations == null) {
            float elapsed = 0.5f - hurtTimer;
            float shake = com.badlogic.gdx.math.MathUtils.sin(elapsed * 30f) * 3f;
            batch.setColor(1f, 0.25f, 0.25f, 1f);
            batch.draw(super.getCurrentFrame(), position.x + shake, position.y, width, height);
            batch.setColor(Color.WHITE);
            return;
        }
        if (!attackAnimationPlaying || hurtTimer > 0f) {
            super.render(batch);
            return;
        }

        Animation<TextureRegion> animation =
            getAttackAnimation();

        if (animation == null) {
            super.render(batch);
            return;
        }

        TextureRegion frame =
            animation.getKeyFrame(attackAnimationTime, false);

        drawFrame(batch, frame);
    }

    private boolean canAct() {
        return isAlive()
            && target != null
            && target.isAlive();
    }

    private void updateCooldowns(float delta) {

        if (attackTimer > 0f) {
            attackTimer = Math.max(0f, attackTimer - delta);
        }
    }

    /** Returns current state.
     * @return current state
     */
    public EnemyState getCurrentState() {
        return currentState;
    }

    private void updateState() {

        float distance = position.dst(target.getPosition());

        boolean canSeeTarget =
            !requiresLineOfSight
                || collisionManager.hasLineOfSight(this, target);

        // If a wall blocks the enemy's vision, stop chasing.
        if (!canSeeTarget) {
            currentState = EnemyState.PATROL;
            return;
        }

        if (distance <= attackRange) {

            currentState = EnemyState.ATTACK;

        } else if (
            distance <= detectionRadius
                || (currentState == EnemyState.ATTACK
                && distance <= loseSightRadius)
        ) {

            currentState = EnemyState.CHASE;

        } else {

            currentState = EnemyState.PATROL;
        }
    }

    private void executeState(float delta) {

        switch (currentState) {

            case PATROL:
                patrol(delta);
                break;

            case CHASE:
                chase(delta);
                break;

            case ATTACK:
                attack();
                break;

            default:
                stopAnimation();
                break;
        }
    }

    private void patrol(float delta) {

        boolean singlePoint = pointA.dst2(pointB) < 25f;
        Vector2 destination = singlePoint ? pointA : currentPatrolTarget;
        if (position.dst2(destination) < 25f) {
            if (!singlePoint) {
                switchPatrolTarget();
            }
            stopAnimation();
            return;
        }

        moveTowards(
            destination,
            speed * 0.7f,
            delta
        );
    }

    private void switchPatrolTarget() {

        if (currentPatrolTarget == pointB) {
            currentPatrolTarget = pointA;
        } else {
            currentPatrolTarget = pointB;
        }
    }

    private void chase(float delta) {

        moveTowards(
            target.getPosition(),
            speed,
            delta
        );
    }

    @Override
    protected void moveTowards(
        Vector2 destination,
        float moveSpeed,
        float delta
    ) {

        Vector2 direction =
            new Vector2(destination).sub(position);

        if (direction.len2() < 0.001f) {
            stopAnimation();
            return;
        }

        float distance = direction.len();
        direction.scl(1f / distance);
        float step = Math.min(moveSpeed * delta, distance);
        boolean actuallyMoved = collisionManager.move(this, direction.x * step, direction.y * step);

        updateFacingDirection(direction);

        if (actuallyMoved) {

            isMoving = true;
            stateTime += delta;

        } else {

            stopAnimation();
        }
    }

    private void hitTarget() {
        target.takeDamage(attackDamage);
        target.applyKnockback(position, PLAYER_KNOCKBACK);
    }

    private void attack() {

        stopAnimation();

        if (requiresLineOfSight
            && !collisionManager.hasLineOfSight(this, target)) {

            currentState = EnemyState.CHASE;
            return;
        }

        Vector2 directionToTarget =
            new Vector2(target.getPosition()).sub(position);

        if (!directionToTarget.isZero(0.001f)) {
            updateFacingDirection(directionToTarget);
        }

        if (attackTimer <= 0f) {

            if (hasAttackAnimations) {
                startAttackAnimation();
            } else {
                hitTarget();
            }

            attackTimer = attackCooldown;
        }
    }

    /** Init combat specs.
     * @param detectionRadius enemy detection radius
     * @param loseSightRadius distance at which the enemy loses its target
     * @param attackRange maximum attack range
     * @param attackCooldown delay between attacks in seconds
     */
    protected void initCombatSpecs(float detectionRadius, float loseSightRadius, float attackRange, float attackCooldown) {

        this.detectionRadius = detectionRadius;
        this.loseSightRadius = loseSightRadius;
        this.attackRange = attackRange;
        this.attackCooldown = attackCooldown;
    }

    /** Updates requires line of sight.
     * @param required whether line of sight is required
     */
    protected void setRequiresLineOfSight(boolean required) {
        this.requiresLineOfSight = required;
    }
}
