package AoLA.game.entities.Abstract;

import AoLA.game.Enums.Direction;
import AoLA.game.managers.CollisionManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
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

    protected Vector2 position;
    protected float speed;
    protected int health;
    protected int maxHealth;
    protected float width;
    protected float height;

    protected float hurtTimer = 0f;
    protected Rectangle bounds;
    protected Direction currentDirection = Direction.DOWN;
    protected boolean isMoving = false;
    protected float stateTime = 0f;

    protected final Array<Texture> loadedTextures = new Array<>();
    protected final Vector2 tempDirection = new Vector2();
    private final Vector2 knockbackVelocity = new Vector2();

    protected Animation<TextureRegion> walkDown;
    protected Animation<TextureRegion> walkUp;
    protected Animation<TextureRegion> walkLeft;
    protected Animation<TextureRegion> walkRight;

    protected Animation<TextureRegion> idleDown;
    protected Animation<TextureRegion> idleUp;
    protected Animation<TextureRegion> idleLeft;
    protected Animation<TextureRegion> idleRight;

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

    public abstract void update(float delta);

    // ==================== ANIMATION LOADING ====================

    protected Animation<TextureRegion> loadDirectionalAnimation(
        String folderPath,
        String prefix,
        int frameCount,
        float frameDuration
    ) {
        Array<TextureRegion> frames = new Array<>();

        for (int i = 0; i < frameCount; i++) {
            Texture texture = new Texture(folderPath + "/" + prefix + "_" + i + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            loadedTextures.add(texture);
            frames.add(new TextureRegion(texture));
        }

        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
    }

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

    protected Texture loadPixelSheet(String path) {
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap pixels = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
        pixels.setBlending(Pixmap.Blending.None);
        pixels.setFilter(Pixmap.Filter.NearestNeighbour);
        pixels.drawPixmap(source, 0, 0, source.getWidth(), source.getHeight(), 0, 0, 256, 256);

        Texture texture = new Texture(pixels);
        source.dispose();
        pixels.dispose();

        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        loadedTextures.add(texture);
        return texture;
    }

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

    @SuppressWarnings("unchecked")
    protected Animation<TextureRegion>[] createSheetAnimations(Texture sheet, boolean flip) {
        Animation<TextureRegion>[] animations = (Animation<TextureRegion>[]) new Animation<?>[4];

        for (int row = 0; row < 4; row++) {
            Array<TextureRegion> frames = new Array<>();
            for (int col = 0; col < 4; col++) {
                TextureRegion frame = new TextureRegion(sheet, col * 64, row * 64, 64, 64);
                if (flip) {
                    frame.flip(true, false);
                }
                frames.add(frame);
            }
            animations[row] = new Animation<>(0.14f, frames, Animation.PlayMode.LOOP);
        }

        return animations;
    }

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

    protected Animation<TextureRegion> loadAnimation(String folderPath, int frameCount, float frameDuration) {
        Array<TextureRegion> frames = new Array<>();
        String cleanPath = folderPath.endsWith("/")
            ? folderPath.substring(0, folderPath.length() - 1)
            : folderPath;
        String prefix = cleanPath.substring(cleanPath.lastIndexOf('/') + 1).replace('.', '_');

        for (int i = 0; i < frameCount; i++) {
            Texture texture = new Texture(cleanPath + "/" + prefix + "_" + i + ".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            loadedTextures.add(texture);
            frames.add(new TextureRegion(texture));
        }

        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
    }

    // ==================== RENDERING & FRAMES ====================

    public void render(SpriteBatch batch) {
        boolean tinted = applyTint(batch);
        drawFrame(batch, getCurrentFrame());
        if (tinted) {
            batch.setColor(Color.WHITE);
        }
    }

    protected boolean applyTint(SpriteBatch batch) {
        if (hurtTimer > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
            return true;
        }
        return false;
    }

    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(frame, position.x, position.y, width, height);
    }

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

    protected int getDirectionIndex() {
        switch (currentDirection) {
            case LEFT:  return 1;
            case RIGHT: return 2;
            case UP:    return 3;
            default:    return 0;
        }
    }

    protected void stopAnimation() {
        isMoving = false;
        stateTime = 0f;
    }

    // ==================== COMBAT & KNOCKBACK ====================

    public boolean isHurt(){
        return hurtTimer > 0f;
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        hurtTimer = DEFAULT_HURT_DURATION;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void applyKnockback(Vector2 source, float force) {
        knockbackVelocity.set(position).sub(source).nor().scl(force);
    }

    protected void updateKnockback(float delta, CollisionManager collisions) {
        if (knockbackVelocity.len2() <= 1f) {
            return;
        }

        float stepTime = Math.min(delta, 1f / 30f);
        collisions.move(this, knockbackVelocity.x * stepTime, knockbackVelocity.y * stepTime);
        knockbackVelocity.scl((float) Math.exp(-12f * delta));
    }

    protected void updateCombatEffects(float delta) {
        if (hurtTimer > 0f) {
            hurtTimer = Math.max(0f, hurtTimer - delta);
        }
    }

    // ==================== MOVEMENT & BOUNDS ====================

    protected void updateBounds() {
        if (bounds != null) {
            bounds.setPosition(position.x + (width - bounds.width) / 2f, position.y);
        }
    }

    protected void updateFacingDirection(Vector2 direction) {
        if (Math.abs(direction.x) > Math.abs(direction.y)) {
            currentDirection = direction.x > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            currentDirection = direction.y > 0 ? Direction.UP : Direction.DOWN;
        }
    }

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

    public void dispose() {
        for (Texture texture : loadedTextures) {
            texture.dispose();
        }
        loadedTextures.clear();
    }

    // ==================== GETTERS & SETTERS ====================

    public Vector2 getPosition() {
        return position;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }
    public void setPosition(Vector2 position) {
        this.position.set(position);
        updateBounds();
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getCenterX() {
        return bounds.x + bounds.width / 2f;
    }

    public float getCenterY() {
        return bounds.y + bounds.height / 2f;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
        this.health = Math.min(this.health, maxHealth);
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
