package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.Utilities.AttackStats;
import AoLA.game.entities.Abstract.Attacker;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.entities.components.CharacterVisualConfig;
import AoLA.game.entities.components.MeleeCombatComponent;
import AoLA.game.entities.components.StaminaComponent;
import AoLA.game.input.LibGdxPlayerInput;
import AoLA.game.input.PlayerInput;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

/** Controls player movement, stamina, combat, animations, and damage reactions. */
public class Player extends Living implements Attacker {
    private static final float DEFAULT_SPEED = 250f;
    private static final int DEFAULT_MAX_HEALTH = 100;
    private static final float DEFAULT_WIDTH = 65f;
    private static final float DEFAULT_HEIGHT = 50f;

    private static final float SPRITE_HEIGHT = 78f;
    private static final float HURT_ANIMATION_DURATION = 0.5f;
    private static final float HURT_FRAME_COUNT = 4f;
    private static final float IDLE_FRAME_SECONDS = 0.24f;
    private static final int[] IDLE_RISE = {0, 1, 2, 1};

    private static final float MAX_STAMINA = 100f;
    private static final float STAMINA_DRAIN = 35f;
    private static final float STAMINA_REGEN = 22f;
    private static final float SPRINT_MULTIPLIER = 1.2f;

    private static final float ATTACK_COOLDOWN = 0.26f;
    private static final int ATTACK_DAMAGE = 15;
    private static final float ATTACK_KNOCKBACK = 500f;
    private static final float MOVE_EPSILON = 0.001f;

    private final CollisionManager collisionManager;
    private final PlayerInput input;
    private final CharacterVisualConfig visualConfig;
    private final StaminaComponent stamina;
    private final MeleeCombatComponent combat;

    private Animation<TextureRegion>[] idleAnimations;
    private Animation<TextureRegion>[] hurtAnimations;
    private Animation<TextureRegion>[][] attackAnimations;
    private Animation<TextureRegion> currentAttack;

    private float idleTime;
    private float hurtAnimationTime;
    private int nextAttack;

    /** Creates a player with the default input and visuals.
     * @param x initial x position
     * @param y initial y position
     * @param collisionManager movement and attack collision manager
     */
    public Player(float x, float y, CollisionManager collisionManager) {
        this(x, y, collisionManager, new LibGdxPlayerInput(), CharacterVisualConfig.akber(), true);
    }

    /** Creates a player with configurable input and visuals.
     * @param x initial x position
     * @param y initial y position
     * @param collisionManager movement and attack collision manager
     * @param input player input source
     * @param visualConfig character sprite settings
     * @param loadDefaultAkberAttacks whether to load the default attack sheets
     */
    protected Player(
        float x,
        float y,
        CollisionManager collisionManager,
        PlayerInput input,
        CharacterVisualConfig visualConfig,
        boolean loadDefaultAkberAttacks
    ) {
        super(new Vector2(x, y), DEFAULT_SPEED, DEFAULT_MAX_HEALTH, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        this.bounds.setSize(width * 0.4f, height * 0.24f);
        this.collisionManager = collisionManager;
        this.input = input;
        this.visualConfig = visualConfig;
        this.stamina = new StaminaComponent(MAX_STAMINA, STAMINA_DRAIN, STAMINA_REGEN, SPRINT_MULTIPLIER);
        this.combat = new MeleeCombatComponent(
            new AttackStats(ATTACK_COOLDOWN, ATTACK_DAMAGE, ATTACK_KNOCKBACK),
            collisionManager
        );

        initPixelWalk(visualConfig.walkSheetPath);
        initIdleSheet(visualConfig.idleSheetPath);
        initHurtSheet(visualConfig.hurtSheetPath);

        if (loadDefaultAkberAttacks) {
            this.attackAnimations = loadDirectionalAttackSheets("Akber_V/Akber_V_");
        }
    }

    @SuppressWarnings("unchecked")
    private Animation<TextureRegion>[][] loadDirectionalAttackSheets(String pathPrefix) {
        String[] directions = {"down", "left", "right", "up"};
        Animation<TextureRegion>[][] animations = (Animation<TextureRegion>[][]) new Animation<?>[directions.length][];

        for (int i = 0; i < directions.length; i++) {
            String path = pathPrefix + directions[i] + "_attacks.png";
            animations[i] = createSheetAnimations(loadPixelSheet(path), false);
            for (Animation<TextureRegion> anim : animations[i]) {
                anim.setPlayMode(Animation.PlayMode.NORMAL);
            }
        }
        return animations;
    }

    /** Loads idle animations if the sheet exists.
     * @param path idle sprite sheet path
     */
    protected void initIdleSheet(String path) {
        idleAnimations = null;
        if (!Gdx.files.internal(path).exists()) {
            return;
        }
        idleAnimations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> anim : idleAnimations) {
            anim.setFrameDuration(IDLE_FRAME_SECONDS);
        }
    }

    /** Initializes the hurt animations.
     * @param path hurt sprite sheet path
     */
    protected void initHurtSheet(String path) {
        hurtAnimations = loadHurtSheet(path);
    }

    /** Loads hurt animations if the sheet exists.
     * @param path hurt sprite sheet path
     * @return directional animations, or null if the asset is absent
     */
    protected Animation<TextureRegion>[] loadHurtSheet(String path) {
        if (!Gdx.files.internal(path).exists()) {
            return null;
        }
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> anim : animations) {
            anim.setFrameDuration(HURT_ANIMATION_DURATION / HURT_FRAME_COUNT);
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    /** Loads directional attacks for an alien sprite.
     * @param spritePath alien walking sheet path
     * @return directional attack animations
     */
    protected Animation<TextureRegion>[] loadAlienAttacks(String spritePath) {
        String attackPath = spritePath.replace(".png", "_attack.png");
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(attackPath), false);
        for (Animation<TextureRegion> anim : animations) {
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    /** Returns the player input source.
     * @return configured input handler
     */
    protected PlayerInput getInput() {
        return input;
    }

    /** Selects the current hurt frame.
     * @param animations directional hurt animations
     * @return hurt frame, or null when unavailable
     */
    protected TextureRegion hurtFrame(Animation<TextureRegion>[] animations) {
        if (hurtAnimationTime <= 0f || animations == null) {
            return null;
        }
        float elapsed = HURT_ANIMATION_DURATION - hurtAnimationTime;
        return animations[currentDirection.rowIndex()].getKeyFrame(elapsed, false);
    }

    /** Selects the current player hurt frame.
     * @return hurt frame, or null when unavailable
     */
    protected TextureRegion getHurtFrame() {
        return hurtFrame(hurtAnimations);
    }

    /** Returns elapsed idle animation time.
     * @return idle time in seconds
     */
    protected float getIdleTime() {
        return idleTime;
    }

    /** Selects the next attack animation.
     * @param direction sprite direction index
     * @return selected animation, or null if unavailable
     */
    protected Animation<TextureRegion> selectAttack(int direction) {
        if (attackAnimations == null) {
            return null;
        }
        Animation<TextureRegion> attack = attackAnimations[direction][nextAttack];
        nextAttack = (nextAttack + 1) % attackAnimations[direction].length;
        return attack;
    }

    /** Checks whether an attack animation is active.
     * @return true while attacking
     */
    public boolean isAttacking() {
        return currentAttack != null || combat.isAttacking();
    }

    /** Checks whether the current or latest swing is the 3-hit combo finisher.
     * @return true on the finisher hit
     */
    public boolean isFinisherAttack() {
        return combat.isFinisherAttack();
    }

    /** Cancels the current attack.
     */
    protected void cancelAttack() {
        currentAttack = null;
        combat.cancel();
    }

    /** Checks whether idle animation should advance.
     * @return true while stationary and not attacking or hurt
     */
    protected boolean shouldAnimateIdle() {
        return !isMoving && !isAttacking() && hurtTimer <= 0f;
    }

    /** Returns a fallback portrait frame for the HUD.
     * @return the first right-facing walking frame
     */
    public TextureRegion getHudPortrait() {
        return walkRight.getKeyFrame(0f, false);
    }

    /** Returns the HUD portrait asset path.
     * @return internal portrait path
     */
    public String getHudPortraitPath() {
        return visualConfig.portraitPath;
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        TextureRegion hurt = getHurtFrame();
        if (hurt != null) {
            return hurt;
        }
        if (currentAttack != null) {
            Object[] frames = currentAttack.getKeyFrames();
            int index = Math.min(combat.getFrameIndex(), frames.length - 1);
            return (TextureRegion) frames[index];
        }
        if (!isMoving && idleAnimations != null) {
            return idleAnimations[currentDirection.rowIndex()].getKeyFrame(idleTime, true);
        }
        return super.getCurrentFrame();
    }

    /** Updates attack input, animation progression, lunge, and hit detection.
     * @param delta elapsed time in seconds
     * @param targets potential attack targets
     * @return true if at least one target took damage
     */
    public boolean updateCombat(float delta, List<? extends Living> targets) {
        return handleAttackInput(input.isAttackJustPressed(), delta, targets);
    }

    /** Handles an explicit attack press along with active attack progression.
     * @param pressed true when attack was just pressed
     * @param delta elapsed time in seconds
     * @param targets potential attack targets
     * @return true if at least one target took damage
     */
    public boolean handleAttackInput(boolean pressed, float delta, List<? extends Living> targets) {
        combat.queueAttack(pressed);
        if (!combat.isAttacking()) {
            if (!canAttack() || !combat.consumeBufferedAttack()) {
                return false;
            }

            currentAttack = selectAttack(currentDirection.rowIndex());
            if (currentAttack == null) {
                return combat.triggerImmediate(this, targets);
            }
            stopAnimation();
            combat.startAttack(this, targets);
            return false;
        }

        boolean hit = combat.updateAttack(this, delta, targets);
        if (!combat.isAttacking()) {
            currentAttack = null;
        }
        return hit;
    }

    @Override
    public void takeDamage(int damage) {
        int previousHealth = health;
        super.takeDamage(damage);
        if (health < previousHealth) {
            cancelAttack();
            hurtAnimationTime = HURT_ANIMATION_DURATION;
        }
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteWidth = SPRITE_HEIGHT * frame.getRegionWidth() / frame.getRegionHeight();
        float spriteHeight = SPRITE_HEIGHT;
        float drawY = position.y;

        if (currentAttack != null) {
            float scale = getAttackScale();
            spriteWidth *= scale;
            spriteHeight *= scale;
            drawY += getAttackYOffset();
        } else if (getHurtFrame() == null && !isMoving && idleAnimations != null) {
            float scale = getIdleScale();
            spriteWidth *= scale;
            spriteHeight *= scale;
            drawY += getIdleYOffset();
        } else if (shouldAnimateIdle() && idleAnimations == null) {
            int idleFrame = (int) (idleTime / IDLE_FRAME_SECONDS) % IDLE_RISE.length;
            spriteHeight += IDLE_RISE[idleFrame];
        }

        float spriteX = position.x + (width - spriteWidth) / 2f;
        batch.draw(frame, spriteX, drawY, spriteWidth, spriteHeight);
    }

    @Override
    protected void updateCombatEffects(float delta) {
        super.updateCombatEffects(delta);
        hurtAnimationTime = Math.max(0f, hurtAnimationTime - delta);
        updateKnockback(delta, collisionManager);
        combat.updateCooldown(delta);

        if (shouldAnimateIdle()) {
            idleTime = (idleTime + delta) % (IDLE_FRAME_SECONDS * IDLE_RISE.length);
        } else {
            idleTime = 0f;
        }
    }

    @Override
    public boolean canAttack() {
        return combat.canAttack(this, hurtTimer > 0f);
    }

    @Override
    public boolean attack(List<? extends Living> targets) {
        return canAttack() && combat.performHit(this, targets);
    }

    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        if (combat.isAttacking()) {
            return;
        }

        handleMovement(delta);
        updateBounds();
    }

    private void handleMovement(float delta) {
        float startX = position.x;
        float startY = position.y;
        float moveX = input.getMoveX();
        float moveY = input.getMoveY();

        if (moveX < 0f) currentDirection = Direction.LEFT;
        else if (moveX > 0f) currentDirection = Direction.RIGHT;
        if (moveY > 0f) currentDirection = Direction.UP;
        else if (moveY < 0f) currentDirection = Direction.DOWN;

        boolean hasInput = (moveX != 0f || moveY != 0f);
        stamina.update(delta, hasInput, input.isSprintHeld());

        if (moveX != 0f && moveY != 0f) {
            float length = (float) Math.hypot(moveX, moveY);
            moveX /= length;
            moveY /= length;
        }

        float currentSpeed = speed * stamina.speedMultiplier();
        if (moveX != 0f) {
            collisionManager.move(this, moveX * currentSpeed * delta, 0f);
        }
        if (moveY != 0f) {
            collisionManager.move(this, 0f, moveY * currentSpeed * delta);
        }

        updateFacingFromDelta(position.x - startX, position.y - startY);

        float distance = Vector2.dst(startX, startY, position.x, position.y);
        isMoving = distance > MOVE_EPSILON;
        stateTime = isMoving ? stateTime + distance / speed : 0f;
    }

    private void updateFacingFromDelta(float dx, float dy) {
        if (Math.abs(dx) > MOVE_EPSILON && Math.abs(dy) <= MOVE_EPSILON) {
            currentDirection = dx < 0f ? Direction.LEFT : Direction.RIGHT;
        } else if (Math.abs(dy) > MOVE_EPSILON && Math.abs(dx) <= MOVE_EPSILON) {
            currentDirection = dy < 0f ? Direction.DOWN : Direction.UP;
        }
    }

    /** Sets the attack swing callback.
     * @param onSwing callback, or null to clear it
     */
    public void setOnSwing(Runnable onSwing) {
        combat.setOnSwing(onSwing);
    }

    /** Returns current sprint stamina.
     * @return remaining stamina
     */
    public float getStamina() {
        return stamina.getStamina();
    }

    /** Returns the maximum sprint stamina.
     * @return maximum stamina
     */
    public float getMaxStamina() {
        return stamina.getMaxStamina();
    }

    /** Checks whether the player is currently sprinting.
     * @return true while sprinting
     */
    public boolean isSprinting() {
        return stamina.isSprinting();
    }

    /** Returns the idle sprite scale.
     * @return idle scale
     */
    protected float getIdleScale() {
        return visualConfig.idleScale;
    }

    /** Returns the idle sprite vertical offset.
     * @return idle offset in world units
     */
    protected float getIdleYOffset() {
        return visualConfig.idleYOffset;
    }

    /** Returns the attack sprite scale.
     * @return attack scale
     */
    protected float getAttackScale() {
        return visualConfig.attackScale;
    }

    /** Returns the attack sprite vertical offset.
     * @return attack offset in world units
     */
    protected float getAttackYOffset() {
        return visualConfig.attackYOffset;
    }
}
