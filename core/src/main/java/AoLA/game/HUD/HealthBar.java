package AoLA.game.HUD;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class HealthBar {

    private float health = 100f;
    private float displayedHealth = 100f;

    private final Texture pixel;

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

    public void setHealth(float health) {

        this.health = MathUtils.clamp(
            health,
            0f,
            100f
        );
    }

    public void update(float delta) {

        displayedHealth = MathUtils.lerp(
            displayedHealth,
            health,
            Math.min(1f, 5f * delta)
        );
    }

    public float getHealth() {
        return health;
    }

    public float getDisplayedHealth() {
        return displayedHealth;
    }

    public Color getHealthColor() {

        if (health <= 20f) {
            return Color.RED;
        }

        if (health <= 50f) {
            return Color.YELLOW;
        }

        return Color.GREEN;
    }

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

    public void dispose() {
        pixel.dispose();
    }
}
