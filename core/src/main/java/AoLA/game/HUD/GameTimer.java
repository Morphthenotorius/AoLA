package AoLA.game.HUD;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Tracks and displays elapsed gameplay time. */
public class GameTimer {
    private float elapsed = 0f;
    private boolean running = true;
    private final Texture icon;
    private final BitmapFont font;
    /**
     * Creates a timer using the shared font.
     * @param font shared font used to draw text
     */
    public GameTimer(BitmapFont font) {
        this.font = font;
        icon = new Texture(Gdx.files.internal("ui/SandWatch.png"), true);
        icon.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
    }
    /**
     * Advances the timer while it is running.
     * @param delta elapsed time in seconds
     */
    public void update(float delta) {
        if (running) elapsed += delta;
    }
    /**
     * Starts or resumes the timer.
     */
    public void start() { running = true; }
    /**
     * Pauses the timer.
     */
    public void stop() { running = false; }
    /**
     * Resets elapsed time to zero.
     */
    public void reset() { elapsed = 0f; }
    /**
     * Returns the elapsed time in seconds.
     * @return elapsed time in seconds
     */
    public float getElapsedSeconds() { return elapsed; }

    /** Restores elapsed time, clamping negative values to zero.
     * @param seconds saved elapsed time in seconds
     */
    public void setElapsedSeconds(float seconds) { elapsed = Math.max(0f, seconds); }
    /**
     * Returns the elapsed time as minutes and seconds.
     * @return formatted elapsed time
     */
    public String getFormattedTime() {
        return format(elapsed);
    }
    /**
     * Formats a duration as minutes and seconds.
     * @param seconds duration in seconds
     * @return formatted duration
     */
    public static String format(float seconds) {
        if (seconds < 0f) return "--:--";
        int total = (int) seconds;
        return String.format("%02d:%02d", total / 60, total % 60);
    }
    /**
     * Returns the timer icon aspect ratio.
     * @return width-to-height ratio
     */
    public static float iconAspect() {
        return 149f / 281f;
    }
    /**
     * Draws the timer icon and elapsed time.
     * @param batch sprite batch used for drawing
     * @param x horizontal position
     * @param y vertical position
     * @param iconH timer icon height
     * @param textX horizontal position of the timer text
     */
    public void render(SpriteBatch batch, float x, float y, float iconH, float textX) {
        float iconW = iconH * iconAspect();
        batch.draw(icon, x, y, iconW, iconH);

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.85f);
        font.draw(batch, getFormattedTime(), textX, y + iconH / 2f + font.getCapHeight() / 2f);
        font.getData().setScale(oldScaleX, oldScaleY);
    }
    /**
     * Disposes the timer texture.
     */
    public void dispose() {
        icon.dispose();
    }
}
