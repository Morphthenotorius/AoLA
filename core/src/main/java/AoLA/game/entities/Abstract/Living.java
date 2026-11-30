package AoLA.game.entities.Abstract;

import AoLA.game.Enums.Direction;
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

public abstract class Living {

    protected Vector2 position;
    protected float speed;
    protected int health;
    protected int maxHealth;
    protected float width;
    protected float height;
    protected float collisionWidth;
    protected float collisionHeight;
    protected float hurtTimer = 0f;
    protected Rectangle bounds;
    protected Direction currentDirection = Direction.DOWN;
    protected boolean isMoving = false;
    protected float stateTime = 0f;
    protected final Array<Texture> loadedTextures = new Array<>();
    protected final Vector2 knockbackVelocity = new Vector2();
    protected Animation<TextureRegion> walkDown;
    protected Animation<TextureRegion> walkUp;
    protected Animation<TextureRegion> walkLeft;
    protected Animation<TextureRegion> walkRight;
    protected Animation<TextureRegion> idleDown;
    protected Animation<TextureRegion> idleUp;
    protected Animation<TextureRegion> idleLeft;
    protected Animation<TextureRegion> idleRight;
    private Animation<TextureRegion>[] diagonalWalk;
    private int diagonalDirection = -1;

    protected Living(Vector2 position, float speed, int maxHealth, float width, float height) {
        this.position = new Vector2(position);
        this.speed = speed;
        this.health = maxHealth;
        this.maxHealth = maxHealth;
        this.collisionWidth = width;
        this.collisionHeight = height;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(position.x, position.y, width, height);
    }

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
     * Loads walking frames for down-left, down-right, up-left, and up-right.
     * @param path relative asset path of the diagonal walking sheet
     * @param mirrorUpLeft whether to mirror the up-right row for up-left
     */
    protected void initDiagonalWalk(String path, boolean mirrorUpLeft) {
        Texture sheet = loadPixelSheet(path);
        diagonalWalk = createSheetAnimations(sheet, false);
        if (mirrorUpLeft) {
            // The back-facing row looks right, so mirror it for up-left.
            Animation<TextureRegion>[] mirrored = createSheetAnimations(sheet, true);
            diagonalWalk[3] = diagonalWalk[2];
            diagonalWalk[2] = mirrored[2];
        }
    }

    /**
     * Selects a diagonal walking animation from the actual movement.
     * @param dx horizontal movement during this frame
     * @param dy vertical movement during this frame
     */
    protected void updateDiagonalDirection(float dx, float dy) {
        diagonalDirection = -1;
        float ax = Math.abs(dx);
        float ay = Math.abs(dy);
        if (ax > 0.001f && ay > 0.001f
            && Math.min(ax, ay) >= Math.max(ax, ay) * 0.4142f) {
            if (dy < 0f) diagonalDirection = dx < 0f ? 0 : 1;
            else diagonalDirection = dx < 0f ? 2 : 3;
        }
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

    protected void initAnimations(String downPath, String upPath, String leftPath, String rightPath, int frameCount, float frameDuration) {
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

    public abstract void update(float delta);

    public void render(SpriteBatch batch) {
        if (hurtTimer > 0f) {
            batch.setColor(1f, 0.25f, 0.25f, 1f);
        }

        drawFrame(batch, getCurrentFrame());

        if (hurtTimer > 0f) {
            batch.setColor(Color.WHITE);
        }
    }

    protected void drawFrame(SpriteBatch batch, TextureRegion frame) {
        batch.draw(frame, position.x, position.y, width, height);
    }

    protected TextureRegion getCurrentFrame() {
        if (isMoving && diagonalWalk != null && diagonalDirection >= 0) {
            return diagonalWalk[diagonalDirection].getKeyFrame(stateTime, true);
        }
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

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        hurtTimer = 0.12f;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void dispose() {
        for (Texture texture : loadedTextures) {
            texture.dispose();
        }

        loadedTextures.clear();
    }

    protected void updateBounds() {
        if (bounds != null) {
            bounds.setPosition(position.x, position.y);
        }
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position.set(position);
        updateBounds();
    }

    public float getSpeed() {
        return speed;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
    public float getCollisionWidth() {
        return collisionWidth;
    }
    public float getCollisionHeight() {
        return collisionHeight;
    }
    protected void setCollisionSize(float width, float height) {
        this.collisionWidth = width;
        this.collisionHeight = height;
    }
    public void setSpeed(float speed) {
        this.speed = speed;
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

    public void applyKnockback(Vector2 attackerPosition, float force) {
        Vector2 direction = new Vector2(position)
            .sub(attackerPosition);

        if (direction.isZero(0.001f)) {
            direction.set(1f, 0f);
        }

        direction.nor();
        knockbackVelocity.set(direction.scl(force));
    }

    protected void updateCombatEffects(float delta) {
        if (hurtTimer > 0f) {
            hurtTimer = Math.max(0f, hurtTimer - delta);
        }

        updateKnockback(delta);
    }

    protected void updateKnockback(float delta) {
        if (knockbackVelocity.len2() > 1f) {
            position.x += knockbackVelocity.x * delta;
            position.y += knockbackVelocity.y * delta;

            updateBounds();

            knockbackVelocity.lerp(Vector2.Zero, 12f * delta);
        } else {
            knockbackVelocity.setZero();
        }
    }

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

    protected void stopAnimation() {
        isMoving = false;
        stateTime = 0f;
    }
    // Basic movement. Enemy overrides this to use CollisionManager.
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
