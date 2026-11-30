package AoLA.game.HUD;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/** Tracks and draws current and animated health. */
public class HealthBar {

    private float health = 100f;
    private float displayedHealth = 100f;

    private final Texture pixel;

    /**
     * Creates the health bar texture.
     */
    public HealthBar() {

        Pixmap pm = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pm.setColor(Color.WHITE);
        pm.fill();

        pixel = new Texture(pm);

        pm.dispose();
    }

    /**
     * Sets the target health percentage, clamped to the supported range.
     * @param health health percentage
     */
    public void setHealth(float health) {

        this.health = MathUtils.clamp(
            health,
            0f,
            100f
        );
    }

    /**
     * Interpolates the displayed health toward the target.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {

        displayedHealth = MathUtils.lerp(
            displayedHealth,
            health,
            Math.min(1f, 5f * delta)
        );
    }

    /**
     * Returns the target health percentage.
     * @return health percentage
     */
    public float getHealth() {
        return health;
    }

    /**
     * Returns the animated health percentage.
     * @return displayed health percentage
     */
    public float getDisplayedHealth() {
        return displayedHealth;
    }

    /**
     * Returns the color for the current health tier.
     * @return health color
     */
    public Color getHealthColor() {

        if (health <= 20f) {
            return Color.RED;
        }

        if (health <= 50f) {
            return Color.YELLOW;
        }

        return Color.GREEN;
    }

    /**
     * Draws the background and animated health fill.
     * @param batch sprite batch used for drawing
     * @param bar destination rectangle for the health bar
     */
    public void render(SpriteBatch batch, Rectangle bar) {

        batch.setColor(Color.DARK_GRAY);

        batch.draw(
            pixel,
            bar.x,
            bar.y,
            bar.width,
            bar.height
        );

        float percentage = displayedHealth / 100f;

        if (percentage > 0.001f) {

            batch.setColor(getHealthColor());

            float fillWidth = bar.width * percentage;

            batch.draw(
                pixel,
                bar.x,
                bar.y,
                fillWidth,
                bar.height
            );
        }

        batch.setColor(Color.WHITE);
    }

    /**
     * Disposes the health bar texture.
     */
    public void dispose() {
        pixel.dispose();
    }
}
