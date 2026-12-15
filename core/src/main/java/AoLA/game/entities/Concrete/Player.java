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

/** Player movement, combat and animation shared by playable forms.
 */
public class Player extends Living implements Attacker {
    private static final float ATTACK_RANGE = 200f;
    private final Rectangle attackHitbox = new Rectangle();
    private final AttackStats attackStats = new AttackStats(0.35f, 8, 500f);
    private static final int[] IDLE_RISE = {0, 1, 2, 1};
    private static final float IDLE_FRAME_SECONDS = 0.24f;
    private float idleTime;
    private Animation<TextureRegion>[] idleAnimations;
    private Animation<TextureRegion>[] hurtAnimations;
    private static final float HURT_ANIMATION_DURATION = 0.5f;
    private float hurtAnimationTime;
    private static final float SPRITE_HEIGHT = 78f;
    private final CollisionManager collisionManager;
    private final Animation<TextureRegion>[][] attackAnimations;
    private Animation<TextureRegion> currentAttack;
    private float attackTime;
    private int nextAttack;
    private boolean impactProcessed;
    /** Creates a player instance.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     */
    public Player(float x, float y, CollisionManager collisionManager) {
        this(x, y, collisionManager, true);
    }

    /** Creates a player instance.
     * @param x world x-coordinate
     * @param y world y-coordinate
     * @param collisionManager collision and movement manager
     * @param useAkberAttacks whether to load the player attack animations
     */
    protected Player(float x, float y, CollisionManager collisionManager, boolean useAkberAttacks) {
        super(new Vector2(x, y), 250f, 100, 65f, 50f);
        this.collisionManager = collisionManager;
        initPixelWalk("Akber_V/Akber_V.png");
        initIdleSheet("Akber_V/Akber_V_idle.png");
        initHurtSheet("Akber_V/Akber_V_hurt.png");
        attackAnimations = useAkberAttacks ? loadAttacks() : null;
    }

    @SuppressWarnings("unchecked")
    private Animation<TextureRegion>[][] loadAttacks() {
        String[] directions = {"down", "left", "right", "up"};
        Animation<TextureRegion>[][] animations = (Animation<TextureRegion>[][]) new Animation<?>[directions.length][];
        for (int i = 0; i < directions.length; i++) {
            animations[i] = createSheetAnimations(
                loadPixelSheet("Akber_V/Akber_V_" + directions[i] + "_attacks.png"), false);
            for (Animation<TextureRegion> animation : animations[i]) {
                animation.setPlayMode(Animation.PlayMode.NORMAL);
            }
        }
        return animations;
    }

    /** Loads a four-direction idle sheet when one is available.
     * @param path internal path to the 4x4 idle sprite sheet
     */
    protected void initIdleSheet(String path) {
        idleAnimations = null;
        if (!Gdx.files.internal(path).exists()) return;
        idleAnimations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> animation : idleAnimations) animation.setFrameDuration(IDLE_FRAME_SECONDS);
    }

    /** Loads four directional hurt animations if their sprite sheet exists.
     * @param path internal path of the four-by-four hurt sheet
     */
    protected void initHurtSheet(String path) {
        hurtAnimations = loadHurtSheet(path);
    }

    /** Loads a non-looping hurt animation set, or returns null when unavailable.
     * @param path internal asset path
     * @return animations in down, left, right, up order, or null
     */
    protected Animation<TextureRegion>[] loadHurtSheet(String path) {
        if (!Gdx.files.internal(path).exists()) return null;
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(path), false);
        for (Animation<TextureRegion> animation : animations) {
            animation.setFrameDuration(HURT_ANIMATION_DURATION / 4f);
            animation.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    /** Selects the hurt frame for the current direction and elapsed reaction time.
     * @param animations directional hurt animations, or null
     * @return current hurt frame, or null when no reaction is active
     */
    protected TextureRegion hurtFrame(Animation<TextureRegion>[] animations) {
        if (hurtAnimationTime <= 0f || animations == null) return null;
        return animations[getIdleDirection()].getKeyFrame(HURT_ANIMATION_DURATION - hurtAnimationTime, false);
    }

    /** Gets the player hurt frame.
     * @return current hurt frame, or null when no reaction is active
     */
    protected TextureRegion getHurtFrame() { return hurtFrame(hurtAnimations); }

    /** Gets the idle animation time.
     * @return elapsed time for the current idle cycle
     */
    protected float getIdleTime() { return idleTime; }

    /** Returns the row index used by directional sprite sheets.
     * @return down, left, right or up row index
     */
    protected int getIdleDirection() {
        switch (currentDirection) {
            case LEFT: return 1;
            case RIGHT: return 2;
            case UP: return 3;
            default: return 0;
        }
    }

    /** Load alien attacks.
     * @param spritePath sprite sheet asset path
     * @return directional attack animations
     */
    protected Animation<TextureRegion>[] loadAlienAttacks(String spritePath) {
        String attackPath = spritePath.substring(0, spritePath.lastIndexOf('.')) + "_attack.png";
        Animation<TextureRegion>[] animations = createSheetAnimations(loadPixelSheet(attackPath), false);
        for (Animation<TextureRegion> animation : animations) {
            animation.setPlayMode(Animation.PlayMode.NORMAL);
        }
        return animations;
    }

    /** Select attack.
     * @param direction facing direction
     * @return selected attack animation, or null when unavailable
     */
    protected Animation<TextureRegion> selectAttack(int direction) {
        if (attackAnimations == null) {
            return null;
        }
        Animation<TextureRegion> attack = attackAnimations[direction][nextAttack];
        nextAttack = (nextAttack + 1) % attackAnimations[direction].length;
        return attack;
    }

    /** Checks whether attacking.
     * @return true while an attack animation is active
     */
    protected boolean isAttacking() {
        return currentAttack != null;
    }

    /** Cancel attack.
     */
    protected void cancelAttack() {
        currentAttack = null;
    }

    /** Returns a sprite frame for the HUD portrait.
     * @return hud portrait
     */
    public TextureRegion getHudPortrait() {
        return walkRight.getKeyFrame(0f, false);
    }
    /** Returns the separately drawn HUD portrait for this player.
     * @return internal texture path
     */
    public String getHudPortraitPath() {
        return "hud/portraits/Akber_V.png";
    }

    @Override
    protected TextureRegion getCurrentFrame() {
        TextureRegion hurtFrame = getHurtFrame();
        if (hurtFrame != null) return hurtFrame;
        if (currentAttack != null) return currentAttack.getKeyFrame(attackTime);
        if (!isMoving && idleAnimations != null) return idleAnimations[getIdleDirection()].getKeyFrame(idleTime, true);
        return super.getCurrentFrame();
    }

    /** Processes attack input and applies damage when the attack reaches its hit frame.
     * @param pressed whether the attack input was pressed
     * @param delta elapsed time in seconds
     * @param targets potential attack targets
     * @return true if damage was applied during this update
     */
    public boolean handleAttackInput(boolean pressed, float delta, List<? extends Living> targets) {
        if (currentAttack == null) {
            if (!pressed || !canAttack()) {
                return false;
            }
            int direction;
            switch (currentDirection) {
                case LEFT:
                    direction = 1;
                    break;
                case RIGHT:
                    direction = 2;
                    break;
                case UP:
                    direction = 3;
                    break;
                default:
                    direction = 0;
            }
            currentAttack = selectAttack(direction);
            if (currentAttack == null) {
                return attack(targets);
            }
            attackTime = 0f;
            impactProcessed = false;
            stopAnimation();
            return false;
        }

        attackTime += delta;
        boolean hit = false;
        if (!impactProcessed && currentAttack.getKeyFrameIndex(attackTime) >= 3) {
            impactProcessed = true;
            hit = attack(targets);
        }
        if (currentAttack.isAnimationFinished(attackTime)) {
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
    /** Should animate idle.
     * @return true if the player is idle and can animate
     */
    protected boolean shouldAnimateIdle() {
        return !isMoving && !isAttacking() && hurtTimer <= 0f;
    }

    @Override
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        float spriteWidth = SPRITE_HEIGHT * frame.getRegionWidth() / frame.getRegionHeight();
        float spriteX = position.x + (width - spriteWidth) / 2f;
        int idleFrame = (int) (idleTime / IDLE_FRAME_SECONDS) % IDLE_RISE.length;
        float spriteHeight = SPRITE_HEIGHT + (shouldAnimateIdle() && idleAnimations == null ? IDLE_RISE[idleFrame] : 0);
        batch.draw(frame, spriteX, position.y, spriteWidth, spriteHeight);
    }
    @Override
    protected void updateCombatEffects(float delta) {
        super.updateCombatEffects(delta);
        hurtAnimationTime = Math.max(0f, hurtAnimationTime - delta);
        updateKnockback(delta, collisionManager);
        idleTime = shouldAnimateIdle()
            ? (idleTime + delta) % (IDLE_FRAME_SECONDS * IDLE_RISE.length) : 0f;
        attackStats.update(delta);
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
        float startX = position.x;
        float startY = position.y;
        float moveX = 0f;
        float moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveX -= 1f;
            currentDirection = Direction.LEFT;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveX += 1f;
            currentDirection = Direction.RIGHT;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            moveY += 1f;
            currentDirection = Direction.UP;
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            moveY -= 1f;
            currentDirection = Direction.DOWN;
        }
        collisionManager.move(this, moveX * speed * delta, moveY * speed * delta);
        float actualX = position.x - startX;
        float actualY = position.y - startY;
        if (Math.abs(actualX) > 0.001f && Math.abs(actualY) <= 0.001f) {
            currentDirection = actualX < 0f ? Direction.LEFT : Direction.RIGHT;
        } else if (Math.abs(actualY) > 0.001f && Math.abs(actualX) <= 0.001f) {
            currentDirection = actualY < 0f ? Direction.DOWN : Direction.UP;
        }
        float distance = Vector2.dst(startX, startY, position.x, position.y);
        isMoving = distance > 0.001f;
        if (isMoving) {
            stateTime += distance / speed;
        } else {
            stateTime = 0f;
        }
        updateBounds();
        collisionManager.collectKeys(this);
    }
}
