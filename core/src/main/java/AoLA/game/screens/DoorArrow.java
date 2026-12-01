package AoLA.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/** Draws an animated arrow toward the selected exit. */
public class DoorArrow {
    private static final float ARROW_WIDTH = 30f;
    private static final float RING_RADIUS = 52f;
    private static final float HIDE_DISTANCE = 80f;
    private final Texture texture;
    private final TextureRegion region;
    private final Vector2 target = new Vector2();
    private final Vector2 direction = new Vector2();
    private boolean hasTarget = false;
    private float time = 0f;
    /**
     * Loads the arrow texture.
     */
    public DoorArrow() {
        texture = new Texture(Gdx.files.internal("ui/arrow.png"));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        region = new TextureRegion(texture);
    }
    /**
     * Sets the exit target in world coordinates.
     * @param x horizontal position
     * @param y vertical position
     */
    public void setTarget(float x, float y) {
        target.set(x, y);
        hasTarget = true;
    }
    /**
     * Clears the current target.
     */
    public void clearTarget() {
        hasTarget = false;
    }
    /**
     * Advances the arrow animation.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {
        time += delta;
    }
    /**
     * Draws the arrow near the player toward its target.
     * @param batch sprite batch used for drawing
     * @param centerX player hitbox center x in world coordinates
     * @param centerY player hitbox center y in world coordinates
     */
    public void render(SpriteBatch batch, float centerX, float centerY) {
        if (!hasTarget) {
            return;
        }
        direction.set(target.x - centerX, target.y - centerY);
        if (direction.len() < HIDE_DISTANCE) {
            return;
        }
        direction.nor();
        float radius = RING_RADIUS + MathUtils.sin(time * 6f) * 3f;
        float arrowX = centerX + direction.x * radius;
        float arrowY = centerY + direction.y * radius;
        float arrowHeight = ARROW_WIDTH * region.getRegionHeight() / region.getRegionWidth();
        float rotation = MathUtils.atan2(direction.y, direction.x)
            * MathUtils.radiansToDegrees - 90f;
        batch.draw(region, arrowX - ARROW_WIDTH / 2f, arrowY - arrowHeight / 2f, ARROW_WIDTH / 2f, arrowHeight / 2f,
            ARROW_WIDTH, arrowHeight, 1f, 1f, rotation);
    }
    /**
     * Disposes the arrow texture.
     */
    public void dispose() {
        texture.dispose();
    }
}
