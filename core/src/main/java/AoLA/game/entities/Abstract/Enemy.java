package AoLA.game.entities.Abstract;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import AoLA.game.Enums.EnemyState;
import AoLA.game.entities.Concrete.Player;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Base class for enemy movement, combat, and animation.
 *
 * @author Mahammad
 */
public abstract class Enemy extends Living {
    private static final float PLAYER_KNOCKBACK = 420f;
    private static final float HURT_DURATION = 0.5f;
    private static final float STUN_DURATION = 5f;
    private static final int ATTACK_HIT_FRAME = 3;
    private static final float PATROL_RANGE_SQ = 25f;
    private static final float PATROL_SPEED_SCALE = 0.7f;

    private static Texture starTexture;
    private float stunOrbitTime;
    private final Player target;
    private final CollisionManager collisionManager;
    private final Vector2 pointA;
    private final Vector2 pointB;
    private final Vector2 tempDirection = new Vector2();

    private EnemyState currentState = EnemyState.PATROL;
    private Vector2 currentPatrolTarget;
    private boolean requiresLineOfSight = false;

    /** Distance at which the target can be detected. */
    protected float detectionRadius;
    /** Distance beyond which the target is lost. */
    protected float loseSightRadius;
    /** Maximum attack distance. */
    protected float attackRange;
    /** Damage dealt by an attack. */
    protected int attackDamage;
    /** Delay between attacks in seconds. */
    protected float attackCooldown;
    /** Remaining attack cooldown in seconds. */
    protected float attackTimer;

    private boolean hasAttackAnimations = false;
    private boolean attackDamageApplied = false;
    private boolean attackAnimationPlaying = false;
    private float attackAnimationTime = 0f;
    private float stunTimer = 0f;
    private float renderWidth;
    private float renderHeight;
    private float renderOffsetY;

    private Animation<TextureRegion>[] hurtAnimations;
    private Animation<TextureRegion> attackDown;
    private Animation<TextureRegion> attackUp;
    private Animation<TextureRegion> attackLeft;
    private Animation<TextureRegion> attackRight;

    /** Creates a patrolling enemy with combat settings.
     * @param startX patrol start x
     * @param startY patrol start y
     * @param endX patrol end x
     * @param endY patrol end y
     * @param speed movement speed
     * @param maxHealth maximum health
     * @param attackDamage damage per attack
     * @param target player to pursue
     * @param width entity width
     * @param height entity height
     * @param collisionManager collision and reach checks
     * @throws IllegalArgumentException if the collision manager is null
     */
    public Enemy(
        float startX,
        float startY,
        float endX,
        float endY,
        float speed,
        int maxHealth,
        int attackDamage,
        Player target,
        float width,
        float height,
        CollisionManager collisionManager
    ) {
        super(new Vector2(startX, startY), speed, maxHealth, width, height);

        if (collisionManager == null) {
            throw new IllegalArgumentException("CollisionManager cannot be null");
        }

        this.target = target;
        this.collisionManager = collisionManager;
        this.attackDamage = attackDamage;
        this.pointA = new Vector2(startX, startY);
        this.pointB = new Vector2(endX, endY);
        this.currentPatrolTarget = this.pointB;
        this.renderWidth = width;
        this.renderHeight = height;
    }

    /** Configures visual draw size and vertical offset without altering collision bounds.
     * @param renderWidth visual width in world units
     * @param renderHeight visual height in world units
     * @param renderOffsetY vertical draw offset in world units
     */
    protected void setVisualBounds(float renderWidth, float renderHeight, float renderOffsetY) {
        this.renderWidth = renderWidth;
        this.renderHeight = renderHeight;
        this.renderOffsetY = renderOffsetY;
    }

    /** Returns the top Y coordinate of the rendered enemy sprite.
     * @return visual top Y in world units
     */
    public float getVisualTopY() {
        return position.y + renderOffsetY + renderHeight;
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(
            frame,
            position.x + (width - renderWidth) / 2f,
            position.y + renderOffsetY,
            renderWidth,
            renderHeight
        );
    }


    private static Texture getStarTexture(){
        if(starTexture == null){
            Pixmap pixmap = new Pixmap(7,7,Pixmap.Format.RGBA8888);

            pixmap.setColor(1f,0.8f,0.1f,1f);
            for(int i = 0 ; i < 7 ; i++){
                pixmap.drawPixel(3, i);
                pixmap.drawPixel(i,3);
            }

            pixmap.setColor(1f, 0.95f, 0.4f, 1f);
            pixmap.drawPixel(2, 2);
            pixmap.drawPixel(4, 2);
            pixmap.drawPixel(2, 4);
            pixmap.drawPixel(4, 4);

            pixmap.setColor(1f, 1f, 1f, 1f);
            pixmap.drawPixel(3, 3);

            starTexture = new Texture(pixmap);
            starTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            pixmap.dispose();
        }
        return starTexture;
    }

    private void drawStunStars(SpriteBatch batch){
        if(!isStunned()){
            return;
        }

        Texture star = getStarTexture();
        float centerX = position.x + getWidth() / 2f;
        float centerY = position.y + getHeight() + 8f;

        for(int i = 0 ; i < 3 ; i++){
            float angle = stunOrbitTime + i * (MathUtils.PI2 / 3f);
            float starX = centerX + MathUtils.cos(angle) * 14f;
            float starY = centerY + MathUtils.sin(angle) * 5f;

            float size = 12f - MathUtils.sin(angle) * 3f;
            batch.draw(star,starX - size /2f,starY - size / 2f,size ,size);
        }
    }

    /** Loads 4x4 walk, attack, and hurt sheets (for ArcaneMage, IronKnight).
     * @param folderName folder under enemy_asset (e.g. "iron_knight")
     * @param sheetName sheet file prefix (e.g. "knight")
     */
    protected void initSheetCombat(String folderName, String sheetName) {
        String basePath = "enemy_asset/" + folderName;
        initPixelWalk(basePath + "/walk/" + sheetName + "_walk.png");

        Animation<TextureRegion>[] attacks = createSheetAnimations(
            loadPixelSheet(basePath + "/attack/" + sheetName + "_attack.png"),
            false
        );
        for (Animation<TextureRegion> anim : attacks) {
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
        attackDown = attacks[0];
        attackLeft = attacks[1];
        attackRight = attacks[2];
        attackUp = attacks[3];
        hasAttackAnimations = true;

        hurtAnimations = createSheetAnimations(
            loadPixelSheet(basePath + "/hurt/" + sheetName + "_hurt.png"),
            false
        );
        for (Animation<TextureRegion> anim : hurtAnimations) {
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
    }

    /** Loads frame-by-frame walk, idle, hurt, and attack animations.
     * @param folderName enemy asset folder name
     */
    @SuppressWarnings("unchecked")
    protected void initFolderCombat(String folderName) {
        String basePath = "enemy_asset/" + folderName;
        initDirectionalAnimations(basePath, 6, 0.12f);

        String[] directions = {"down", "left", "right", "up"};
        hurtAnimations = (Animation<TextureRegion>[]) new Animation<?>[directions.length];
        for (int i = 0; i < directions.length; i++) {
            hurtAnimations[i] = loadDirectionalAnimation(basePath + "/hurt", "hurt_" + directions[i], 6, 0.08f);
            hurtAnimations[i].setPlayMode(Animation.PlayMode.NORMAL);
        }

        attackDown = loadDirectionalAnimation(basePath + "/attack", "attack_down", 6, 0.12f);
        attackUp = loadDirectionalAnimation(basePath + "/attack", "attack_up", 6, 0.12f);
        attackLeft = loadDirectionalAnimation(basePath + "/attack", "attack_left", 6, 0.12f);
        attackRight = loadDirectionalAnimation(basePath + "/attack", "attack_right", 6, 0.12f);

        attackDown.setPlayMode(Animation.PlayMode.NORMAL);
        attackUp.setPlayMode(Animation.PlayMode.NORMAL);
        attackLeft.setPlayMode(Animation.PlayMode.NORMAL);
        attackRight.setPlayMode(Animation.PlayMode.NORMAL);
        hasAttackAnimations = true;
    }
    @Override
    public void render(SpriteBatch batch){
        super.render(batch);
        drawStunStars(batch);
    }
    /** Checks the stun timer.
     * @return true while stunned
     */
    public boolean isStunned() {
        return stunTimer > 0f;
    }

    /** Checks the damage reaction.
     * @return true while the hurt timer is active
     */
    public boolean isReactingToDamage() {
        return hurtTimer > 0f;
    }

    /** Returns the current AI state.
     * @return current enemy state
     */
    public EnemyState getCurrentState() {
        return currentState;
    }

    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        updateKnockback(delta, collisionManager);

        if (isStunned()) {
            stunOrbitTime += delta * 5f;
            stunTimer = Math.max(0f, stunTimer - delta);
            if (!isStunned()) {
                health = maxHealth;
                stunOrbitTime = 0f;
            }
            return;
        }

        if (hurtTimer > 0f) {
            stopAnimation();
            return;
        }

        updateAttackAnimation(delta);

        if (!isAlive() || target == null || !target.isAlive() || attackAnimationPlaying) {
            stopAnimation();
            return;
        }

        if (attackTimer > 0f) {
            attackTimer = Math.max(0f, attackTimer - delta);
        }

        updateState();
        executeState(delta);
    }

    @Override
    public void takeDamage(int damage) {
        if (isStunned()) {
            return;
        }

        int oldHealth = health;
        super.takeDamage(damage);

        if (health < oldHealth) {
            hurtTimer = HURT_DURATION;
            attackAnimationPlaying = false;

            if (!isAlive()) {
                stunTimer = STUN_DURATION;
                stopAnimation();
            }
        }
    }

    @Override
    protected boolean applyTint(SpriteBatch batch) {
        if (isStunned() && hurtTimer <= 0f) {
            batch.setColor(0.55f, 0.75f, 1f, 0.8f);
            return true;
        }
        return super.applyTint(batch);
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        if (hurtTimer > 0f && hurtAnimations != null) {
            float elapsed = HURT_DURATION - hurtTimer;
            return hurtAnimations[getDirectionIndex()].getKeyFrame(elapsed, false);
        }

        if (attackAnimationPlaying) {
            Animation<TextureRegion> animation = getAttackAnimation();
            if (animation != null) {
                return animation.getKeyFrame(attackAnimationTime, false);
            }
        }

        return super.getCurrentFrame();
    }

    private void updateAttackAnimation(float delta) {
        if (!attackAnimationPlaying) {
            return;
        }

        attackAnimationTime += delta;
        Animation<TextureRegion> animation = getAttackAnimation();

        if (animation == null) {
            attackAnimationPlaying = false;
            attackAnimationTime = 0f;
            return;
        }

        Object[] frames = animation.getKeyFrames();
        int hitFrame = Math.min(ATTACK_HIT_FRAME, frames.length - 1);
        if (!attackDamageApplied && animation.getKeyFrameIndex(attackAnimationTime) >= hitFrame) {
            attackDamageApplied = true;
            boolean inRange = position.dst(target.getPosition()) <= attackRange;
            boolean hasSight = !requiresLineOfSight || collisionManager.hasLineOfSight(this, target);
            if (target.isAlive() && inRange && hasSight) {
                hitTarget();
            }
        }

        if (animation.isAnimationFinished(attackAnimationTime)) {
            attackAnimationPlaying = false;
            attackAnimationTime = 0f;
        }
    }

    private Animation<TextureRegion> getAttackAnimation() {
        switch (currentDirection) {
            case UP:    return attackUp;
            case LEFT:  return attackLeft;
            case RIGHT: return attackRight;
            default:    return attackDown;
        }
    }

    private void updateState() {
        boolean canSeeTarget = !requiresLineOfSight || collisionManager.hasLineOfSight(this, target);
        if (!canSeeTarget) {
            currentState = EnemyState.PATROL;
            return;
        }

        float distance = position.dst(target.getPosition());
        if (distance <= attackRange) {
            currentState = EnemyState.ATTACK;
        } else if (distance <= detectionRadius || (currentState == EnemyState.ATTACK && distance <= loseSightRadius)) {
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
                moveTowards(target.getPosition(), speed, delta);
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
        boolean singlePoint = pointA.dst2(pointB) < PATROL_RANGE_SQ;
        Vector2 destination = singlePoint ? pointA : currentPatrolTarget;

        if (position.dst2(destination) < PATROL_RANGE_SQ) {
            if (!singlePoint) {
                currentPatrolTarget = (currentPatrolTarget == pointB) ? pointA : pointB;
            }
            stopAnimation();
            return;
        }

        moveTowards(destination, speed * PATROL_SPEED_SCALE, delta);
    }

    @Override
    protected void moveTowards(Vector2 destination, float moveSpeed, float delta) {
        tempDirection.set(destination).sub(position);
        if (tempDirection.len2() < 0.001f) {
            stopAnimation();
            return;
        }

        float distance = tempDirection.len();
        tempDirection.scl(1f / distance);

        float step = Math.min(moveSpeed * delta, distance);
        boolean moved = collisionManager.move(this, tempDirection.x * step, tempDirection.y * step);

        updateFacingDirection(tempDirection);

        if (moved) {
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

        if (requiresLineOfSight && !collisionManager.hasLineOfSight(this, target)) {
            currentState = EnemyState.CHASE;
            return;
        }

        tempDirection.set(target.getPosition()).sub(position);
        if (!tempDirection.isZero(0.001f)) {
            updateFacingDirection(tempDirection);
        }

        if (attackTimer <= 0f) {
            if (hasAttackAnimations) {
                attackDamageApplied = false;
                attackAnimationPlaying = true;
                attackAnimationTime = 0f;
            } else {
                hitTarget();
            }
            attackTimer = attackCooldown;
        }
    }

    /** Sets enemy detection and attack distances and timing.
     * @param detectionRadius detection distance
     * @param loseSightRadius distance for losing sight
     * @param attackRange attack distance
     * @param attackCooldown seconds between attacks
     */
    protected void initCombatSpecs(float detectionRadius, float loseSightRadius, float attackRange, float attackCooldown) {
        this.detectionRadius = detectionRadius;
        this.loseSightRadius = loseSightRadius;
        this.attackRange = attackRange;
        this.attackCooldown = attackCooldown;
    }

    /** Sets whether detecting the player requires a clear line of sight.
     * @param required whether line of sight is required
     */
    protected void setRequiresLineOfSight(boolean required) {
        this.requiresLineOfSight = required;
    }
}
