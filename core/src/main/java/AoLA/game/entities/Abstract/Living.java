package AoLA.game.entities.Abstract;

import AoLA.game.Enums.Direction;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/** Base class for movable entities with health and animations.
 */
public abstract class Living {

    /** Position. */
    protected Vector2 position;
    /** Speed. */
    protected float speed;
    /** Health. */
    protected int health;
    /** Max health. */
    protected int maxHealth;
    /** Width. */
    protected float width;
    /** Height. */
    protected float height;
    /** Hurt timer. */
    protected float hurtTimer = 0f;
    /** Bounds. */
    protected Rectangle bounds;
    private final Vector2 knockbackVelocity = new Vector2();
    /** Current direction. */
    protected Direction currentDirection = Direction.DOWN;
    /** Is moving. */
    protected boolean isMoving = false;
    /** State time. */
    protected float stateTime = 0f;
    /** Textures owned by this entity and released when it is disposed. */
    protected final Array<Texture> loadedTextures = new Array<>();
    /** Walk down. */
    protected Animation<TextureRegion> walkDown;
    /** Walk up. */
    protected Animation<TextureRegion> walkUp;
    /** Walk left. */
    protected Animation<TextureRegion> walkLeft;
    /** Walk right. */
    protected Animation<TextureRegion> walkRight;
    /** Idle down. */
    protected Animation<TextureRegion> idleDown;
    /** Idle up. */
    protected Animation<TextureRegion> idleUp;
    /** Idle left. */
    protected Animation<TextureRegion> idleLeft;
    /** Idle right. */
    protected Animation<TextureRegion> idleRight;

    /** Creates a living instance.
     * @param position world position
     * @param speed movement speed
     * @param maxHealth maximum health
     * @param width width in pixels
     * @param height height in pixels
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

    /** Load directional animation.
     * @param folderPath animation frame directory
     * @param prefix animation frame filename prefix
     * @param frameCount number of animation frames
     * @param frameDuration duration of each frame in seconds
     * @return loaded animation
     */
    protected Animation<TextureRegion> loadDirectionalAnimation(String folderPath, String prefix, int frameCount, float frameDuration) {
        Array<TextureRegion> frames = new Array<>();

        for (int i = 0; i < frameCount; i++) {
            Texture texture = new Texture(folderPath + "/" + prefix + "_" + i + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            loadedTextures.add(texture);
            frames.add(new TextureRegion(texture));
        }
        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
    }
    /** Init directional animations.
     * @param basePath asset directory path
     * @param frameCount number of animation frames
     * @param frameDuration duration of each frame in seconds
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
    /**
     * Loads a four-by-four sprite sheet using a compact pixel resolution.
     * @param path relative asset path of the sheet
     * @return texture owned by this character
     */
    protected Texture loadPixelSheet(String path) {
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap pixels = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
        pixels.setBlending(Pixmap.Blending.None);
        pixels.setFilter(Pixmap.Filter.NearestNeighbour);
        pixels.drawPixmap(source, 0, 0, source.getWidth(), source.getHeight(),
            0, 0, 256, 256);
        Texture texture = new Texture(pixels);
        source.dispose();
        pixels.dispose();
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        loadedTextures.add(texture);
        return texture;
    }

    /**
     * Initializes four-direction walking animations from the selected sheet.
     * @param path relative asset path of the walking sheet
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

    /**
     * Creates four animations from the rows of a four-by-four sheet.
     * @param sheet texture containing animation frames
     * @param flip whether to mirror each frame horizontally
     * @return animations in row order
     */
    @SuppressWarnings("unchecked")
    protected Animation<TextureRegion>[] createSheetAnimations(Texture sheet, boolean flip) {
        Animation<TextureRegion>[] animations = (Animation<TextureRegion>[]) new Animation<?>[4];
        for (int row = 0; row < 4; row++) {
            Array<TextureRegion> frames = new Array<>();
            for (int column = 0; column < 4; column++) {
                TextureRegion frame = new TextureRegion(sheet, column * 64, row * 64, 64, 64);
                if (flip) frame.flip(true, false);
                frames.add(frame);
            }
            animations[row] = new Animation<>(0.14f, frames, Animation.PlayMode.LOOP);
        }
        return animations;
    }

    /** Init animations.
     * @param downPath downward animation directory
     * @param upPath upward animation directory
     * @param leftPath left-facing animation directory
     * @param rightPath right-facing animation directory
     * @param frameCount number of animation frames
     * @param frameDuration duration of each frame in seconds
     */
    protected void initAnimations(String downPath, String upPath, String leftPath, String rightPath, int frameCount, float frameDuration) {
        walkDown = loadAnimation(downPath, frameCount, frameDuration);
        walkUp = loadAnimation(upPath, frameCount, frameDuration);
        walkLeft = loadAnimation(leftPath, frameCount, frameDuration);
        walkRight = loadAnimation(rightPath, frameCount, frameDuration);
    }
    /** Load animation.
     * @param folderPath animation frame directory
     * @param frameCount number of animation frames
     * @param frameDuration duration of each frame in seconds
     * @return loaded animation
     */
    protected Animation<TextureRegion> loadAnimation(String folderPath, int frameCount, float frameDuration) {
        Array<TextureRegion> frames = new Array<>();

        String cleanPath = folderPath.endsWith("/")
            ? folderPath.substring(0, folderPath.length() - 1)
            : folderPath;

        String prefix = cleanPath.substring(
            cleanPath.lastIndexOf('/') + 1
        ).replace('.', '_');

        for (int i = 0; i < frameCount; i++) {
            Texture texture = new Texture(cleanPath + "/" + prefix + "_" + i + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            loadedTextures.add(texture);
            frames.add(new TextureRegion(texture));
        }
        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP
        );
    }

    /** Update.
     * @param delta elapsed time in seconds
     */
    public abstract void update(float delta);

    /** Render.
     * @param batch sprite batch used for drawing
     */
    public void render(SpriteBatch batch) {
        if (hurtTimer > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
        }

        drawFrame(batch, getCurrentFrame());

        if (hurtTimer > 0f) {
            batch.setColor(Color.WHITE);
        }
    }

    /** Draw frame.
     * @param batch sprite batch used for drawing
     * @param frame texture frame
     */
    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(frame, position.x, position.y, width, height);
    }

    /** Returns current frame.
     * @return current frame
     */
    protected TextureRegion getCurrentFrame() {
        Animation<TextureRegion> animation;

        switch (currentDirection) {
            case UP:
                animation = isMoving
                    ? walkUp
                    : (idleUp != null ? idleUp : walkUp);
                break;

            case LEFT:
                animation = isMoving
                    ? walkLeft
                    : (idleLeft != null ? idleLeft : walkLeft);
                break;

            case RIGHT:
                animation = isMoving
                    ? walkRight
                    : (idleRight != null ? idleRight : walkRight);
                break;

            case DOWN:
            default:
                animation = isMoving
                    ? walkDown
                    : (idleDown != null ? idleDown : walkDown);
                break;
        }

        if (animation == null) {
            throw new IllegalStateException("Animation is not loaded for direction: " + currentDirection);
        }
        return animation.getKeyFrame(isMoving ? stateTime : 0f, true);
    }

    /** Take damage.
     * @param damage damage amount
     */
    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        hurtTimer = 0.12f;
    }

    /** Checks whether this entity has health remaining.
     * @return true if health is greater than zero
     */
    public boolean isAlive() {
        return health > 0;
    }

    /** Dispose.
     */
    public void dispose() {
        for (Texture texture : loadedTextures) {
            texture.dispose();
        }

        loadedTextures.clear();
    }

    /** Update bounds.
     */
    protected void updateBounds() {
        if (bounds != null) {
            bounds.setPosition(position.x + (width - bounds.width) / 2f, position.y);
        }
    }

    /** Returns the entity world position.
     * @return position
     */
    public Vector2 getPosition() {
        return position;
    }

    /** Updates the entity position and collision bounds.
     * @param position world position
     */
    public void setPosition(Vector2 position) {
        this.position.set(position);
        updateBounds();
    }

    /** Returns speed.
     * @return speed
     */
    public float getSpeed() {
        return speed;
    }

    /** Returns width.
     * @return width
     */
    public float getWidth() {
        return width;
    }

    /** Returns height.
     * @return height
     */
    public float getHeight() {
        return height;
    }
    /** Returns center x.
     * @return center x
     */
    public float getCenterX() {
        return bounds.x + bounds.width / 2f;
    }

    /** Returns center y.
     * @return center y
     */
    public float getCenterY() {
        return bounds.y + bounds.height / 2f;
    }

    /** Updates speed.
     * @param speed movement speed
     */
    public void setSpeed(float speed) {
        this.speed = speed;
    }

    /** Returns health.
     * @return health
     */
    public int getHealth() {
        return health;
    }

    /** Sets health within the valid range.
     * @param health health value
     */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    /** Returns max health.
     * @return max health
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /** Updates maximum health and clamps current health.
     * @param maxHealth maximum health
     */
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
        this.health = Math.min(this.health, maxHealth);
    }

    /** Returns bounds.
     * @return bounds
     */
    public Rectangle getBounds() {
        return bounds;
    }

    /** Apply knockback.
     * @param source source position
     * @param force knockback force
     */
    public void applyKnockback(Vector2 source, float force) {
        knockbackVelocity.set(position).sub(source).nor().scl(force);
    }

    /** Update knockback.
     * @param delta elapsed time in seconds
     * @param collisions collisions value
     */
    protected void updateKnockback(float delta, CollisionManager collisions) {
        if (knockbackVelocity.len2() <= 1f) {
            return;
        }
        // Bound each step so a slow frame cannot skip a narrow wall.
        float time = Math.min(delta, 1f / 30f);
        collisions.move(this, knockbackVelocity.x * time, knockbackVelocity.y * time);
        knockbackVelocity.scl((float) Math.exp(-12f * delta));
    }

    /** Update combat effects.
     * @param delta elapsed time in seconds
     */
    protected void updateCombatEffects(float delta) {
        if (hurtTimer > 0f) {
            hurtTimer = Math.max(0f, hurtTimer - delta);
        }

    }

    /** Update facing direction.
     * @param direction facing direction
     */
    protected void updateFacingDirection(Vector2 direction) {
        if (Math.abs(direction.x) > Math.abs(direction.y)) {
            currentDirection = direction.x > 0
                ? Direction.RIGHT
                : Direction.LEFT;
        } else {
            currentDirection = direction.y > 0
                ? Direction.UP
                : Direction.DOWN;
        }
    }

    /** Stop animation.
     */
    protected void stopAnimation() {
        isMoving = false;
        stateTime = 0f;
    }
    // Basic movement. Enemy overrides this to use CollisionManager.
    /** Move towards.
     * @param destination target world position
     * @param moveSpeed movement speed
     * @param delta elapsed time in seconds
     */
    protected void moveTowards(Vector2 destination, float moveSpeed, float delta) {
        Vector2 direction = new Vector2(destination).sub(position);

        if (direction.len2() < 0.001f) {
            stopAnimation();
            return;
        }
        direction.nor();

        position.x += direction.x * moveSpeed * delta;
        position.y += direction.y * moveSpeed * delta;

        updateBounds();
        updateFacingDirection(direction);

        isMoving = true;
        stateTime += delta;
    }
}
