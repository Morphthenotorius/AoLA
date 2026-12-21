package AoLA.game.entities.Abstract;

import AoLA.game.Enums.Direction;
import AoLA.game.Utilities.SpriteSheetLoader;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Base class for all movable entities with health, collision bounds, and directional animations.
 *
 * @author Mahammad
 */
public abstract class Living {
    private static final float DEFAULT_HURT_DURATION = 0.12f;

    /** World-space position. */
    protected Vector2 position;
    /** Movement speed in world units per second. */
    protected float speed;
    /** Current health. */
    protected int health;
    /** Maximum health. */
    protected int maxHealth;
    /** Entity width in world units. */
    protected float width;
    /** Entity height in world units. */
    protected float height;

    /** Remaining damage-reaction time in seconds. */
    protected float hurtTimer = 0f;
    /** Collision rectangle at the entity feet. */
    protected Rectangle bounds;
    /** Current facing direction. */
    protected Direction currentDirection = Direction.DOWN;
    /** Whether the entity is moving. */
    protected boolean isMoving = false;
    /** Elapsed animation time in seconds. */
    protected float stateTime = 0f;

    /** Textures owned by this entity and disposed with it. */
    protected final Array<Texture> loadedTextures = new Array<>();
    /** Reusable movement-direction vector. */
    protected final Vector2 tempDirection = new Vector2();
    private final Vector2 knockbackVelocity = new Vector2();

    /** Down-facing walking animation. */
    protected Animation<TextureRegion> walkDown;
    /** Up-facing walking animation. */
    protected Animation<TextureRegion> walkUp;
    /** Left-facing walking animation. */
    protected Animation<TextureRegion> walkLeft;
    /** Right-facing walking animation. */
    protected Animation<TextureRegion> walkRight;

    /** Down-facing idle animation. */
    protected Animation<TextureRegion> idleDown;
    /** Up-facing idle animation. */
    protected Animation<TextureRegion> idleUp;
    /** Left-facing idle animation. */
    protected Animation<TextureRegion> idleLeft;
    /** Right-facing idle animation. */
    protected Animation<TextureRegion> idleRight;

    /** Creates an entity and initializes its collision bounds.
     * @param position initial world position
     * @param speed movement speed
     * @param maxHealth maximum and initial health
     * @param width entity width
     * @param height entity height
     */
    protected Living(Vector2 position, float speed, int maxHealth, float width, float height) {
        this.position = new Vector2(position);
        this.speed = speed;
        this.health = maxHealth;
        this.maxHealth = maxHealth;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(0f, 0f, width * 0.6f, height * 0.35f);
        updateBounds();
    }

    /** Updates the entity.
     * @param delta elapsed time in seconds
     */
    public abstract void update(float delta);

    // ==================== ANIMATION LOADING ====================

    /** Loads one directional animation and tracks its textures.
     * @param folderPath asset folder
     * @param prefix frame filename prefix
     * @param frameCount number of frames
     * @param frameDuration seconds per frame
     * @return loaded animation
     */
    protected Animation<TextureRegion> loadDirectionalAnimation(
        String folderPath,
        String prefix,
        int frameCount,
        float frameDuration
    ) {
        return SpriteSheetLoader.loadDirectionalAnimation(
            folderPath,
            prefix,
            frameCount,
            frameDuration,
            loadedTextures
        );
    }

    /** Loads directional idle and walking animations.
     * @param basePath animation asset folder
     * @param frameCount number of frames
     * @param frameDuration seconds per frame
     */
    protected void initDirectionalAnimations(String basePath, int frameCount, float frameDuration) {
        idleDown = loadDirectionalAnimation(basePath + "/idle", "idle_down", frameCount, frameDuration);
        idleUp = loadDirectionalAnimation(basePath + "/idle", "idle_up", frameCount, frameDuration);
        idleLeft = loadDirectionalAnimation(basePath + "/idle", "idle_left", frameCount, frameDuration);
        idleRight = loadDirectionalAnimation(basePath + "/idle", "idle_right", frameCount, frameDuration);

        walkDown = loadDirectionalAnimation(basePath + "/walk", "walk_down", frameCount, frameDuration);
        walkUp = loadDirectionalAnimation(basePath + "/walk", "walk_up", frameCount, frameDuration);
        walkLeft = loadDirectionalAnimation(basePath + "/walk", "walk_left", frameCount, frameDuration);
        walkRight = loadDirectionalAnimation(basePath + "/walk", "walk_right", frameCount, frameDuration);
    }

    /** Loads a sprite sheet and tracks its texture.
     * @param path internal asset path
     * @return the loaded texture
     */
    protected Texture loadPixelSheet(String path) {
        return SpriteSheetLoader.loadPixelSheet(path, loadedTextures);
    }

    /** Initializes walking and fallback idle animations from a sheet.
     * @param path internal sprite sheet path
     */
    protected void initPixelWalk(String path) {
        Texture sheet = loadPixelSheet(path);
        Animation<TextureRegion>[] animations = createSheetAnimations(sheet, false);

        walkDown = animations[0];
        walkLeft = animations[1];
        walkRight = animations[2];
        walkUp = animations[3];

        idleDown = new Animation<>(0.14f, walkDown.getKeyFrame(0f));
        idleLeft = new Animation<>(0.14f, walkLeft.getKeyFrame(0f));
        idleRight = new Animation<>(0.14f, walkRight.getKeyFrame(0f));
        idleUp = new Animation<>(0.14f, walkUp.getKeyFrame(0f));
    }

    /** Splits a sheet into directional animations.
     * @param sheet source texture
     * @param flip whether frames are flipped horizontally
     * @return directional animations
     */
    protected Animation<TextureRegion>[] createSheetAnimations(Texture sheet, boolean flip) {
        return SpriteSheetLoader.createSheetAnimations(sheet, flip);
    }

    /** Loads walking animations from directional folders.
     * @param downPath down-facing frames
     * @param upPath up-facing frames
     * @param leftPath left-facing frames
     * @param rightPath right-facing frames
     * @param frameCount frames per direction
     * @param frameDuration seconds per frame
     */
    protected void initAnimations(
        String downPath,
        String upPath,
        String leftPath,
        String rightPath,
        int frameCount,
        float frameDuration
    ) {
        walkDown = loadAnimation(downPath, frameCount, frameDuration);
        walkUp = loadAnimation(upPath, frameCount, frameDuration);
        walkLeft = loadAnimation(leftPath, frameCount, frameDuration);
        walkRight = loadAnimation(rightPath, frameCount, frameDuration);
    }

    /** Loads animation frames from a folder.
     * @param folderPath frame folder
     * @param frameCount number of frames
     * @param frameDuration seconds per frame
     * @return the loaded animation
     */
    protected Animation<TextureRegion> loadAnimation(String folderPath, int frameCount, float frameDuration) {
        return SpriteSheetLoader.loadAnimation(folderPath, frameCount, frameDuration, loadedTextures);
    }

    // ==================== RENDERING & FRAMES ====================

    /** Draws the current frame and temporary damage tint.
     * @param batch active sprite batch
     */
    public void render(SpriteBatch batch) {
        boolean tinted = applyTint(batch);
        drawFrame(batch, getCurrentFrame());
        if (tinted) {
            batch.setColor(Color.WHITE);
        }
    }

    /** Applies a damage tint when the entity is hurt.
     * @param batch active sprite batch
     * @return true if a tint was applied
     */
    protected boolean applyTint(SpriteBatch batch) {
        if (hurtTimer > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
            return true;
        }
        return false;
    }

    /** Draws one frame at the entity position.
     * @param batch active sprite batch
     * @param frame frame to draw
     */
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(frame, position.x, position.y, width, height);
    }

    /** Selects a frame for the current movement and direction.
     * @return the current animation frame
     * @throws IllegalStateException if the required animation is missing
     */
    protected TextureRegion getCurrentFrame() {
        Animation<TextureRegion> animation = getActiveAnimation();
        if (animation == null) {
            throw new IllegalStateException("Animation is not loaded for direction: " + currentDirection);
        }
        return animation.getKeyFrame(isMoving ? stateTime : 0f, true);
    }

    private Animation<TextureRegion> getActiveAnimation() {
        switch (currentDirection) {
            case UP:
                return (!isMoving && idleUp != null) ? idleUp : walkUp;
            case LEFT:
                return (!isMoving && idleLeft != null) ? idleLeft : walkLeft;
            case RIGHT:
                return (!isMoving && idleRight != null) ? idleRight : walkRight;
            case DOWN:
            default:
                return (!isMoving && idleDown != null) ? idleDown : walkDown;
        }
    }

    /** Maps the facing direction to a sprite-sheet row.
     * @return direction row index
     */
    protected int getDirectionIndex() {
        switch (currentDirection) {
            case LEFT:  return 1;
            case RIGHT: return 2;
            case UP:    return 3;
            default:    return 0;
        }
    }

    /** Stops movement animation and resets its time.
     */
    protected void stopAnimation() {
        isMoving = false;
        stateTime = 0f;
    }

    // ==================== COMBAT & KNOCKBACK ====================

    /** Checks the damage-reaction timer.
     * @return true while the entity is hurt
     */
    public boolean isHurt(){
        return hurtTimer > 0f;
    }

    /** Reduces health and starts the damage reaction.
     * @param damage amount of health to subtract
     */
    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        hurtTimer = DEFAULT_HURT_DURATION;
    }

    /** Checks whether health remains.
     * @return true if health is above zero
     */
    public boolean isAlive() {
        return health > 0;
    }

    /** Sets a knockback velocity away from a source.
     * @param source world position of the impact
     * @param force knockback strength
     */
    public void applyKnockback(Vector2 source, float force) {
        knockbackVelocity.set(position).sub(source).nor().scl(force);
    }

    /** Moves the entity under knockback and decays the velocity.
     * @param delta elapsed seconds
     * @param collisions collision manager used for movement
     */
    protected void updateKnockback(float delta, CollisionManager collisions) {
        if (knockbackVelocity.len2() <= 1f) {
            return;
        }

        float stepTime = Math.min(delta, 1f / 30f);
        collisions.move(this, knockbackVelocity.x * stepTime, knockbackVelocity.y * stepTime);
        knockbackVelocity.scl((float) Math.exp(-12f * delta));
    }

    /** Advances temporary damage effects.
     * @param delta elapsed seconds
     */
    protected void updateCombatEffects(float delta) {
        if (hurtTimer > 0f) {
            hurtTimer = Math.max(0f, hurtTimer - delta);
        }
    }

    // ==================== MOVEMENT & BOUNDS ====================

    /** Aligns the collision bounds with the entity position.
     */
    protected void updateBounds() {
        if (bounds != null) {
            bounds.setPosition(position.x + (width - bounds.width) / 2f, position.y);
        }
    }

    /** Updates facing from a movement vector.
     * @param direction movement direction
     */
    protected void updateFacingDirection(Vector2 direction) {
        if (Math.abs(direction.x) > Math.abs(direction.y)) {
            currentDirection = direction.x > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            currentDirection = direction.y > 0 ? Direction.UP : Direction.DOWN;
        }
    }

    /** Moves directly toward a destination and updates animation state.
     * @param destination target position
     * @param moveSpeed movement speed
     * @param delta elapsed seconds
     */
    protected void moveTowards(Vector2 destination, float moveSpeed, float delta) {
        tempDirection.set(destination).sub(position);
        if (tempDirection.len2() < 0.001f) {
            stopAnimation();
            return;
        }
        tempDirection.nor();

        position.x += tempDirection.x * moveSpeed * delta;
        position.y += tempDirection.y * moveSpeed * delta;

        updateBounds();
        updateFacingDirection(tempDirection);

        isMoving = true;
        stateTime += delta;
    }

    /** Disposes textures owned by this entity.
     */
    public void dispose() {
        for (Texture texture : loadedTextures) {
            texture.dispose();
        }
        loadedTextures.clear();
    }

    // ==================== GETTERS & SETTERS ====================

    /** Returns the mutable world-position vector.
     * @return current position
     */
    public Vector2 getPosition() {
        return position;
    }

    /** Returns the facing direction.
     * @return current direction
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }
    /** Sets the world position and updates collision bounds.
     * @param position new world position
     */
    public void setPosition(Vector2 position) {
        this.position.set(position);
        updateBounds();
    }

    /** Returns movement speed.
     * @return speed in world units per second
     */
    public float getSpeed() {
        return speed;
    }

    /** Sets movement speed.
     * @param speed speed in world units per second
     */
    public void setSpeed(float speed) {
        this.speed = speed;
    }

    /** Returns entity width.
     * @return width in world units
     */
    public float getWidth() {
        return width;
    }

    /** Returns entity height.
     * @return height in world units
     */
    public float getHeight() {
        return height;
    }

    /** Returns the horizontal collision-bound center.
     * @return center x coordinate
     */
    public float getCenterX() {
        return bounds.x + bounds.width / 2f;
    }

    /** Returns the vertical collision-bound center.
     * @return center y coordinate
     */
    public float getCenterY() {
        return bounds.y + bounds.height / 2f;
    }

    /** Returns current health.
     * @return current health
     */
    public int getHealth() {
        return health;
    }

    /** Sets health within the range from zero to maximum health.
     * @param health desired health
     */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    /** Returns maximum health.
     * @return maximum health
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /** Sets maximum health and clamps current health to it.
     * @param maxHealth new maximum health
     */
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
        this.health = Math.min(this.health, maxHealth);
    }

    /** Returns the mutable collision rectangle.
     * @return current collision bounds
     */
    public Rectangle getBounds() {
        return bounds;
    }
}
