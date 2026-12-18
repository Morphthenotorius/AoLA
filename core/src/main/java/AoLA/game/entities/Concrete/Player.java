package AoLA.game.entities.Concrete;

import AoLA.game.Enums.Direction;
import AoLA.game.Utilities.AttackStats;
import AoLA.game.entities.Abstract.Attacker;
import AoLA.game.entities.Abstract.Living;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

/** Controls player movement, stamina, attacks, animations and damage reactions. */
public class Player extends Living implements Attacker {
    private static final float ATTACK_RANGE = 28f;
    private static final float SPRITE_HEIGHT = 78f;
    private static final float ATTACK_SPRITE_SCALE = 0.92f;
    private static final float ATTACK_Y_OFFSET = 4f;
    private static final float HURT_ANIMATION_DURATION = 0.5f;
    private static final float IDLE_FRAME_SECONDS = 0.24f;
    private static final int[] IDLE_RISE = {0, 1, 2, 1};

    private static final float SPRINT_MULTIPLIER = 1.4f;
    private static final float MAX_STAMINA = 100f;
    private static final float STAMINA_DRAIN = 35f;
    private static final float STAMINA_REGEN = 22f;
    private static final float PUNCH_DURATION = 0.24f;
    private static final float PUNCH_LUNGE_SPEED = 140f;

    private final AttackStats attackStats = new AttackStats(0.26f, 15, 500f);
    private final CollisionManager collisionManager;
    private final Rectangle attackHitbox = new Rectangle();

    private Runnable onSwing;
    private Animation<TextureRegion>[] idleAnimations;
    private Animation<TextureRegion>[] hurtAnimations;
    private final Animation<TextureRegion>[][] attackAnimations;
    private Animation<TextureRegion> currentAttack;

    private float idleTime;
    private float hurtAnimationTime;
    private float attackTime;
    private int nextAttack;
    private boolean impactProcessed;

    private float stamina = MAX_STAMINA;
    private boolean sprinting;
    private boolean exhausted;

    public Player(float x, float y, CollisionManager collisionManager) {
        this(x, y, collisionManager, true);
    }

    protected Player(float x, float y, CollisionManager collisionManager, boolean useAkberAttacks) {
        super(new Vector2(x, y), 250f, 100, 65f, 50f);
        this.collisionManager = collisionManager;
        initPixelWalk("Akber_V/Akber_V.png");
        initIdleSheet("Akber_V/Akber_V_idle.png");
        initHurtSheet("Akber_V/Akber_V_hurt.png");

        if (useAkberAttacks) {
            this.attackAnimations = loadAttacks();
        } else {
            this.attackAnimations = null;
        }
    }

    @SuppressWarnings("unchecked")
    private Animation<TextureRegion>[][] loadAttacks() {
        String[] directions = {"down", "left", "right", "up"};
        Animation<TextureRegion>[][] animations = (Animation<TextureRegion>[][]) new Animation<?>[directions.length][];

        for (int i = 0; i < directions.length; i++) {
            String path = "Akber_V/Akber_V_" + directions[i] + "_attacks.png";
            animations[i] = createSheetAnimations(loadPixelSheet(path), false);
            for (Animation<TextureRegion> anim : animations[i]) {
                anim.setPlayMode(Animation.PlayMode.NORMAL);
            }
        }
        return animations;
    }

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

    protected void initHurtSheet(String path) {
        hurtAnimations = loadHurtSheet(path);
    }

    protected Animation<TextureRegion>[] loadHurtSheet(String path) {
        if (!Gdx.files.internal(path).exists()) {
            return null;
        }
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> anim : animations) {
            anim.setFrameDuration(HURT_ANIMATION_DURATION / 4f);
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    protected Animation<TextureRegion>[] loadAlienAttacks(String spritePath) {
        String attackPath = spritePath.replace(".png", "_attack.png");
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(attackPath), false);
        for (Animation<TextureRegion> anim : animations) {
            anim.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    protected TextureRegion hurtFrame(Animation<TextureRegion>[] animations) {
        if (hurtAnimationTime <= 0f || animations == null) {
            return null;
        }
        float elapsed = HURT_ANIMATION_DURATION - hurtAnimationTime;
        return animations[getIdleDirection()].getKeyFrame(elapsed, false);
    }

    protected TextureRegion getHurtFrame() {
        return hurtFrame(hurtAnimations);
    }

    protected float getIdleTime() {
        return idleTime;
    }

    protected int getIdleDirection() {
        switch (currentDirection) {
            case LEFT:  return 1;
            case RIGHT: return 2;
            case UP:    return 3;
            default:    return 0;
        }
    }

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
        return currentAttack != null;
    }

    protected void cancelAttack() {
        currentAttack = null;
    }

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
        return "hud/portraits/Akber_V.png";
    }

    private int getPunchFrameIndex() {
        if (attackTime < 0.04f) {
            return 0;
        } else if (attackTime < 0.08f) {
            return 1;
        } else if (attackTime < 0.17f) {
            return 2;
        } else {
            return 3;
        }
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        TextureRegion hurt = getHurtFrame();
        if (hurt != null) {
            return hurt;
        }
        if (currentAttack != null) {
            Object[] frames = currentAttack.getKeyFrames();
            int index = Math.min(getPunchFrameIndex(), frames.length - 1);
            return (TextureRegion) frames[index];
        }
        if (!isMoving && idleAnimations != null) {
            return idleAnimations[getIdleDirection()].getKeyFrame(idleTime, true);
        }
        return super.getCurrentFrame();
    }

    public boolean handleAttackInput(boolean pressed, float delta, List<? extends Living> targets) {
        if (currentAttack == null) {
            if (!pressed || !canAttack()) {
                return false;
            }

            currentAttack = selectAttack(getIdleDirection());
            if (currentAttack == null) {
                if (onSwing != null) {
                    onSwing.run();
                }
                return attack(targets);
            }
            attackTime = 0f;
            impactProcessed = false;
            stopAnimation();
            return false;
        }

        attackTime += delta;

        if (attackTime >= 0.03f && attackTime <= 0.11f) {
            float lungeStep = PUNCH_LUNGE_SPEED * delta;
            if (currentDirection == Direction.RIGHT) {
                collisionManager.move(this, lungeStep, 0f);
            } else if (currentDirection == Direction.LEFT) {
                collisionManager.move(this, -lungeStep, 0f);
            } else if (currentDirection == Direction.UP) {
                collisionManager.move(this, 0f, lungeStep);
            } else if (currentDirection == Direction.DOWN) {
                collisionManager.move(this, 0f, -lungeStep);
            }
            updateBounds();
        }

        boolean hit = false;
        if (!impactProcessed && attackTime >= 0.08f) {
            impactProcessed = true;
            if (onSwing != null) {
                onSwing.run();
            }
            hit = attack(targets);
        }

        if (attackTime >= PUNCH_DURATION) {
            currentAttack = null;
        }
        return hit;
    }

    @Override
    public void takeDamage(int damage) {
        int previousHealth = health;
        super.takeDamage(damage);
        if (health < previousHealth) {
            currentAttack = null;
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
        } else if (shouldAnimateIdle() && idleAnimations != null && getHurtFrame() == null) {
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
        attackStats.update(delta);

        if (shouldAnimateIdle()) {
            idleTime = (idleTime + delta) % (IDLE_FRAME_SECONDS * IDLE_RISE.length);
        } else {
            idleTime = 0f;
        }
    }

    @Override
    public boolean canAttack() {
        return isAlive() && hurtTimer <= 0f && attackStats.isReady();
    }

    @Override
    public boolean attack(List<? extends Living> targets) {
        if (!canAttack()) {
            return false;
        }
        attackStats.resetTimer();

        Rectangle bounds = getBounds();
        switch (currentDirection) {
            case RIGHT:
                attackHitbox.set(bounds.x, bounds.y, bounds.width + ATTACK_RANGE, bounds.height);
                break;
            case LEFT:
                attackHitbox.set(bounds.x - ATTACK_RANGE, bounds.y, bounds.width + ATTACK_RANGE, bounds.height);
                break;
            case UP:
                attackHitbox.set(bounds.x, bounds.y, bounds.width, bounds.height + ATTACK_RANGE);
                break;
            case DOWN:
                attackHitbox.set(bounds.x, bounds.y - ATTACK_RANGE, bounds.width, bounds.height + ATTACK_RANGE);
                break;
        }

        boolean hit = false;
        for (Living target : targets) {
            if (target != this && target.isAlive() && target.getBounds().overlaps(attackHitbox)
                && collisionManager.canReachWithAttack(this, target)) {
                int oldHealth = target.getHealth();

                target.takeDamage(attackStats.getDamage());

                if (target.getHealth() < oldHealth) {
                    target.applyKnockback(position, attackStats.getKnockbackForce());
                    hit = true;
                }
            }
        }
        return hit;
    }

    @Override
    public void update(float delta) {
        updateCombatEffects(delta);
        if (currentAttack != null) {
            collisionManager.collectKeys(this);
            return;
        }

        handleMovement(delta);
        updateBounds();
        collisionManager.collectKeys(this);
    }

    private void handleMovement(float delta) {
        float startX = position.x;
        float startY = position.y;
        float moveX = 0f;
        float moveY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveX -= 1f;
            currentDirection = Direction.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveX += 1f;
            currentDirection = Direction.RIGHT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            moveY += 1f;
            currentDirection = Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            moveY -= 1f;
            currentDirection = Direction.DOWN;
        }

        boolean hasInput = (moveX != 0f || moveY != 0f);
        updateSprint(delta, hasInput);

        if (moveX != 0f && moveY != 0f) {
            float diagonal = 0.70710678f;
            moveX *= diagonal;
            moveY *= diagonal;
        }

        float currentSpeed;
        if (sprinting) {
            currentSpeed = speed * SPRINT_MULTIPLIER;
        } else {
            currentSpeed = speed;
        }

        if (moveX != 0f) {
            collisionManager.move(this, moveX * currentSpeed * delta, 0f);
        }
        if (moveY != 0f) {
            collisionManager.move(this, 0f, moveY * currentSpeed * delta);
        }

        float actualX = position.x - startX;
        float actualY = position.y - startY;
        if (Math.abs(actualX) > 0.001f && Math.abs(actualY) <= 0.001f) {
            if (actualX < 0f) {
                currentDirection = Direction.LEFT;
            } else {
                currentDirection = Direction.RIGHT;
            }
        } else if (Math.abs(actualY) > 0.001f && Math.abs(actualX) <= 0.001f) {
            if (actualY < 0f) {
                currentDirection = Direction.DOWN;
            } else {
                currentDirection = Direction.UP;
            }
        }

        float distance = Vector2.dst(startX, startY, position.x, position.y);
        isMoving = distance > 0.001f;
        if (isMoving) {
            stateTime += distance / speed;
        } else {
            stateTime = 0f;
        }
    }

    private void updateSprint(float delta, boolean hasInput) {
        boolean shiftHeld = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);

        if (hasInput && shiftHeld && !exhausted && stamina > 0f) {
            sprinting = true;
            stamina = Math.max(0f, stamina - STAMINA_DRAIN * delta);
            if (stamina == 0f) {
                exhausted = true;
                sprinting = false;
            }
        } else {
            sprinting = false;
            stamina = Math.min(MAX_STAMINA, stamina + STAMINA_REGEN * delta);
            if (exhausted && stamina >= MAX_STAMINA * 0.3f) {
                exhausted = false;
            }
        }
    }

    public void setOnSwing(Runnable onSwing) {
        this.onSwing = onSwing;
    }

    /** Returns current sprint stamina.
     * @return remaining stamina
     */
    public float getStamina() {
        return stamina;
    }

    /** Returns the maximum sprint stamina.
     * @return maximum stamina
     */
    public float getMaxStamina() {
        return MAX_STAMINA;
    }

    /** Checks whether the player is currently sprinting.
     * @return true while sprinting
     */
    public boolean isSprinting() {
        return sprinting;
    }

    /** Matches the visible size of each idle sheet to its walking sheet.
     * @return idle sprite scale
     */
    protected float getIdleScale() {
        String portrait = getHudPortraitPath();
        if (portrait.contains("Embercore")) return 1.14f;
        if (portrait.contains("Howlstrike") || portrait.contains("Rushclaw")) return 1.10f;
        if (portrait.contains("Fangrage")) return 1.04f;
        return 1.06f;
    }

    /** Keeps the feet aligned when the idle sprite is scaled.
     * @return vertical offset in world units
     */
    protected float getIdleYOffset() {
        String portrait = getHudPortraitPath();
        if (portrait.contains("Embercore")) return -7f;
        if (portrait.contains("Howlstrike")) return -6f;
        if (portrait.contains("Rushclaw")) return -5f;
        return -3f;
    }

    /** Matches attack sprites to the visible size of each walking sprite.
     * @return attack sprite scale
     */
    protected float getAttackScale() {
        String portrait = getHudPortraitPath();
        if (portrait.contains("Embercore")) return 1.14f;
        if (portrait.contains("Rushclaw")) return 1.12f;
        if (portrait.contains("AlphaAlien")) return 1.06f;
        if (portrait.contains("Fangrage") || portrait.contains("Howlstrike")) return 1.04f;
        return ATTACK_SPRITE_SCALE;
    }

    /** Aligns the attack sprite with the character's walking position.
     * @return vertical offset in world units
     */
    protected float getAttackYOffset() {
        String portrait = getHudPortraitPath();
        if (portrait.contains("Embercore")) return -6f;
        if (portrait.contains("Rushclaw")) return -5f;
        if (portrait.contains("AlphaAlien") || portrait.contains("Fangrage")
            || portrait.contains("Howlstrike")) return -3f;
        return ATTACK_Y_OFFSET;
    }
}
