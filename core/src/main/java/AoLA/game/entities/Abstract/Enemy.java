
    package AoLA.game.entities.Abstract;

import AoLA.game.Enums.EnemyState;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public abstract class Enemy extends Living {

    private EnemyState currentState = EnemyState.PATROL;

    private final Player target;
    private final CollisionManager collisionManager;
    private boolean requiresLineOfSight = false;

    private final Vector2 pointA;
    private final Vector2 pointB;

    private Vector2 currentPatrolTarget;

    protected float detectionRadius;
    protected float loseSightRadius;
    protected float attackRange;

    protected int attackDamage;
    protected float attackCooldown;
    protected float attackTimer;

    // Attack animations for Bat and Goblin
    private boolean hasAttackAnimations = false;
    private boolean attackDamageApplied = false;
    private final int attackHitFrame = 3;

    private boolean attackAnimationPlaying = false;
    private float attackAnimationTime = 0f;

    private Animation<TextureRegion> attackDown;
    private Animation<TextureRegion> attackUp;
    private Animation<TextureRegion> attackLeft;
    private Animation<TextureRegion> attackRight;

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

            // Load idle and walking animations.
            initDirectionalAnimations(
                "enemy_asset/" + enemyName,
                6,
                0.12f
            );

            // The character sheets contain walk and talk frames. Hold the
            // first talk frame for idle and use a single walk cycle for attacks.
            if ("arcane_mage".equalsIgnoreCase(enemyName)
                || "iron_knight".equalsIgnoreCase(enemyName)) {
                idleDown = new Animation<>(0.12f, idleDown.getKeyFrame(0f));
                idleUp = new Animation<>(0.12f, idleUp.getKeyFrame(0f));
                idleLeft = new Animation<>(0.12f, idleLeft.getKeyFrame(0f));
                idleRight = new Animation<>(0.12f, idleRight.getKeyFrame(0f));
                attackDown = loadDirectionalAnimation("enemy_asset/" + enemyName + "/walk", "walk_down", 6, 0.12f);
                attackDown.setPlayMode(Animation.PlayMode.NORMAL);
                attackUp = loadDirectionalAnimation("enemy_asset/" + enemyName + "/walk", "walk_up", 6, 0.12f);
                attackUp.setPlayMode(Animation.PlayMode.NORMAL);
                attackLeft = loadDirectionalAnimation("enemy_asset/" + enemyName + "/walk", "walk_left", 6, 0.12f);
                attackLeft.setPlayMode(Animation.PlayMode.NORMAL);
                attackRight = loadDirectionalAnimation("enemy_asset/" + enemyName + "/walk", "walk_right", 6, 0.12f);
                attackRight.setPlayMode(Animation.PlayMode.NORMAL);
                hasAttackAnimations = true;
            }

            // Load attack animations for enemies with complete attack sprite sets.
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

        updateAttackAnimation(delta);

        if (!canAct()) {
            stopAnimation();
            return;
        }

        // Do not move while attack animation is playing.
        if (attackAnimationPlaying) {
            stopAnimation();
            return;
        }

        updateCooldowns(delta);
        updateState();
        executeState(delta);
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

        // Apply damage only once at the hit frame.
        if (!attackDamageApplied
            && animation.getKeyFrameIndex(attackAnimationTime)
            >= attackHitFrame) {

            attackDamageApplied = true;

            boolean targetInRange =
                position.dst(target.getPosition()) <= attackRange;

            boolean canHitTarget =
                !requiresLineOfSight
                    || collisionManager.hasLineOfSight(this, target);

            if (target.isAlive() && targetInRange && canHitTarget) {
                target.takeDamage(attackDamage);
            }
        }

        // Finish attack animation.
        if (animation.isAnimationFinished(attackAnimationTime)) {

            attackAnimationPlaying = false;
            attackAnimationTime = 0f;
        }
    }

    private Animation<TextureRegion> getAttackAnimation() {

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
        attackAnimationPlaying = true;
        attackAnimationTime = 0f;
    }

    @Override
    public void render(SpriteBatch batch) {

        if (!attackAnimationPlaying) {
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

        batch.draw(
            frame,
            position.x,
            position.y,
            width,
            height
        );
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

        if (pointA.dst2(pointB) < 25f) {
            stopAnimation();
            return;
        }

        if (position.dst(currentPatrolTarget) < 5f) {
            switchPatrolTarget();
            stopAnimation();
            return;
        }

        moveTowards(
            currentPatrolTarget,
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

        direction.nor();

        Vector2 oldPosition = new Vector2(position);

        collisionManager.move(
            this,
            direction.x * moveSpeed * delta,
            direction.y * moveSpeed * delta
        );

        updateFacingDirection(direction);

        boolean actuallyMoved =
            position.dst2(oldPosition) > 0.001f;

        if (actuallyMoved) {

            isMoving = true;
            stateTime += delta;

        } else {

            stopAnimation();
        }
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
                // Legacy enemies without attack animations.
                target.takeDamage(attackDamage);
            }

            attackTimer = attackCooldown;
        }
    }

    protected void initCombatSpecs(
        float detectionRadius,
        float loseSightRadius,
        float attackRange,
        float attackCooldown
    ) {

        this.detectionRadius = detectionRadius;
        this.loseSightRadius = loseSightRadius;
        this.attackRange = attackRange;
        this.attackCooldown = attackCooldown;
    }

    protected void setRequiresLineOfSight(boolean required) {
        this.requiresLineOfSight = required;
    }
}
