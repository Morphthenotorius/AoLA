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

        float edge = Math.max(2f, Math.min(4f, bar.height * 0.13f));
        float inset = edge * 2f;
        // Build a stepped pixel-art outline around the usable bar area.
        batch.setColor(Color.BLACK);
        batch.draw(pixel, bar.x, bar.y + edge, bar.width, bar.height - edge * 2f);
        batch.draw(pixel, bar.x + edge, bar.y, bar.width - edge * 2f, bar.height);

        float innerX = bar.x + inset;
        float innerY = bar.y + inset;
        float innerWidth = Math.max(0f, bar.width - inset * 2f);
        float innerHeight = Math.max(0f, bar.height - inset * 2f);
        batch.setColor(0.20f, 0.20f, 0.22f, 1f);
        batch.draw(pixel, innerX, innerY, innerWidth, innerHeight);

        float percentage = MathUtils.clamp(displayedHealth / 100f, 0f, 1f);

        if (percentage > 0.001f) {

            batch.setColor(getHealthColor());

            float fillWidth = innerWidth * percentage;

            batch.draw(
                pixel,
                innerX,
                innerY,
                fillWidth,
                innerHeight
            );
        }

        batch.setColor(Color.WHITE);
    }


    /**
     * Draws the current stamina below the health bar.
     * @param batch sprite batch used for drawing
     * @param healthBar health bar position and size
     * @param stamina current stamina
     * @param maxStamina maximum stamina
     */
    public void renderStamina(
        SpriteBatch batch,
        Rectangle healthBar,
        float stamina,
        float maxStamina
    ) {
        float x = healthBar.x;
        float y = healthBar.y - 18f;
        float width = healthBar.width * 0.70f;
        float height = 12f;

        float percentage = 0f;

        if (maxStamina > 0f) {
            percentage = MathUtils.clamp(stamina / maxStamina, 0f, 1f);
        }

        // Qara arxa fon.
        batch.setColor(Color.BLACK);
        batch.draw(pixel, x, y, width, height);

        // Mavi stamina.
        batch.setColor(Color.BLUE);
        batch.draw(pixel, x + 2f, y + 2f, (width - 4f) * percentage, height - 4f);

        batch.setColor(Color.WHITE);
    }
    /**
     * Draws health and stamina inside the HUD frame.
     *
     * @param batch sprite batch used for drawing
     * @param x frame x position
     * @param y frame y position
     * @param width frame width
     * @param height frame height
     * @param stamina current stamina
     * @param maxStamina maximum stamina
     */
    public void renderFrameBars(
        SpriteBatch batch,
        float x,
        float y,
        float width,
        float height,
        float stamina,
        float maxStamina
    ) {
        float barX = x + width * 0.36f;
        float barWidth = width * 0.575f;
        float barHeight = height * 0.09f;

        float healthY = y + height * 0.43f;
        float staminaY = y + height * 0.24f;

        float healthPercent = MathUtils.clamp(
            displayedHealth / 100f, 0f, 1f
        );

        float staminaPercent = 0f;

        if (maxStamina > 0f) {
            staminaPercent = MathUtils.clamp(
                stamina / maxStamina, 0f, 1f
            );
        }

        batch.setColor(getHealthColor());
        batch.draw(
            pixel, barX, healthY,
            barWidth * healthPercent, barHeight
        );

        batch.setColor(Color.BLUE);
        batch.draw(
            pixel, barX, staminaY,
            barWidth * staminaPercent, barHeight
        );

        batch.setColor(Color.WHITE);
    }
    /**
     * Disposes the health bar texture.
     */
    public void dispose() {
        pixel.dispose();
    }
}
